package org.firstinspires.ftc.teamcode;

import org.firstinspires.ftc.teamcode.Mechanisms.RobotHardware;

public class Drivetrain {
    private final RobotHardware robot;

    public Drivetrain(RobotHardware robot) {
        this.robot = robot;
    }

    public void driveMecanum(double forward, double strafe, double rotate) {
        robot.mecanumDrive(forward, strafe, rotate);
    }

    public void stop() {
        robot.setDrivePower(0, 0, 0, 0);
    }
}
