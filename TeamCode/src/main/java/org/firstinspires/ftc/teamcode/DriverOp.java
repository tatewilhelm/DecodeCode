package org.firstinspires.ftc.teamcode;

import com.bylazar.configurables.PanelsConfigurables;
import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.Pose;
import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.util.Robot;
import org.firstinspires.ftc.teamcode.util.StateInfo;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

import java.util.List;

@Configurable
@TeleOp(name = "DriverOp")
public class DriverOp extends OpMode {
    public Follower follower;
    public Robot robot;

    boolean targetLocked = false, feeder_running = false, intake_running = false, reverse = false,
            field_oriented = false, lift_up = true, low_speed_running = true;

    double targetLockOffset = 0, distanceVelocityOffset = 0, targetVelocity = 0;
    Pose goalPosition;
//    int setAllianceID, lockedID, disengagedID, redID, blueID;

    @Override
    public void init() {
        telemetry.setDisplayFormat(Telemetry.DisplayFormat.MONOSPACE);
        // Notify drivers if alliance has not been set via Auto or Manual DriverOp
//        setAllianceID = hardwareMap.appContext.getResources().getIdentifier("setalliance", "raw", hardwareMap.appContext.getPackageName());
        if (StateInfo.alliance == StateInfo.Alliance.UNDEFINED /* && setAllianceID != 0 */) {
//            SoundPlayer.getInstance().startPlaying(hardwareMap.appContext, setAllianceID);
            telemetry.speak("Undefined alliance. Left bumper for Blue, Right bumper for Red.");
        }
//
//        telemetry.speak();
//        // Load target locked and disengaged sounds
//        lockedID = hardwareMap.appContext.getResources().getIdentifier("locked", "raw", hardwareMap.appContext.getPackageName());
//        if (lockedID != 0)
//            SoundPlayer.getInstance().preload(hardwareMap.appContext, lockedID);
//        disengagedID = hardwareMap.appContext.getResources().getIdentifier("disengaged", "raw", hardwareMap.appContext.getPackageName());
//        if (disengagedID != 0)
//            SoundPlayer.getInstance().preload(hardwareMap.appContext, disengagedID);
//        blueID = hardwareMap.appContext.getResources().getIdentifier("blue", "raw", hardwareMap.appContext.getPackageName());
//        if (blueID != 0)
//            SoundPlayer.getInstance().preload(hardwareMap.appContext, blueID);
//        redID = hardwareMap.appContext.getResources().getIdentifier("red", "raw", hardwareMap.appContext.getPackageName());
//        if (redID != 0)
//            SoundPlayer.getInstance().preload(hardwareMap.appContext, redID);


        // Initialize the follower used for localization
        if (follower == null) {
            follower = Constants.createFollower(hardwareMap);
            PanelsConfigurables.INSTANCE.refreshClass(this);
        } else {
            follower = Constants.createFollower(hardwareMap);
        }

        // Set starting position based off StateInfo, if exists
        if (StateInfo.endPose == null) {
            // Assume that it's starting on blue side of far goal zone.
            follower.setStartingPose(new Pose(60, 9, Math.toRadians(90)));
        } else {
            follower.setStartingPose(StateInfo.endPose);
        }

        // Setting follower to drive mode.
        // Set value to false to turn off brake mode.
        follower.startTeleopDrive(true);

        // Initialize the robot class used for activating auxiliary functions.
        robot = new Robot(hardwareMap);
        goalPosition = robot.getAllianceGoalPose(StateInfo.alliance);
    }

    @Override
    public void init_loop() {
        if (gamepad1.leftBumperWasPressed() || gamepad2.leftBumperWasPressed()) {
            telemetry.speak("Blue selected");
            StateInfo.alliance = StateInfo.Alliance.BLUE;
            follower.setStartingPose(new Pose(60, 9, Math.toRadians(90)));
        }
        if (gamepad1.rightBumperWasPressed() || gamepad2.rightBumperWasPressed()) {
            telemetry.speak("Red selected");
            StateInfo.alliance = StateInfo.Alliance.RED;
            follower.setStartingPose(new Pose(84, 9, Math.toRadians(90)));
        }
        telemetry.addLine("Starting Pose (x, y, heading): " +
                follower.getPose());
        telemetry.addLine("Alliance: " + StateInfo.alliance.toString());
        goalPosition = robot.getAllianceGoalPose(StateInfo.alliance);
        telemetry.addLine("Press Start to begin DriverOp!!!!!");
        telemetry.addLine("      ^__^");
        telemetry.addLine("      (oo)\\_______");
        telemetry.addLine("      (__)\\       )\\/\\");
        telemetry.addLine("         ||----w |");
        telemetry.addLine("moo.     ||     ||");
        telemetry.update();
    }

    @Override
    public void loop() {

        StateInfo.endPose = follower.getPose();

        // ***********
        //    Input
        // ***********


        // Get driver input.
        double forward, strafe, turn;
        forward = gamepad1.left_stick_y;
        strafe = gamepad1.left_stick_x;
        turn = -gamepad1.right_stick_x;

        // Check if we ought to enable targetLocked mode
        if (gamepad2.rightBumperWasPressed())
            targetLocked = !targetLocked;

        // Check if intake needs to be switched on or off
        if (gamepad2.crossWasPressed())
            intake_running = !intake_running;

        // Check if feeder needs to be switched on or off
        if (gamepad2.circleWasPressed())
            feeder_running = !feeder_running;

        // We set reverse to dpad_left, instead of checking if pressed, because it should run
        // ONLY when pressed, and should not be toggleable like the rest.
        reverse = gamepad2.square;

        // *******************
        //    Process Input
        // *******************

        if (gamepad1.shareWasPressed()) {
            field_oriented = !field_oriented;
        }

        // Check if we need to run, stop, or reverse feed the intake
        if (reverse) robot.reverseIntake();
        else if (intake_running) robot.runIntake();
        else robot.stopIntake();


        // Same as above except with feeder
        if (reverse) {
            robot.reverseFeeder();
        } else if (feeder_running) {
            robot.runFeeder();
            robot.light1.setPosition(.5);
        } else {
            robot.stopFeeder();
            robot.light1.setPosition(0);

        }
//        if (reverse) {
//            robot.reverseFeeder();
//            feeder_running = false;
//        } else if (feeder_running
//                && !ball_detected_while_feeder_active
//                && last > Robot.BALL_DETECTION
//                && robot.getDistanceCM() <= Robot.BALL_DETECTION) {
//            robot.stopFeederUp();
//            robot.runFeederLow();
//            ball_detected_while_feeder_active = true;
//        } else if (feeder_running
//                && ball_detected_while_feeder_active) {
//            robot.stopFeederUp();
//            robot.runFeederLow();
//        } else if (feeder_running) {
//            robot.runFeeder();
//        } else {
//            ball_detected_while_feeder_active = false;
//            robot.stopFeeder();
//        }


        // The following code block controls driving and targetLocked mode.
        if (!targetLocked) {
            // Set launcher velocity according to left_trigger
            robot.setLauncherVelocity(gamepad2.left_trigger * 1300);
            targetVelocity = gamepad2.left_trigger * 1300;
        } else {
            // Offset Aim
            targetLockOffset += gamepad2.dpadRightWasPressed() ? .01 : 0;
            targetLockOffset -= gamepad2.dpadLeftWasPressed() ? .01 : 0;
            distanceVelocityOffset += gamepad2.dpadUpWasPressed() ? 4 : 0;
            distanceVelocityOffset -= gamepad2.dpadDownWasPressed() ? 4 : 0;

            targetLockOffset += gamepad2.left_stick_x / 300.0;

            // Reset targetLock offset
            if (gamepad2.share) {
                targetLockOffset = 0;
                distanceVelocityOffset = 0;
            }

            // We are locked onto our target.
            // Get the distance from our target, and set launcher based on that.
            double distance = follower.getPose().distanceFrom(goalPosition);
            robot.setLauncherVelocityOnDistance(distance + distanceVelocityOffset);
            targetVelocity = robot.getLauncherVelocityOnDistance(distance + distanceVelocityOffset);
            // The following code turns towards the target, it can operate on the huskyLens and the
            // localization. It will run off localization until we recognize the AprilTag on the
            // target. At that point, it switches to aiming at the AprilTag

            // Check which tag we need to be looking for.
            int id = 0;
            if (StateInfo.alliance == StateInfo.Alliance.BLUE)
                id = 20;
            if (StateInfo.alliance == StateInfo.Alliance.RED)
                id = 24;

            List<AprilTagDetection> detections = robot.getAprilTagDetections(id);

            // Can we see the AprilTag?
            if (true) {
                telemetry.addLine("LOCKED IN! Using Pedro.");
                // We cannot. We will determine the target heading based on the current position.
                double targetTheta = Robot.normalizeHeadingRadians(
                        Math.atan2(goalPosition.getY() - follower.getPose().getY(),
                                goalPosition.getX() - follower.getPose().getX())
                );
                double turnkP = 1.5; // Our error kP value.
                // Find the error between where we are and where we need to be.
                double error = Robot.normalizeHeadingRadians(
                        targetTheta - follower.getHeading() - targetLockOffset);
                turn = turnkP * error;
            } else {
                telemetry.addLine("LOCKED IN! Using Camera.");
                // Tag found — use its yaw (bearing) to align
                AprilTagDetection tag = detections.get(0);
                double turnkP = 0.006;
                double targetX = 320 * .7; // tune this
                double error = targetX - tag.center.x; // pixel X of the tag center in the frame
                turn = turnkP * error;
                telemetry.addLine("Turn:" + turn);
                telemetry.addLine("TargetX:" + targetX);
                telemetry.addLine("CenterX:" + tag.center.x);


            }

            // Check if the driver is turning or left bumper is pressed, if so, unlock on target.
            if (gamepad1.right_stick_x != 0 || gamepad2.left_bumper) {
                targetLocked = false;
            }
        }

        if (low_speed_running) {
            targetVelocity = Math.max(800, targetVelocity);
            if (targetVelocity == 800) {
                robot.setLauncherVelocity(800);
            }
        }

        if (gamepad2.triangleWasPressed()) {
            low_speed_running = !low_speed_running;
        }

        if (field_oriented) {
            forward = -forward;
            strafe = -strafe;
        }

        if (Math.abs(robot.launcher.getVelocity() - targetVelocity) >= 40) {
            robot.light0.setPosition(0);
        } else {
            robot.light0.setPosition(1);
        }
        // Set our drive based on driver input or P loops.
        follower.setTeleOpDrive(forward, strafe, turn, field_oriented,
                StateInfo.alliance == StateInfo.Alliance.RED ? Math.PI : 0);
        follower.update();

        if (gamepad1.leftBumperWasPressed()) {
            lift_up = !lift_up;
        }

        if (!lift_up) {
            robot.liftDown();
        } else {
            robot.liftUp();
        }


        // ***************
        //    Telemetry
        // ***************

        if (targetLocked) {
            telemetry.addLine("Target locked!");
        } else {
            telemetry.addLine("Driver controlled!");
        }

        telemetry.addLine("Launcher Velocity (actual): " + robot.launcher.getVelocity());
        telemetry.addLine("Launcher Velocity (target): " + targetVelocity);
        telemetry.addLine("Target Lock Offset: " + targetLockOffset);
        telemetry.addLine("Distance Lock Offset: " + distanceVelocityOffset);
        telemetry.addLine("Intake running: " + intake_running);
        telemetry.addLine("Feeder running: " + feeder_running);
        telemetry.addLine("Robot Pose (x, y, heading): " + follower.getPose());
        telemetry.addLine("Goal Pose (x, y, heading): " + goalPosition);
        telemetry.addLine("StateInfo Pose (x, y, heading): " + StateInfo.endPose);
//        telemetry.addLine("Ball Detected during Feeder: " + ball_detected_while_feeder_active);
        telemetry.addLine("PIDF: " + robot.launcher.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER).toString());

        telemetry.update();
    }
}
