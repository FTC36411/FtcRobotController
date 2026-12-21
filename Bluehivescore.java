package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name = "Blue Hive Score", group = "Competition")
public class Bluehivescore extends HiveScoreTeleOpBase {
    @Override
    protected int getHivePipeline() {
        return RobotConstants.BLUE_HIVE_PIPELINE;
    }

    @Override
    protected String getAllianceName() {
        return "Blue";
    }
}
