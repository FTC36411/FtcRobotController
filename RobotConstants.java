package org.firstinspires.ftc.teamcode;

import org.firstinspires.ftc.teamcode.Mechanisms.RobotHardwareNames;

public final class RobotConstants {
    private RobotConstants() {}

    // Limelight configuration
    public static final String LIMELIGHT_NAME = "limelight";
    public static final String BLUE_HIVE_PIPELINE = "0";
    public static final int BLUE_HIVE_PIPELINE_INDEX = 0;
    public static final int RED_HIVE_PIPELINE = 1;
    public static final int HIVE_APRILTAG_PIPELINE = 2;
    public static final double HIVE_PIPELINE_INTERVAL_SECONDS = 0.30;
    public static final double HIVE_PIPELINE_SETTLE_SECONDS = 0.10;
    public static final double HIVE_TARGET_MAX_AGE_SECONDS = 0.70;
    public static final double LIMELIGHT_CAMERA_HEIGHT_INCHES = 12.0;
    public static final double LIMELIGHT_MOUNT_ANGLE_DEGREES = 0.0;
    public static final double LIMELIGHT_TARGET_HEIGHT_INCHES = 59.55;
    public static final double MAX_HIVE_TAG_COLOR_OFFSET_DEGREES = 20.0;

    // Hardware names owned by RobotHardwareNames
    public static final String LEFT_FRONT_NAME = RobotHardwareNames.LEFT_FRONT_DRIVE;
    public static final String RIGHT_FRONT_NAME = RobotHardwareNames.RIGHT_FRONT_DRIVE;
    public static final String LEFT_BACK_NAME = RobotHardwareNames.LEFT_BACK_DRIVE;
    public static final String RIGHT_BACK_NAME = RobotHardwareNames.RIGHT_BACK_DRIVE;
    public static final String FLYWHEEL_NAME = RobotHardwareNames.LAUNCHER;

    // Auto-aim PD tuning
    public static final double AIM_KP = 0.02;
    public static final double AIM_KD = 0.001;
    public static final double AIM_DEADBAND_DEGREES = 1.0;

    // Shooter RPM settings
    public static final double MANUAL_FLYWHEEL_RPM = 1450.0;
    public static final double TRIGGER_THRESHOLD = 0.10;
    public static final double MIN_AUTO_AIM_RANGE_INCHES = 29.0;
    public static final double MAX_AUTO_AIM_RANGE_INCHES = 36.0;
    public static final double MIN_AUTO_AIM_RPM = 1390.0;
    public static final double MAX_AUTO_AIM_RPM = 1500.0;
}
