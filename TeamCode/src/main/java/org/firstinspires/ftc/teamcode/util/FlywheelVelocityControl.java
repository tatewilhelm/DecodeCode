package org.firstinspires.ftc.teamcode.util;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "Flywheel Velocity Control", group = "TeleOp")
public class FlywheelVelocityControl extends LinearOpMode {

    private DcMotorEx flywheel;
    CRServo lower_red, lower_black, upper_red, upper_black;

    // Target velocity in ticks/second (encoder ticks per second)
    private double targetVelo = 0.0;

    // Tuning: how much the setpoint changes per button press
    private static final double STEP = 100.0;      // ticks/sec per press
    private static final double FAST_STEP = 500.0; // ticks/sec per press (with bumpers)

    // Simple edge-detect so holding a button doesn't spam changes every loop
    private boolean dpadUpPrev = false, dpadDownPrev = false;
    private boolean yPrev = false, aPrev = false;
    boolean feeder_running = false;
    boolean feeder_pressed = false;
    @Override
    public void runOpMode() {
        flywheel = hardwareMap.get(DcMotorEx.class, "launcher"); // <-- name in config
        lower_red = hardwareMap.get(CRServo.class, "lr");
        upper_red = hardwareMap.get(CRServo.class, "ur");
        lower_black = hardwareMap.get(CRServo.class, "lb");
        upper_black = hardwareMap.get(CRServo.class, "ub");

        flywheel.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER); // required for velocity control
        flywheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        telemetry.addLine("Flywheel velocity control ready.");
        telemetry.addLine("Dpad Up/Down: +/- step | Hold LB/RB for big step");
        telemetry.addLine("Y: preset high | A: stop");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            double step = (gamepad1.left_bumper || gamepad1.right_bumper) ? FAST_STEP : STEP;

            // Edge-detected setpoint changes
            boolean dpadUp = gamepad1.dpad_up;
            boolean dpadDown = gamepad1.dpad_down;

            if (dpadUp && !dpadUpPrev) targetVelo += step;
            if (dpadDown && !dpadDownPrev) targetVelo -= step;

            // Presets / stop
            boolean y = gamepad1.y;
            boolean a = gamepad1.a;

            if (y && !yPrev) targetVelo = 2500.0; // example preset (ticks/sec) - change to your robot
            if (a && !aPrev) targetVelo = 0.0;

            dpadUpPrev = dpadUp;
            dpadDownPrev = dpadDown;
            yPrev = y;
            aPrev = a;

            // Clamp so you don't go negative (unless you *want* reverse)
            if (targetVelo < 0) targetVelo = 0;

            // Apply velocity. The SDK handles closed-loop control.
            flywheel.setVelocity(targetVelo);

            // Choose step size
            if (gamepad2.squareWasPressed())
            {
                feeder_running = !feeder_running;
            }

            if (feeder_running)
            {
                lower_red.setPower(-1);
                lower_black.setPower(-1); //
                upper_red.setPower(-1); // bl
                upper_black.setPower(1);
            } else {
                lower_red.setPower(0);
                lower_black.setPower(0);
                upper_red.setPower(0);
                upper_black.setPower(0);
            }

            // Telemetry
            telemetry.addData("Target (ticks/s)", "%.0f", targetVelo);
            telemetry.addData("Actual (ticks/s)", "%.0f", flywheel.getVelocity());
            telemetry.addData("Power", "%.2f", flywheel.getPower());
            telemetry.addData("Encoder", flywheel.getCurrentPosition());
            telemetry.update();
        }
    }
}
