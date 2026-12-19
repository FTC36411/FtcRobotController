package org.firstinspires.ftc.teamcode.Developing.FlywheelAdvanced;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Flywheel {
    private DcMotorEx motor;

    private double encoderCPM = 28;

    private double gearRatio = 1;
    private double Kv, Ks, Kp;

    public void init(HardwareMap hwMap) {
        motor = hwMap.get(DcMotorEx.class, "Motor");
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    public void setMotorPower(double power) {
       motor.setPower(power);

    }

    public double getTicksPerSec(){
        return motor.getVelocity();
    }

    public double getRPM(){
        return ((getTicksPerSec()/encoderCPM) * 60)/ gearRatio;
    }
}
