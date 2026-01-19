package org.firstinspires.ftc.teamcode.util;

import com.pedropathing.geometry.Pose;
import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Robot
{
    public CRServo upLeft, upRight, lowLeft, lowRight;
    public DcMotorEx launcher, intake;
    public HuskyLens huskyLens;
    public Pose redGoal, blueGoal;
    private static final double INTAKE_PWR = 0.6;
    private static final double FEEDER_PWR = 1.0;

    public Robot(HardwareMap hardwareMap) {
        upLeft = hardwareMap.get(CRServo.class, "ul");
        upRight = hardwareMap.get(CRServo.class, "ur");
        lowLeft = hardwareMap.get(CRServo.class, "ll");
        lowRight = hardwareMap.get(CRServo.class, "lr");
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        launcher = hardwareMap.get(DcMotorEx.class, "launcher");
        huskyLens = hardwareMap.get(HuskyLens.class, "hl");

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
        double A = -0.0113342;
        double B =  1.72486;
        double C = -69.72252;
        double D = 2208.47669;
        x = Math.min(x, maxDist);
        setLauncherVelocity((A * x * x * x) + (B * x * x) + (C * x) + D);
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
