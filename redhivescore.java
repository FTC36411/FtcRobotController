package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name = "Red Hive Score", group = "Competition")
public class Redhivescore extends HiveScoreTeleOpBase {
    @Override
    protected int getHivePipeline() {
        return RobotConstants.RED_HIVE_PIPELINE;
    }

    @Override
    protected String getAllianceName() {
        return "Red";
    }
}
