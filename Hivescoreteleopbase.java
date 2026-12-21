package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.LLStatus;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Mechanisms.RobotHardware;

abstract class HiveScoreTeleOpBase extends LinearOpMode {
    private final ElapsedTime timer = new ElapsedTime();
    private final ElapsedTime pipelineTimer = new ElapsedTime();
    private final ElapsedTime pipelineSettleTimer = new ElapsedTime();
    private final ElapsedTime runTimer = new ElapsedTime();
    private final RobotHardware robot = new RobotHardware();
    private final Drivetrain drivetrain = new Drivetrain(robot);
    private final Shooter shooter = new Shooter(robot);
    private Limelight3A limelight;
    private double lastError;
    private boolean hasPreviousError;
    private boolean scanningColorPipeline = true;
    private double colorTx = Double.NaN;
    private double colorTy = Double.NaN;
    private double colorSeenAt = -1.0;
    private double tagTx = Double.NaN;
    private int tagId = -1;
    private double tagSeenAt = -1.0;

    protected abstract int getHivePipeline();

    protected abstract String getAllianceName();

    @Override
    public final void runOpMode() {
        robot.init(hardwareMap);
        limelight = hardwareMap.get(
                Limelight3A.class, RobotConstants.LIMELIGHT_NAME);
        limelight.pipelineSwitch(getHivePipeline());
        limelight.start();
        pipelineTimer.reset();
        pipelineSettleTimer.reset();

        telemetry.addData("Status", "Initialized");
        telemetry.addData("Hive", getAllianceName());
        telemetry.addData("Pipeline", getHivePipeline());
        telemetry.update();

        waitForStart();
        timer.reset();
        runTimer.reset();
        pipelineTimer.reset();
        pipelineSettleTimer.reset();

        while (opModeIsActive()) {
            double drive = -gamepad1.left_stick_y;
            double strafe = gamepad1.left_stick_x;
            double rotate = gamepad1.right_stick_x;
            LLResult result = limelight.getLatestResult();
            int activePipeline = scanningColorPipeline
                    ? getHivePipeline()
                    : RobotConstants.HIVE_APRILTAG_PIPELINE;
            LLStatus status = limelight.getStatus();
            if (status != null
                    && status.getPipelineIndex() == activePipeline
                    && pipelineSettleTimer.seconds()
                    >= RobotConstants.HIVE_PIPELINE_SETTLE_SECONDS) {
                updateTargets(result, runTimer.seconds());
            }
            HiveTargets targets = getFreshTargets(runTimer.seconds());

            if (gamepad1.left_bumper) {
                if (targets != null) {
                    double tx = targets.tagTx;
                    double dt = Math.max(timer.seconds(), 0.001);
                    double derivative = hasPreviousError
                            ? (tx - lastError) / dt
                            : 0.0;
                    rotate = tx * RobotConstants.AIM_KP
                            + derivative * RobotConstants.AIM_KD;
                    rotate = Math.max(-1.0, Math.min(1.0, rotate));
                    shooter.setAutoAimPower(
                            getRangeInches(targets.colorTy));
                    lastError = tx;
                    hasPreviousError = true;
                    timer.reset();
                } else {
                    shooter.stop();
                    hasPreviousError = false;
                    timer.reset();
                }
            } else {
                hasPreviousError = false;
                timer.reset();
                if (gamepad1.right_trigger > RobotConstants.TRIGGER_THRESHOLD) {
                    shooter.setManualPower(gamepad1.right_trigger);
                } else {
                    shooter.stop();
                }
            }

            drivetrain.driveMecanum(drive, strafe, rotate);
            addTelemetry(result, targets, activePipeline);
            telemetry.update();

            if (pipelineTimer.seconds()
                    >= RobotConstants.HIVE_PIPELINE_INTERVAL_SECONDS) {
                scanningColorPipeline = !scanningColorPipeline;
                int nextPipeline = scanningColorPipeline
                        ? getHivePipeline()
                        : RobotConstants.HIVE_APRILTAG_PIPELINE;
                limelight.pipelineSwitch(nextPipeline);
                pipelineTimer.reset();
                pipelineSettleTimer.reset();
            }
        }

        drivetrain.stop();
        shooter.stop();
        limelight.stop();
    }

    private void updateTargets(LLResult result, double now) {
        if (result == null || !result.isValid()) {
            return;
        }

        if (scanningColorPipeline) {
            LLResultTypes.ColorResult colorTarget = null;
            double closestColorOffset = Double.POSITIVE_INFINITY;
            for (LLResultTypes.ColorResult candidate : result.getColorResults()) {
                double offset = Math.abs(candidate.getTargetXDegrees());
                if (offset < closestColorOffset) {
                    colorTarget = candidate;
                    closestColorOffset = offset;
                }
            }
            if (colorTarget != null) {
                colorTx = colorTarget.getTargetXDegrees();
                colorTy = colorTarget.getTargetYDegrees();
                colorSeenAt = now;
            }
            return;
        }

        LLResultTypes.FiducialResult tagTarget = null;
        double closestTagOffset = Double.POSITIVE_INFINITY;
        for (LLResultTypes.FiducialResult candidate : result.getFiducialResults()) {
            double offset = Math.abs(
                    candidate.getTargetXDegrees() - colorTx);
            if (offset < closestTagOffset) {
                tagTarget = candidate;
                closestTagOffset = offset;
            }
        }

        if (Double.isFinite(colorTx)
                && colorSeenAt >= 0.0
                && tagTarget != null
                && closestTagOffset
                <= RobotConstants.MAX_HIVE_TAG_COLOR_OFFSET_DEGREES) {
            tagTx = tagTarget.getTargetXDegrees();
            tagId = tagTarget.getFiducialId();
            tagSeenAt = now;
        }
    }

    private HiveTargets getFreshTargets(double now) {
        boolean colorFresh = colorSeenAt >= 0.0
                && now - colorSeenAt <= RobotConstants.HIVE_TARGET_MAX_AGE_SECONDS;
        boolean tagFresh = tagSeenAt >= 0.0
                && now - tagSeenAt <= RobotConstants.HIVE_TARGET_MAX_AGE_SECONDS;
        if (!colorFresh || !tagFresh
                || Math.abs(tagTx - colorTx)
                > RobotConstants.MAX_HIVE_TAG_COLOR_OFFSET_DEGREES) {
            return null;
        }
        return new HiveTargets(colorTx, colorTy, tagTx, tagId);
    }

    private double getRangeInches(double tyDegrees) {
        double angleRadians = Math.toRadians(
                RobotConstants.LIMELIGHT_MOUNT_ANGLE_DEGREES + tyDegrees);
        double heightDelta =
                RobotConstants.LIMELIGHT_TARGET_HEIGHT_INCHES
                        - RobotConstants.LIMELIGHT_CAMERA_HEIGHT_INCHES;
        double range = heightDelta / Math.tan(angleRadians);
        return Double.isFinite(range) && range > 0.0 ? range : 0.0;
    }

    private void addTelemetry(
            LLResult result, HiveTargets targets, int activePipeline) {
        telemetry.addData("Limelight Valid",
                result != null && result.isValid());
        telemetry.addData("Active Pipeline", activePipeline);
        telemetry.addData("Hive Target Matched", targets != null);
        if (targets != null) {
            telemetry.addData("Hive tx", targets.colorTx);
            telemetry.addData("Hive ty", targets.colorTy);
            telemetry.addData("AprilTag ID", targets.tagId);
            telemetry.addData("AprilTag tx", targets.tagTx);
        }
        telemetry.addData("Launcher RPM", robot.getLauncherVelocityRPM());
    }

    private static class HiveTargets {
        private final double colorTx;
        private final double colorTy;
        private final double tagTx;
        private final int tagId;

        private HiveTargets(double colorTx, double colorTy, double tagTx, int tagId) {
            this.colorTx = colorTx;
            this.colorTy = colorTy;
            this.tagTx = tagTx;
            this.tagId = tagId;
        }
    }
}
