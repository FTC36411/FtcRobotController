package org.firstinspires.ftc.teamcode;

import org.firstinspires.ftc.teamcode.Mechanisms.RobotHardware;

public class Shooter {
    private final RobotHardware robot;

    public Shooter(RobotHardware robot) {
        this.robot = robot;
    }

    public void setAutoAimPower(double rangeInches) {
        if (!Double.isFinite(rangeInches) || rangeInches <= 0) {
            stop();
            return;
        }

        double range = Math.max(
                RobotConstants.MIN_AUTO_AIM_RANGE_INCHES,
                Math.min(RobotConstants.MAX_AUTO_AIM_RANGE_INCHES, rangeInches));
        double rangeFraction = (range - RobotConstants.MIN_AUTO_AIM_RANGE_INCHES)
                / (RobotConstants.MAX_AUTO_AIM_RANGE_INCHES
                - RobotConstants.MIN_AUTO_AIM_RANGE_INCHES);
        double targetRpm = RobotConstants.MIN_AUTO_AIM_RPM
                + rangeFraction * (RobotConstants.MAX_AUTO_AIM_RPM
                - RobotConstants.MIN_AUTO_AIM_RPM);
        robot.setLauncherVelocityRPMs(targetRpm);
    }

    public void setManualPower(double trigger) {
        double power = Math.max(0.0, Math.min(1.0, trigger));
        robot.setLauncherVelocityRPMs(RobotConstants.MANUAL_FLYWHEEL_RPM * power);
    }

    public void stop() {
        robot.setLauncherVelocityRPMs(0);
    }
}
