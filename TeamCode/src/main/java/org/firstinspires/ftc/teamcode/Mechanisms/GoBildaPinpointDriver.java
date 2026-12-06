package org.firstinspires.ftc.teamcode.Mechanisms;

import com.qualcomm.robotcore.hardware.HardwareDevice;
import com.qualcomm.robotcore.hardware.I2cAddr;
import com.qualcomm.robotcore.hardware.I2cDeviceSynch;
import com.qualcomm.robotcore.hardware.I2cDeviceSynchDevice;
import com.qualcomm.robotcore.hardware.configuration.annotations.DeviceProperties;
import com.qualcomm.robotcore.hardware.configuration.annotations.I2cDeviceType;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Driver for the goBILDA® Pinpoint Odometry Computer.
 */
@I2cDeviceType
@DeviceProperties(
        name = "goBILDA® Pinpoint Odometry Computer",
        xmlTag = "GoBildaPinpoint",
        description = "goBILDA® Pinpoint Odometry Computer"
)
public class GoBildaPinpointDriver extends I2cDeviceSynchDevice<I2cDeviceSynch> {

    public static final I2cAddr DEFAULT_ADDRESS = I2cAddr.create7bit(0x31);

    public enum DeviceStatus {
        NOT_READY(0),
        READY(1),
        CALIBRATING(2),
        FAULT_NO_PODS_DETECTED(3),
        FAULT_X_POD_NOT_DETECTED(4),
        FAULT_Y_POD_NOT_DETECTED(5),
        FAULT_BAD_MEM_SETS(6);

        private final int val;
        DeviceStatus(int val) { this.val = val; }
        public int getValue() { return val; }

        public static DeviceStatus fromInt(int val) {
            for (DeviceStatus s : values()) {
                if (s.val == val) return s;
            }
            return NOT_READY;
        }
    }

    public enum EncoderDirection {
        FORWARD(1),
        REVERSE(-1);

        private final int val;
        EncoderDirection(int val) { this.val = val; }
        public int getValue() { return val; }
    }

    public enum GoBildaOdometryPods {
        GOBILDA_4_BAR_PODS(19.89436789),
        GOBILDA_SWERVE_PODS(30.54631687);

        private final double ticksPerMm;
        GoBildaOdometryPods(double ticksPerMm) { this.ticksPerMm = ticksPerMm; }
        public double getTicksPerMm() { return ticksPerMm; }
    }

    public enum ReadData {
        ONLY_UPDATE_HEADING,
        ONLY_UPDATE_POSITION,
        ONLY_UPDATE_VELOCITY,
        UPDATE_ALL
    }

    // Register maps
    private static final int REG_DEVICE_ID = 1;
    private static final int REG_DEVICE_VERSION = 2;
    private static final int REG_DEVICE_STATUS = 3;
    private static final int REG_DEVICE_CONTROL = 4;
    private static final int REG_LOOP_TIME = 5;
    private static final int REG_ENCODER_X_OFFSET = 6;
    private static final int REG_ENCODER_Y_OFFSET = 7;
    private static final int REG_ENCODER_X_RESOLUTION = 8;
    private static final int REG_ENCODER_Y_RESOLUTION = 9;
    private static final int REG_ENCODER_DIRECTIONS = 10;
    private static final int REG_X_POSITION = 11;
    private static final int REG_Y_POSITION = 12;
    private static final int REG_H_POSITION = 13;
    private static final int REG_X_VELOCITY = 14;
    private static final int REG_Y_VELOCITY = 15;
    private static final int REG_H_VELOCITY = 16;
    private static final int REG_X_POD_ENCODER = 17;
    private static final int REG_Y_POD_ENCODER = 18;

    private Pose2D position = new Pose2D(DistanceUnit.MM, 0, 0, AngleUnit.DEGREES, 0);
    private Pose2D velocity = new Pose2D(DistanceUnit.MM, 0, 0, AngleUnit.DEGREES, 0);
    private DeviceStatus status = DeviceStatus.NOT_READY;
    private int loopTime = 0;
    private int xEncoderRaw = 0;
    private int yEncoderRaw = 0;

    public GoBildaPinpointDriver(I2cDeviceSynch deviceClient, boolean deviceClientIsOwned) {
        super(deviceClient, deviceClientIsOwned);
        this.deviceClient.setI2cAddress(DEFAULT_ADDRESS);
        this.deviceClient.engage();
    }

    @Override
    protected synchronized boolean doInitialize() {
        return true;
    }

    @Override
    public Manufacturer getManufacturer() {
        return Manufacturer.Other;
    }

    @Override
    public String getDeviceName() {
        return "goBILDA® Pinpoint Odometry Computer";
    }

    /**
     * Call this in loop to refresh cached position data from Pinpoint over I2C.
     */
    public void update() {
        update(ReadData.UPDATE_ALL);
    }

    public void update(ReadData data) {
        byte[] buffer = deviceClient.read(REG_DEVICE_STATUS, 40);
        ByteBuffer b = ByteBuffer.wrap(buffer).order(ByteOrder.LITTLE_ENDIAN);

        status = DeviceStatus.fromInt(b.getInt());
        b.getInt(); // device control
        loopTime = b.getInt();

        double xPos = b.getFloat();
        double yPos = b.getFloat();
        double hPos = b.getFloat();

        double xVel = b.getFloat();
        double yVel = b.getFloat();
        double hVel = b.getFloat();

        xEncoderRaw = b.getInt();
        yEncoderRaw = b.getInt();

        position = new Pose2D(DistanceUnit.MM, xPos, yPos, AngleUnit.RADIANS, hPos);
        velocity = new Pose2D(DistanceUnit.MM, xVel, yVel, AngleUnit.RADIANS, hVel);
    }

    public void setEncoderDirections(EncoderDirection xDirection, EncoderDirection yDirection) {
        int directions = (xDirection == EncoderDirection.REVERSE ? 1 : 0) |
                         (yDirection == EncoderDirection.REVERSE ? 2 : 0);
        deviceClient.write(REG_ENCODER_DIRECTIONS, TypeConversion.intToByteArray(directions, ByteOrder.LITTLE_ENDIAN));
    }

    public void setEncoderResolution(GoBildaOdometryPods podType) {
        setEncoderResolution(podType.getTicksPerMm());
    }

    public void setEncoderResolution(double ticksPerMm) {
        byte[] bytes = TypeConversion.floatToByteArray((float) ticksPerMm, ByteOrder.LITTLE_ENDIAN);
        deviceClient.write(REG_ENCODER_X_RESOLUTION, bytes);
        deviceClient.write(REG_ENCODER_Y_RESOLUTION, bytes);
    }

    public void setOffsets(double xOffsetMm, double yOffsetMm) {
        deviceClient.write(REG_ENCODER_X_OFFSET, TypeConversion.floatToByteArray((float) xOffsetMm, ByteOrder.LITTLE_ENDIAN));
        deviceClient.write(REG_ENCODER_Y_OFFSET, TypeConversion.floatToByteArray((float) yOffsetMm, ByteOrder.LITTLE_ENDIAN));
    }

    public void resetPosAndHeading() {
        deviceClient.write(REG_DEVICE_CONTROL, TypeConversion.intToByteArray(1, ByteOrder.LITTLE_ENDIAN));
    }

    public void recalibrateIMU() {
        deviceClient.write(REG_DEVICE_CONTROL, TypeConversion.intToByteArray(2, ByteOrder.LITTLE_ENDIAN));
    }

    public Pose2D getPosition() {
        return position;
    }

    public Pose2D getVelocity() {
        return velocity;
    }

    public DeviceStatus getDeviceStatus() {
        return status;
    }

    public int getLoopTime() {
        return loopTime;
    }

    public int getXEncoderRaw() {
        return xEncoderRaw;
    }

    public int getYEncoderRaw() {
        return yEncoderRaw;
    }

    private static class TypeConversion {
        public static byte[] intToByteArray(int value, ByteOrder order) {
            return ByteBuffer.allocate(4).order(order).putInt(value).array();
        }
        public static byte[] floatToByteArray(float value, ByteOrder order) {
            return ByteBuffer.allocate(4).order(order).putFloat(value).array();
        }
    }
}
