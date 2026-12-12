package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Mechanisms.RobotHardware;

@Autonomous(name = "Simple Auto")
public class SimpleAuto extends LinearOpMode {
    private final RobotHardware robot = new RobotHardware();

    @Override
    public void runOpMode() {
        robot.init(hardwareMap);
        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
            robot.mecanumDrive(1.0, 0.0, 0.0, 1.0, 0.5);
            robot.mecanumDrive(0.0, 1.0, 0.0, 1.0, 0.5);
            robot.setDrivePower(0, 0, 0, 0);
        }
    }
}
