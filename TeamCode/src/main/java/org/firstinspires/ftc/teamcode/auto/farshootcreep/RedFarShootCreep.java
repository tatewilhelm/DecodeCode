package org.firstinspires.ftc.teamcode.auto.farshootcreep;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.PathChain;
import com.pedropathing.util.Timer;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.util.Robot;
import org.firstinspires.ftc.teamcode.util.StateInfo;

@Autonomous(name = "Red Far Shoot Creep Auto")
public class RedFarShootCreep extends OpMode {
    private TelemetryManager panelsTelemetry; // Panels Telemetry instance
    public Follower follower; // Pedro Pathing follower instance
    private int pathState = 0; // Current autonomous path state (state machine)
    private Paths paths; // Paths defined in the Paths class
    private boolean pathRunning = false;
    private final Timer pathTimer = new Timer();
    private Robot robot;


    public static class Paths {
        public PathChain shoot;
        public PathChain creep;

        public Paths(Follower follower) {
            shoot = follower.pathBuilder().addPath(
                            new BezierLine(
                                    new Pose(144 - 60.000, 9.000),

                                    new Pose(144 - 56.000, 20.000)
                            )
                    ).setLinearHeadingInterpolation(Math.toRadians(90), Math.toRadians(70))

                    .build();

            creep = follower.pathBuilder().addPath(
                            new BezierLine(
                                    new Pose(144 - 56.000, 20.000),

                                    new Pose(144 - 42, 15)
                            )
                    ).setLinearHeadingInterpolation(Math.toRadians(70), Math.toRadians(90))

                    .build();
        }
    }

    @Override
    public void init() {
        StateInfo.alliance = StateInfo.Alliance.RED;

        panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();
        follower = Constants.createFollower(hardwareMap);
        follower.setStartingPose(new Pose(144 - 60, 9, Math.toRadians(90)));

        paths = new Paths(follower); // Build paths

        panelsTelemetry.debug("Status", "Initialized");
        panelsTelemetry.update(telemetry);

        robot = new Robot(hardwareMap);
    }

    @Override
    public void loop() {
        follower.update(); // Update Pedro Pathing
        autonomousPathUpdate(); // Update autonomous state machine
        StateInfo.endPose = follower.getPose();

        if (pathState < 0) {
            requestOpModeStop();
        }

        // Log values to Panels and Driver Station
        panelsTelemetry.debug("Path State", pathState);
        panelsTelemetry.debug("X", follower.getPose().getX());
        panelsTelemetry.debug("Y", follower.getPose().getY());
        panelsTelemetry.debug("Heading", follower.getPose().getHeading());
        panelsTelemetry.debug("Velo Current", robot.launcher.getVelocity());
        panelsTelemetry.debug("Velo Target", robot.getLauncherVelocityOnDistance(robot.getAllianceGoalPose(StateInfo.Alliance.RED).distanceFrom(paths.shoot.endPoint())));
        panelsTelemetry.update(telemetry);
    }

    @Override
    public void stop() {
        StateInfo.endPose = follower.getPose();
        StateInfo.alliance = StateInfo.Alliance.RED;
    }


    /**
     * These change the states of the paths and actions. It will also reset the timers of the individual switches
     **/
    public void setPathState(int pState) {
        pathState = pState;
        pathTimer.resetTimer();
    }

    public void autonomousPathUpdate() {
        switch (pathState) {
            case 0:
                if (!pathRunning) {
                    robot.setLauncherVelocityOnDistance(robot.getAllianceGoalPose(StateInfo.Alliance.RED).distanceFrom(paths.shoot.endPoint()) - 10);
                    follower.followPath(paths.shoot); // Follow this path.
                    pathRunning = true;
                }
                if (!follower.isBusy()) {
                    pathRunning = false;
                    setPathState(1); // Update to next path state
                }
                break;
            case 1:
                if (pathTimer.getElapsedTimeSeconds() > 5) {
                    robot.runIntake();
                    robot.runFeeder();
                }
                if (pathTimer.getElapsedTimeSeconds() > 20) {
                    setPathState(2);
                }
                break;
            case 2:
                if (!pathRunning) {
                    follower.followPath(paths.creep); // Follow this path.
                    pathRunning = true;
                }
                if (!follower.isBusy()) {
                    pathRunning = false;
                    setPathState(-1); // Update to next path state
                }
                break;

        }
    }
}