package org.firstinspires.ftc.teamcode.util;

import com.pedropathing.geometry.Pose;
import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Robot
{
    public CRServo upLeft, upRight, lowLeft, lowRight;
    public DcMotorEx launcher, intake;
    public HuskyLens huskyLens;
    public DistanceSensor distanceSensor;
    public Pose redGoal, blueGoal;
    public static final double INTAKE_PWR = 1.0;
    public static final double FEEDER_PWR = 1.0;
    public static final double BALL_DETECTION = 8.0;



    public Robot(HardwareMap hardwareMap) {
        upLeft = hardwareMap.get(CRServo.class, "ul");
        upRight = hardwareMap.get(CRServo.class, "ur");
        lowLeft = hardwareMap.get(CRServo.class, "ll");
        lowRight = hardwareMap.get(CRServo.class, "lr");
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        launcher = hardwareMap.get(DcMotorEx.class, "launcher");
        huskyLens = hardwareMap.get(HuskyLens.class, "hl");

        launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(10,2,0,0));
        launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        huskyLens.selectAlgorithm(HuskyLens.Algorithm.TAG_RECOGNITION);

        redGoal = new Pose(128.5, 132);
        blueGoal = new Pose(15.5, 132);
    }

    public void runIntake()
    {
        intake.setPower(-INTAKE_PWR);
    }

    public void stopIntake()
    {
        intake.setPower(0);
    }

    public void reverseIntake()
    {
        intake.setPower(INTAKE_PWR);
    }

    public void runFeeder()
    {
        upLeft.setPower(-FEEDER_PWR);
        upRight.setPower(FEEDER_PWR);
        lowLeft.setPower(-FEEDER_PWR);
        lowRight.setPower(FEEDER_PWR);
    }

    public void stopFeeder()
    {
        upLeft.setPower(0);
        upRight.setPower(0);
        lowLeft.setPower(0);
        lowRight.setPower(0);
    }

    public void runFeederLow()
    {
        lowLeft.setPower(-FEEDER_PWR);
        lowRight.setPower(FEEDER_PWR);
    }

    public void stopFeederLow()
    {
        lowLeft.setPower(0);
        lowRight.setPower(0);
    }

    public void runFeederUp()
    {
        upLeft.setPower(-FEEDER_PWR);
        upRight.setPower(FEEDER_PWR);
    }

    public void stopFeederUp()
    {
        upLeft.setPower(0);
        upRight.setPower(0);
    }

    public void reverseFeeder()
    {
        upLeft.setPower(FEEDER_PWR);
        upRight.setPower(-FEEDER_PWR);
        lowLeft.setPower(FEEDER_PWR);
        lowRight.setPower(-FEEDER_PWR);
    }

    public void setLauncherVelocity(double velocity) {
        launcher.setVelocity(velocity);
    }

    public void setLauncherVelocityOnDistance(double x) {
        double maxDist = 120;
        double A = 0;
        double B =  -0.0184899;
        double C = 11.77032;
        double D = 1203.12595;
        x = Math.min(x, maxDist);
        setLauncherVelocity((A * x * x * x) + (B * x * x) + (C * x) + D);
    }

    public double getLauncherVelocityOnDistance(double x) {
        double maxDist = 120;
        double A = 0;
        double B =  -0.0184899;
        double C = 11.77032;
        double D = 1203.12595;
        x = Math.min(x, maxDist);
        return ((A * x * x * x) + (B * x * x) + (C * x) + D);
    }

    public static double normalizeHeadingRadians(double x)
    {
        while (x >= Math.PI) x -= 2*Math.PI;
        while (x < -Math.PI) x += 2*Math.PI;
        return x;
    }

    public Pose getAllianceGoalPose(StateInfo.Alliance alliance)
    {
        switch (alliance) {
            case RED:
                return redGoal;
            case BLUE:
            case UNDEFINED:
            default:
                return blueGoal;
        }
    }

}
