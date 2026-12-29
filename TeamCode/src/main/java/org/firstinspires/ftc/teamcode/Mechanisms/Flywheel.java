package org.firstinspires.ftc.teamcode.Mechanisms;

import static android.os.SystemClock.sleep;
import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;
import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.FLOAT;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

/**
 * Hardware Abstraction Class for the Robot.
 * This class fetches all hardware components from the HardwareMap using
 * {@link RobotHardwareNames} and configures their directions, brake modes, and motor modes.
 */
public class Flywheel {

    // Hardware components
    public DcMotorEx motor = null;
    public IMU       imu = null;
    public String    initStatus = "OK";

    private double   kP = 2.5, kF = 0.5;
    private int      goBildaPPR = 28;     //Default Motor Pulses (Ticks) Per Revolution

    /**
     * Initialize all hardware components from the supplied HardwareMap.
     *
     * @param hwMap The HardwareMap instance from the current OpMode.
     */
    public void init(HardwareMap hwMap) {
        StringBuilder statusLog = new StringBuilder();

        // Safe hardware retrieval
        motor = getHardware(hwMap, DcMotorEx.class, RobotHardwareNames.LAUNCHER, statusLog);
        imu = getHardware(hwMap, IMU.class, RobotHardwareNames.IMU, statusLog);

        // Component setup
        if (motor != null) {
            motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            motor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(40, 0, 0, 12.5));
        }

        if (imu != null) {
            try {
                RevHubOrientationOnRobot RevOrientation = new RevHubOrientationOnRobot(
                        RevHubOrientationOnRobot.LogoFacingDirection.LEFT,
                        RevHubOrientationOnRobot.UsbFacingDirection.UP
                );
                imu.initialize(new IMU.Parameters(RevOrientation));
            } catch (Exception e) {
                statusLog.append("IMU Error: ").append(e.getMessage()).append("\n");
            }
        }

        initStatus = statusLog.length() == 0 ? "OK" : statusLog.toString();
    }

    private <T> T getHardware(HardwareMap hwMap, Class<T> classOrInterface, String name, StringBuilder statusLog) {
        try {
            return hwMap.get(classOrInterface, name);
        } catch (Exception e) {
            statusLog.append("Missing: ").append(name).append(" (").append(classOrInterface.getSimpleName()).append("); ");
            return null;
        }
    }

    /**
     * Get current velocity of the launcher motor.
     * @return Velocity in encoder ticks per second.
     */
    public double getVelocity() {
        return motor != null ? motor.getVelocity() : -999;
    }

    /**
     * Get current velocity of the launcher motor in DPS (Degrees Per Second).
     * @return Velocity in DPS.
     */
    public double getDPS() {
        return motor == null ? -999 : (motor.getVelocity(AngleUnit.DEGREES));
    }

    /**
     * Get current velocity of the launcher motor in RPMs.
     * @return Velocity in RPMs.
     */
    public double getRPM() {
        // DPS to RPM: 60sec/min * 1rev/360deg = 1/6 (~0.1667)
        // TPS to RPM: 60sec/min * 1rev/28ticks =
        return motor == null ? -999 : ( (motor.getVelocity()/goBildaPPR) * 60);
    }

    /**
     * Get ratio of motor ticks to degrees.
     * @return Ticks Per Degree.
     */
    public double getTPD() {
        return motor == null ? -999 : (motor.getVelocity() / motor.getVelocity(AngleUnit.DEGREES));
    }

    /**
     * Set target velocity for the launcher motor in encoder ticks per second.
     * @param velocity Target velocity in encoder ticks/sec.
     */
    public void setVelocity(double velocity) {

        if (motor != null) {
            motor.setVelocityPIDFCoefficients(kP,0.0,0.0,kF);
            motor.setVelocity(velocity);
        }
    }

    /**
     * Set target velocity for the launcher motor in Revolutions Per Minute.
     * @param rpms Target velocity in RPMs.
     */
    public void setRPMs(double rpms) {
        // RPM to DPS:  360deg/rev * 1min/60s = 6
        if (motor != null) motor.setVelocity(rpms*(6.0/100),AngleUnit.DEGREES);
    }

    /**
     * Set updated coefficients for internal PID-Feedforward control
     * @param newP New Proportional control coefficient
     * @param newF New Feedforward control coefficient
     */
    public void setPFCoefficients(double newP, double newF) {
        kP = newP;
        kF = newF;
    }


    /**
     * Gets heading of robot at current time
     * @return robot heading (degrees)
     */
    public double getHeading() {
        double angle = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
        while (angle > 180) {
            angle -= 360; // subtract until in target range
        }
        while (angle <= -180) {
            angle += 360; // add until in target range
        }
        return angle;
    }

}
