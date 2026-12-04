package org.firstinspires.ftc.teamcode.Developing;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.teamcode.Mechanisms.RobotHardware;

@Autonomous(name = "Meet 2 Autonomous (Iterative)")
public class Meet2Autonomous extends OpMode {
    private final RobotHardware robot = new RobotHardware();
    public final int LAUNCHER_TARGET_VELOCITY = 1400;
    public final int LAUNCHER_MIN_VELOCITY = 950;
    private final ElapsedTime stateTimer = new ElapsedTime();

    enum State {
        START,
        SHOOT_BALLS,
        LEAVE_STARTING_POSITION,
        COLLECT_POLLEN_FROM_PERIMETER,
        PARK,
        FINISHED
    }

    State state = State.START;

    @Override
    public void init() {
        robot.init(hardwareMap);
        state = State.START;
        telemetry.addData("Status", "Initialized");
    }

    @Override
    public void start() {
        stateTimer.reset();
        state = State.SHOOT_BALLS;
    }

    @Override
    public void loop() {
        switch (state) {
            case SHOOT_BALLS:
                robot.setLauncherVelocity(LAUNCHER_TARGET_VELOCITY);
                if (robot.getLauncherVelocity() >= LAUNCHER_MIN_VELOCITY) {
                    robot.setWindmillPower(1.0);
                }
                if (stateTimer.seconds() > 3.0) {
                    robot.setWindmillPower(0);
                    robot.setLauncherVelocity(0);
                    stateTimer.reset();
                    state = State.LEAVE_STARTING_POSITION;
                }
                break;

            case LEAVE_STARTING_POSITION:
                robot.mecanumDrive(0.0, 0.0, 1.0, 0.5);
                if (stateTimer.seconds() > 1.0) { // Rotate for 1 sec
                    stateTimer.reset();
                    state = State.COLLECT_POLLEN_FROM_PERIMETER;
                }
                break;

            case COLLECT_POLLEN_FROM_PERIMETER:
                robot.setIntakePower(1.0);
                robot.mecanumDrive(1.0, 0.0, 0.0, 0.5);
                if (stateTimer.seconds() > 2.0) { // Drive for 2 sec
                    robot.setIntakePower(0);
                    stateTimer.reset();
                    state = State.PARK;
                }
                break;

            case PARK:
                if (stateTimer.seconds() < 1.0) {
                    robot.mecanumDrive(-1.0, 0.0, 0.0, 0.5);
                } else if (stateTimer.seconds() < 2.0) {
                    robot.mecanumDrive(0.0, 0.0, -1.0, 0.5);
                } else {
                    robot.setDrivePower(0, 0, 0, 0);
                    state = State.FINISHED;
                }
                break;

            case FINISHED:
                robot.setDrivePower(0, 0, 0, 0);
                telemetry.addLine("Autonomous Mode Completed!");
                break;
        }

        telemetry.addData("Current State", state);
    }
}