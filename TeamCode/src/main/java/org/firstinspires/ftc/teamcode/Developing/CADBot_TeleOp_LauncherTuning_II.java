package org.firstinspires.ftc.teamcode.Developing;

import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.BioBuzzStarterbotTeleopMecanum;
import org.firstinspires.ftc.teamcode.Mechanisms.Flywheel;
import org.firstinspires.ftc.teamcode.Mechanisms.RobotHardware;

/**
 * DECEMBER 09, 2026
 * CADBot_TeleOp_LauncherTuning
 * Fork of {@link StarterbotTeleopWithMods} with experimental Launcher modifications
 * - Imports core TeleOp code from {@link BioBuzzStarterbotTeleopMecanum}
 * - See also CONTROLS_MAPPING.md for default controls from parent code.
 */
@TeleOp(name = "LAUNCHTUNETeleOp-II", group = "StarterBot")
public class CADBot_TeleOp_LauncherTuning_II extends OpMode {
    private final RobotHardware robot = new RobotHardware();
    private final Flywheel launcherFly = new Flywheel();

    // Control-Loop Real-Time Values
    double leftFrontPower;
    double rightFrontPower;
    double leftBackPower;
    double rightBackPower;

    // Flywheel / Launcher and Windmill Feed Defaults
    public boolean runLauncher = false;
    public boolean runWindmill = false;
    public double  feedPower = 1.0;  // Windmill default power
    public double  kP = 250;       // PIDF Proportional Coefficient (150-300)
    public double  kF = 17.5;       // PIDF FeedForward Coefficient (14 (1600) - 18 (1680))
    public int launchTicks = 1570;    // Initial default speed in Ticks/Sec
    public final int RPM_TOLERANCE = 100; // Tolerance for target velocity


    @Override
    public void init() {
        robot.init(hardwareMap);
        robot.leftFrontDrive.setZeroPowerBehavior(BRAKE);
        robot.rightFrontDrive.setZeroPowerBehavior(BRAKE);
        robot.leftBackDrive.setZeroPowerBehavior(BRAKE);
        robot.rightBackDrive.setZeroPowerBehavior(BRAKE);
        launcherFly.init(hardwareMap);
        launcherFly.setPFCoefficients(kP,kF);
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
                (gamepad1.triangle || gamepad1.y),       // ONE
                (gamepad1.square   || gamepad1.x),       // TENTH
                (gamepad1.circle   || gamepad1.b),       // HUNDREDTH
                (gamepad1.cross    || gamepad1.a));      // THOUSANDTH

        setLaunchRPM(
                (gamepad1.right_trigger > 0.33),         // Enable RPMMode
                 gamepad1.right_bumper,                  // doSubtract
                (gamepad1.triangle || gamepad1.y),       // FIFTY
                (gamepad1.square   || gamepad1.x),       // TWENTY
                (gamepad1.circle   || gamepad1.b),       // FIVE
                (gamepad1.cross    || gamepad1.a));      // ONE

        // Turn On / Off Robot Flywheel
        if( (gamepad1.start || gamepad1.options) ) {runLauncher = !runLauncher;}
        launcherFly.setVelocity(runLauncher? launchTicks :0.0);

        // Turn On / Off Robot Windmill
        if( (gamepad1.guide || gamepad1.back || gamepad1.share) ) {runWindmill = !runWindmill;
            if(gamepad1.left_bumper && gamepad1.right_bumper) {feedPower *= -1.0;}}
        robot.setWindmillPower(runWindmill?feedPower:0);

        updateTelemetry();
    }

    void updateTelemetry() {
        telemetry.addLine("==[MOTORS]==");
        telemetry.addData("Motors", "LF (%.2f), RF (%.2f)", leftFrontPower, rightFrontPower);
        telemetry.addLine("==[LAUNCHER]==");
        telemetry.addData("Launcher Connect", (launcherFly != null));
        telemetry.addLine("==[Velo]==");
        telemetry.addData("LAUNCH Speed [Goal]", launchTicks);
        telemetry.addData("LAUNCH Speed [Curr]", launcherFly.getVelocity());
        if(launcherFly != null) {
            telemetry.addData("LAUNCH Velo [ticks]", launcherFly.getVelocity());
            telemetry.addData("LAUNCH Velo [deg]", launcherFly.getDPS());
            telemetry.addData("LAUNCH Velo [RPM]", launcherFly.getRPM());
            telemetry.addData("LAUNCH Velo [TPM]", launcherFly.getTPR());
            telemetry.addData("LAUNCH RPM  [Err]", launchTicks - launcherFly.getVelocity());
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
            boolean one,
            boolean tenth,
            boolean cent,
            boolean mil) {
        double increment = ((one?1.0:0.0) + (tenth?0.1:0.0) + (cent?0.01:0.0) + (mil?0.001:0.0)) * (decrement?-1.0:1.0);
        if(pidMode) {
            if(setP) {kP += increment;}
            else if (setF) {kF += increment;}
            launcherFly.setPFCoefficients(kP,kF);
            //robot.launcher.setVelocityPIDFCoefficients(kP,0.0,0.0,kF);
            //RobotHardware Defaults: PIDFCoefficients(40, 0, 0, 12.5));
        }
    }

    void setLaunchRPM(
            boolean rpmMode,
            boolean decrement,
            boolean fifty,
            boolean twenty,
            boolean five,
            boolean one) {
        int increment = ((fifty?50:0) + (twenty?20:0) + (five?5:0) + (one?1:0)) * (decrement?-1:1);
        if(rpmMode) {
            launchTicks += increment;
            launcherFly.setVelocity(launchTicks);
            //robot.setLauncherVelocityRPMs(launchTicks);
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
            leftFrontPower /= max;
            rightFrontPower /= max;
            leftBackPower /= max;
            rightBackPower /= max;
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
