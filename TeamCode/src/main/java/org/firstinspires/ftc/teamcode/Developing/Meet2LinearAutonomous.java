package org.firstinspires.ftc.teamcode.Developing;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Mechanisms.RobotHardware;
import org.firstinspires.ftc.teamcode.Mechanisms.RobotHardwareNames;

@Autonomous(name = "Meet 2 Autonomous (Linear)", group = "Autonomous")
public class Meet2LinearAutonomous extends LinearOpMode {
    private final RobotHardware robot = new RobotHardware();
    final int LAUNCHER_TARGET_VELOCITY = RobotHardwareNames.LAUNCHER_TARGET_VELOCITY;
    final int LAUNCHER_MIN_VELOCITY = RobotHardwareNames.LAUNCHER_MIN_VELOCITY;

    final double speed = 0.5;
    final double timeMultiplier = 1 / speed;

    @Override
    public void runOpMode() {
        robot.init(hardwareMap);
        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
            // Move forward to get in line with hive
            telemetry.addLine("Positioning to hive");
            telemetry.update();
            robot.mecanumDrive(-1.0, 0.0, 0.0, speed, 0.08 * timeMultiplier);

            // Shoot Balls
            telemetry.addLine("State: Shooting Balls");
            telemetry.update();
            robot.setLauncherVelocity(LAUNCHER_TARGET_VELOCITY);

            // Wait until launcher reaches target velocity
            while (opModeIsActive() && robot.getLauncherVelocity() < LAUNCHER_MIN_VELOCITY) {
                telemetry.addData("Launcher Velocity", robot.getLauncherVelocity());
                telemetry.update();
                sleep(10);
            }

            robot.setWindmillPower(1.0);
            sleep(3000);
            robot.setWindmillPower(0);
            robot.setLauncherVelocity(0);

            // Leave Starting Position
            telemetry.addLine("State: Leaving Starting Position");
            telemetry.update();
            robot.mecanumDrive(-1.0, 0.0, 0.0, speed, 0.2 * timeMultiplier);

            // Collect Pollen
            telemetry.addLine("State: Collecting Pollen");
            telemetry.update();
            robot.mecanumDrive(0.0, 1.0, 0.0, speed, 1.2 * timeMultiplier);
            robot.setIntakePower(1.0);
            robot.mecanumDrive(1.0, 0.0, 0.0, speed, 0.7 * timeMultiplier);
            sleep(1200);
            robot.setIntakePower(0.0);

            // Park
            telemetry.addLine("State: Parking");
            telemetry.update();
            robot.mecanumDrive(0.0, -1.0, 0.0, speed, 0.2 * timeMultiplier);
            robot.mecanumDrive(-1.0, 0.0, 0.0, speed, 1.55 * timeMultiplier);
            robot.mecanumDrive(0.0, 1.0, 0.0, speed, 0.5 * timeMultiplier);

            robot.setDrivePower(0, 0, 0, 0);
            telemetry.addLine("Autonomous Mode Completed!");
            telemetry.update();
        }
    }
}
