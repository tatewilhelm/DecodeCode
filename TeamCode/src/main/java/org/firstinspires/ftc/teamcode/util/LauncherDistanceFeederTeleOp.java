package org.firstinspires.ftc.teamcode.util;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "Launcher Distance + Feeder", group = "TeleOp")
public class LauncherDistanceFeederTeleOp extends LinearOpMode {

    private DcMotorEx launcher;

    // Feeders
    private CRServo lower_red, lower_black, upper_red, upper_black;

    // Desmos regression: y = ax^3 + bx^2 + cx + d
    private static final double A = -0.0113342;
    private static final double B =  1.72486;
    private static final double C = -69.72252;
    private static final double D = 2208.47669;

    // Distance control
    private double distance = 0.0;
    private static final double STEP = 0.5;
    private static final double FAST_STEP = 2.0;

    private static final double MIN_DIST = 0.0;
    private static final double MAX_DIST = 200.0;

    // Edge detect
    private boolean upPrev, downPrev;
    private boolean feederPressedPrev = false;
    private boolean feederRunning = false;

    @Override
    public void runOpMode() {
        launcher = hardwareMap.get(DcMotorEx.class, "launcher");

        lower_red   = hardwareMap.get(CRServo.class, "lr");
        lower_black = hardwareMap.get(CRServo.class, "lb");
        upper_red   = hardwareMap.get(CRServo.class, "ur");
        upper_black = hardwareMap.get(CRServo.class, "ub");

        launcher.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        launcher.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        telemetry.addLine("Launcher distance → velocity");
        telemetry.addLine("GP1 Dpad Up/Down: distance");
        telemetry.addLine("GP1 X: toggle feeder");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            // Step size
            double step = (gamepad1.left_bumper || gamepad1.right_bumper)
                    ? FAST_STEP
                    : STEP;

            // Distance adjustment
            boolean up = gamepad1.dpad_up;
            boolean down = gamepad1.dpad_down;

            if (up && !upPrev) distance += step;
            if (down && !downPrev) distance -= step;

            upPrev = up;
            downPrev = down;

            // Clamp distance
            distance = Math.max(MIN_DIST, Math.min(MAX_DIST, distance));

            // Compute velocity
            double targetVelo = poly(distance);
            if (targetVelo < 0) targetVelo = 0;

            launcher.setVelocity(targetVelo);

            // ---- Feeder toggle (gamepad1) ----
            boolean feederPressed = gamepad1.x;
            if (feederPressed && !feederPressedPrev) {
                feederRunning = !feederRunning;
            }
            feederPressedPrev = feederPressed;

            if (feederRunning) {
                lower_red.setPower(-1);
                lower_black.setPower(-1);
                upper_red.setPower(-1);
                upper_black.setPower(1);
            } else {
                lower_red.setPower(0);
                lower_black.setPower(0);
                upper_red.setPower(0);
                upper_black.setPower(0);
            }

            // Telemetry
            telemetry.addData("Distance", "%.2f", distance);
            telemetry.addData("Target velo (ticks/s)", "%.0f", targetVelo);
            telemetry.addData("Actual velo", "%.0f", launcher.getVelocity());
            telemetry.addData("Feeder", feederRunning ? "ON" : "OFF");
            telemetry.update();
        }
    }

    private double poly(double x) {
        return (A * x * x * x) + (B * x * x) + (C * x) + D;
    }
}
