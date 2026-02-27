package org.firstinspires.ftc.teamcode.util;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.geometry.Pose;
import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

import java.util.List;


@Configurable
public class Robot {
    public Servo left, right;
    public DcMotorEx launcher, intake, feeder;
    public Servo light0, light1;
    public DistanceSensor distanceSensor;
    public Pose redGoal, blueGoal;
    public AprilTagProcessor aprilTag;
    public VisionPortal visionPortal;
    public static final double INTAKE_PWR = 1;
    public static final double FEEDER_PWR = .5;
    public static final double BALL_DETECTION = 8.0;


    public Robot(HardwareMap hardwareMap) {
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        launcher = hardwareMap.get(DcMotorEx.class, "launcher");
        feeder = hardwareMap.get(DcMotorEx.class, "feeder");
        left = hardwareMap.get(Servo.class, "left");
        right = hardwareMap.get(Servo.class, "right");
        light0 = hardwareMap.get(Servo.class, "light0");
        light1 = hardwareMap.get(Servo.class, "light1");


        launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(150, .2, 0, 0));
        launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        redGoal = new Pose(136, 136);
        blueGoal = new Pose(8, 136);

        aprilTag = new AprilTagProcessor.Builder()
                .setDrawAxes(true)
                .setDrawCubeProjection(true)
                .setDrawTagOutline(true)
                // Optional: set tag library if using custom tags
                // .setTagLibrary(AprilTagGameDatabase.getCurrentGameTagLibrary())
                .build();

        // Build the Vision Portal (attach to webcam)
        visionPortal = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"))
                .addProcessor(aprilTag)
                .build();
    }

    public void runIntake() {
        intake.setPower(INTAKE_PWR);
    }

    public void stopIntake() {
        intake.setPower(0);
    }

    public void liftDown() {
        left.setPosition(1);
        right.setPosition(1);
    }

    public void liftUp() {
        left.setPosition(0);
        right.setPosition(0);
    }

    public void reverseIntake() {
        intake.setPower(-INTAKE_PWR);
    }

    public void runFeeder() {
        feeder.setPower(-FEEDER_PWR);
    }

    public void stopFeeder() {
        feeder.setPower(0);
    }


    public void reverseFeeder() {
        feeder.setPower(FEEDER_PWR);
    }

    public void setLauncherVelocity(double velocity) {
        launcher.setVelocity(velocity);
    }

    public void setLauncherVelocityOnDistance(double x) {
        setLauncherVelocity(getLauncherVelocityOnDistance(x + 16));
    }

    public double getLauncherVelocityOnDistance(double x) {
        double minDist = 20;
        double a = 0.00000690111;
        double b = -0.00303219;
        double c = 0.463858;
        double d = -23.55909;
        double g = 1328.92014;
        x = Math.max(x, minDist);
        return ((a * x * x * x * x) + (b * x * x * x) + (c * x * x) + d * x + g);
    }


    public static double normalizeHeadingRadians(double x) {
        while (x >= Math.PI) x -= 2 * Math.PI;
        while (x < -Math.PI) x += 2 * Math.PI;
        return x;
    }

    public Pose getAllianceGoalPose(StateInfo.Alliance alliance) {
        switch (alliance) {
            case RED:
                return redGoal;
            case BLUE:
            case UNDEFINED:
            default:
                return blueGoal;
        }
    }

    public List<AprilTagDetection> getAprilTagDetections(int filterID) {
        List<AprilTagDetection> detections = aprilTag.getDetections();
        if (filterID == -1) return detections;

        detections.removeIf(d -> d.id != filterID);
        return detections;
    }

    public void closeVisionPortal() {
        visionPortal.close();
    }

}
