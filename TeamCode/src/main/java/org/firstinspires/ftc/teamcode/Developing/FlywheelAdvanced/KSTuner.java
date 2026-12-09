package org.firstinspires.ftc.teamcode.Developing.FlywheelAdvanced;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp
public class KSTuner extends OpMode {

    Flywheel flywheel = new Flywheel();

    public double kS = 0;
    @Override
    public void init() {
        flywheel.init(hardwareMap);
    }

    @Override
    public void loop() {
        flywheel.setMotorPower(kS);

    }
}
