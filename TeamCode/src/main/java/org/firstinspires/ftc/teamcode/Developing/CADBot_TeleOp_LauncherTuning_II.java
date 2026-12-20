package org.firstinspires.ftc.teamcode.Developing;

import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.BioBuzzStarterbotTeleopMecanum;
import org.firstinspires.ftc.teamcode.Mechanisms.RobotHardware;
import org.firstinspires.ftc.teamcode.Mechanisms.Flywheel;

/**
 * DECEMBER 19, 2026
 * CADBot_TeleOp_LauncherTuning
 * Fork of {@link CADBot_TeleOp_LauncherTuning} with experimental Launcher modifications
 * - Imports core TeleOp code from {@link BioBuzzStarterbotTeleopMecanum}
 * - See also CONTROLS_MAPPING.md for default controls from parent code.
 */
@TeleOp(name = "LAUNCHTUNETeleOp-II", group = "StarterBot")
public class CADBot_TeleOp_LauncherTuning_II extends OpMode {
    private final RobotHardware robot = new RobotHardware();
    private final Flywheel pidfLauncher = new Flywheel();

    // Control-Loop Real-Time Values
    double leftFrontPower;
    double rightFrontPower;
    double leftBackPower;
    double rightBackPower;

    // Flywheel / Launcher and Windmill Feed Defaults
    public boolean runLauncher = false;
    public boolean runWindmill = false;
    public double  feedPower = 1.0;       // Windmill default power
    public double  kP = 2.5;              // PIDF Proportional Coefficient
    public double  kF = 0.3;              // PIDF FeedForward Coefficient
    public int     launchTickVelo = 1680; // Initial Launcher speed in Ticks
    public int     launchRPM = 175;       // Initial default RPM
    public final int RPM_TOLERANCE = 10;  // Tolerance for target velocity


    @Override
    public void init() {
        robot.init(hardwareMap);
        robot.leftFrontDrive.setZeroPowerBehavior(BRAKE);
        robot.rightFrontDrive.setZeroPowerBehavior(BRAKE);
        robot.leftBackDrive.setZeroPowerBehavior(BRAKE);
        robot.rightBackDrive.setZeroPowerBehavior(BRAKE);
        pidfLauncher.setPFCoefficients(kP,kF);
        //robot.setLauncherVelocityRPMs(launchRPM);
        robot.setLauncherVelocity(launchTickVelo);
        telemetry.addData("Status", "Initialized");
        telemetry.update();
    }

    @Override
    public void loop() {
        mecanumDrive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
        controlIntake(0.0,gamepad1.dpad_up, 0.0, gamepad1.dpad_down);

        setLaunchPIDF(
                (gamepad1.left_trigger > 0.33),          // Enable PIDMode
                 gamepad1.left_bumper,                   // doSubtract
                 gamepad1.dpad_left,gamepad1.dpad_right, // set kP, set kF
                (gamepad1.triangle || gamepad1.y),       // HALF
                (gamepad1.square   || gamepad1.x),       // QUARTER
                (gamepad1.circle   || gamepad1.b),       // TENTH
                (gamepad1.cross    || gamepad1.a));      // HUNDREDTH

        setLaunchRPM(
                (gamepad1.right_trigger > 0.33),         // Enable RPMMode
                 gamepad1.right_bumper,                  // doSubtract
                (gamepad1.triangle || gamepad1.y),       // TWENTY-FIVE
                (gamepad1.square   || gamepad1.x),       // TEN
                (gamepad1.circle   || gamepad1.b),       // FIVE
                (gamepad1.cross    || gamepad1.a));      // ONE

        // Turn On / Off Robot Flywheel and Windmill
        if( (gamepad1.start || gamepad1.options) ) {runLauncher = !runLauncher;}
        robot.setLauncherVelocityRPMs(runLauncher?launchRPM:0.0);

        if( (gamepad1.guide || gamepad1.back || gamepad1.share) ) {runWindmill = !runWindmill;
            if(gamepad1.left_bumper && gamepad1.right_bumper) {feedPower *= -1.0;}}
        robot.setWindmillPower(runWindmill?feedPower:0);

        updateTelemetry();
    }

    void updateTelemetry() {
        telemetry.addLine("==[MOTORS]==");
        telemetry.addData("Motors", "LF (%.2f), RF (%.2f)", leftFrontPower, rightFrontPower);
        telemetry.addLine("==[LAUNCHER]==");
        telemetry.addData("Launcher Connect", (robot.launcher != null));
        telemetry.addLine("==[RPMS]==");
        telemetry.addData("LAUNCH RPM  [Goal]", launchRPM);
        telemetry.addData("LAUNCH RPM  [Curr]", robot.getLauncherVelocityRPM());
        if(robot.launcher != null) {
            telemetry.addData("LAUNCH Velo [ticks]", robot.launcher.getVelocity());
            telemetry.addData("LAUNCH Velo [deg]", robot.launcher.getVelocity(AngleUnit.DEGREES));
            telemetry.addData("LAUNCH RPM  [Err]", launchRPM - robot.getLauncherVelocityRPM());
        }
        telemetry.addLine("==[PIDF]==");
        telemetry.addData("LAUNCH PIDF [P.I.D.F]","P %.3f).I(%.1f).D(%.1f).F(%.3f)",kP,0.0,0.0,kF);
        telemetry.update();

    }

    void setLaunchPIDF(
            boolean pidMode,
            boolean decrement,
            boolean setP,
            boolean setF,
            boolean half,
            boolean quarter,
            boolean tenth,
            boolean hundredth) {
        double increment = ((half?0.5:0.0) + (quarter?0.25:0.0) + (tenth?0.1:0.0) + (hundredth?0.01:0.0)) * (decrement?-1.0:1.0);
        if(pidMode) {
            if(setP) {kP += increment;}
            else if (setF) {kF += increment;}
            pidfLauncher.setPFCoefficients(kP,kF);
            //RobotHardware    Defaults: PIDFCoefficients(40, 0, 0, 12.5);
            //LauncherTuning_I Defaults: PIDFCoefficients(2.5, 0, 0, 0.5);
        }
    }

    void setLaunchRPM(
            boolean rpmMode,
            boolean decrement,
            boolean twentyfive,
            boolean ten,
            boolean five,
            boolean one) {
        int increment = ((twentyfive?25:0) + (ten?10:0) + (five?5:0) + (one?1:0)) * (decrement?-1:1);
        if(rpmMode) {
            launchRPM += increment;
            robot.setLauncherVelocityRPMs(launchRPM);
        }
    }

    void mecanumDrive(double forward, double strafe, double rotate) {
        leftFrontPower  = forward + strafe + rotate;
        rightFrontPower = forward - strafe - rotate;
        leftBackPower   = forward - strafe + rotate;
        rightBackPower  = forward + strafe - rotate;

        double max = Math.max(Math.abs(leftFrontPower), Math.abs(rightFrontPower));
        max = Math.max(max, Math.abs(leftBackPower));
        max = Math.max(max, Math.abs(rightBackPower));

        if (max > 1.0) {
            leftFrontPower  /= max;
            rightFrontPower /= max;
            leftBackPower   /= max;
            rightBackPower  /= max;
        }

        robot.setDrivePower(leftFrontPower, rightFrontPower, leftBackPower, rightBackPower);
    }

    void controlIntake(double fAnalog, boolean fDigital, double bAnalog, boolean bDigital) {
        double intakePower = 0.0;
        if ((fAnalog > 0.3) || fDigital) {
            intakePower = 1.0;  // Intake Forward via Left Trigger
        } else if ((bAnalog > 0.3) || bDigital) {
            intakePower = -1.0; // Intake Backwards via Right Trigger / Triangle
        }
        robot.setBroomPower(intakePower);
        robot.setLeftIntakeServoPower(intakePower);
        robot.setRightIntakeServoPower(intakePower);
    }

    double normalisedYValues(double gamepadInput) {
        double invertedInput = -gamepadInput;
        return (invertedInput + 1.0) / 2.0;
    }
}
