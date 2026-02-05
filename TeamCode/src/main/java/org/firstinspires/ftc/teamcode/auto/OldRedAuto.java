
package org.firstinspires.ftc.teamcode.auto;

import com.pedropathing.util.Timer;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.TelemetryManager;
import com.bylazar.telemetry.PanelsTelemetry;

import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.util.Robot;
import org.firstinspires.ftc.teamcode.util.StateInfo;

import com.pedropathing.geometry.BezierLine;
import com.pedropathing.follower.Follower;
import com.pedropathing.paths.PathChain;
import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@Autonomous(name = "Red Auto")
@Configurable // Panels
public class OldRedAuto extends OpMode {
    private TelemetryManager panelsTelemetry; // Panels Telemetry instance
    public Follower follower; // Pedro Pathing follower instance
    private Robot robot;
    private int pathState = 0; // Current autonomous path state (state machine)
    private Paths paths; // Paths defined in the Paths class
    private boolean pathRunning = false;
    private Timer pathTimer = new Timer();

    @Override
    public void init() {
        panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();

        follower = Constants.createFollower(hardwareMap);
        follower.setStartingPose(new Pose(144-60, 9, Math.toRadians(90)));

        paths = new Paths(follower); // Build paths

        panelsTelemetry.debug("Status", "Initialized");
        panelsTelemetry.update(telemetry);

        robot = new Robot(hardwareMap);
        StateInfo.alliance = StateInfo.Alliance.RED;
        StateInfo.endPose = follower.getPose();
    }

    @Override
    public void loop() {
        follower.update(); // Update Pedro Pathing
        autonomousPathUpdate(); // Update autonomous state machine
        StateInfo.endPose = follower.getPose();

        if (pathState < 0) {
            StateInfo.endPose = follower.getPose();
            requestOpModeStop();
        }

        // Log values to Panels and Driver Station
        panelsTelemetry.debug("Path State", pathState);
        panelsTelemetry.debug("X", follower.getPose().getX());
        panelsTelemetry.debug("Y", follower.getPose().getY());
        panelsTelemetry.debug("Heading", follower.getPose().getHeading());
        panelsTelemetry.update(telemetry);
    }


    public static class Paths {
        public PathChain Scan;
        public PathChain Approach;
        public PathChain Pickup;
        public PathChain Shoot;
        public PathChain Approach2;

        public PathChain Pickup2;
        public PathChain Shoot2;

        public Paths(Follower follower) {
            Scan = follower.pathBuilder().addPath(
                            new BezierLine(
                                    new Pose(144-60.000, 9.000),

                                    new Pose(144-57.41374474053296, 85.88499298737727)
                            )
                    ).setLinearHeadingInterpolation(Math.toRadians(90), Math.toRadians(50))

                    .build();

            Approach = follower.pathBuilder().addPath(
                            new BezierLine(
                                    new Pose(144-57.41374474053296, 85.88499298737727),

                                    new Pose(144-49.000, 82)
                            )
                    ).setLinearHeadingInterpolation(Math.toRadians(50), Math.toRadians(0))

                    .build();

            Pickup = follower.pathBuilder().addPath(
                            new BezierLine(
                                    new Pose(144-49.000, 82),

                                    new Pose(144-25.000, 82)
                            )
                    ).setTangentHeadingInterpolation()

                    .build();

            Shoot = follower.pathBuilder().addPath(
                            new BezierLine(
                                    new Pose(144-25.000, 82),

                                    new Pose(144-57.41374474053296, 85.88499298737727)
                            )
                    ).setLinearHeadingInterpolation(Math.toRadians(0), Math.toRadians(50))

                    .build();
            Approach2 = follower.pathBuilder().addPath(
                            new BezierLine(
                                    new Pose(144-57.41374474053296, 85.88499298737727),

                                    new Pose(144-49.000, 82 - 24)
                            )
                    ).setLinearHeadingInterpolation(Math.toRadians(50), Math.toRadians(0))

                    .build();
            Pickup2 = follower.pathBuilder().addPath(
                            new BezierLine(
                                    new Pose(144-49.000, 82 - 24),

                                    new Pose(144-25.000, 82 - 24)
                            )
                    ).setTangentHeadingInterpolation()

                    .build();
            Shoot2 = follower.pathBuilder().addPath(
                            new BezierLine(
                                    new Pose(144-25.000, 82 - 24),

                                    new Pose(144-57.41374474053296, 85.88499298737727)
                            )
                    ).setLinearHeadingInterpolation(Math.toRadians(0), Math.toRadians(50))

                    .build();
        }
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
                // spin up
                robot.setLauncherVelocityOnDistance(robot.getAllianceGoalPose(StateInfo.Alliance.RED).distanceFrom(paths.Scan.endPoint()) - 16);
                if (!pathRunning) {
                    follower.followPath(paths.Scan);
                    pathRunning = true;
                }
                if (!follower.isBusy()) {
                    pathRunning = false;
                    setPathState(1);
                }
                break;
            case 1:
                //start running feeder and intake
                if (robot.launcher.getVelocity() -
                        robot.getLauncherVelocityOnDistance(
                                robot.getAllianceGoalPose(StateInfo.Alliance.RED).distanceFrom(paths.Scan.endPoint()) - 16)
                        >= 60
                ) {
                    robot.stopFeeder();
                    robot.stopIntake();
                } else {
                    if (pathTimer.getElapsedTimeSeconds() > 1) {
                        robot.runIntake();
                        robot.runFeeder();
                    }
                }



                if (pathTimer.getElapsedTimeSeconds() > 6) {
                    setPathState(2);
                }
                break;

            case 2:
                robot.setLauncherVelocity(0);
                robot.runIntake();
                robot.runFeeder();
                if (!pathRunning) {
                    follower.followPath(paths.Approach);
                    pathRunning = true;
                }
                if (!follower.isBusy()) {
                    pathRunning = false;
                    setPathState(3);
                }
                break;

            case 3:
                robot.stopFeederUp();
                if (!pathRunning) {
                    follower.followPath(paths.Pickup, .25, true);
                    pathRunning = true;
                }
                if (!follower.isBusy()) {
                    pathRunning = false;
                    setPathState(4);
                }
                break;

            case 4:
                robot.stopIntake();
                robot.stopFeeder();

                robot.setLauncherVelocityOnDistance(robot.getAllianceGoalPose(StateInfo.Alliance.RED).distanceFrom(paths.Shoot.endPoint()) - 16);
                if (!pathRunning) {
                    follower.followPath(paths.Shoot);
                    pathRunning = true;
                }
                if (!follower.isBusy()) {
                    pathRunning = false;
                    setPathState(5);
                }
                break;

            case 5:
                //start running feeder and intake
                //start running feeder and intake
                if (robot.launcher.getVelocity() -
                        robot.getLauncherVelocityOnDistance(
                                robot.getAllianceGoalPose(StateInfo.Alliance.RED).distanceFrom(paths.Scan.endPoint()) - 16)
                        >= 60
                ) {
                    robot.stopFeeder();
                    robot.stopIntake();
                } else {
                    if (pathTimer.getElapsedTimeSeconds() > 1) {
                        robot.runIntake();
                        robot.runFeeder();
                    }
                }

                if (pathTimer.getElapsedTimeSeconds() > 6) {
                    setPathState(6);
                }
                break;

            case 6:
                robot.setLauncherVelocity(0);
                robot.runIntake();
                robot.runFeeder();

                if (!pathRunning) {
                    follower.followPath(paths.Approach2);
                    pathRunning = true;
                }
                if (!follower.isBusy()) {
                    pathRunning = false;
                    setPathState(7);
                }
                break;

            case 7:
                if (!pathRunning) {
                    robot.stopFeederUp();
                    follower.followPath(paths.Pickup2, .25, true);
                    pathRunning = true;
                }
                if (!follower.isBusy()) {
                    pathRunning = false;
                    setPathState(8);
                }
                break;

            case 8:
                robot.stopIntake();
                robot.stopFeeder();

                robot.setLauncherVelocityOnDistance(robot.getAllianceGoalPose(StateInfo.Alliance.RED).distanceFrom(paths.Shoot2.endPoint()) - 16);
                if (!pathRunning) {
                    follower.followPath(paths.Shoot2);
                    pathRunning = true;
                }
                if (!follower.isBusy()) {
                    pathRunning = false;
                    setPathState(9);
                }
                break;
            case 9:
                //start running feeder and intake
                //start running feeder and intake
                if (robot.launcher.getVelocity() -
                        robot.getLauncherVelocityOnDistance(
                                robot.getAllianceGoalPose(StateInfo.Alliance.RED).distanceFrom(paths.Scan.endPoint()) - 16)
                        >= 60
                ) {
                    robot.stopFeeder();
                    robot.stopIntake();
                } else {
                    if (pathTimer.getElapsedTimeSeconds() > 1) {
                        robot.runIntake();
                        robot.runFeeder();
                    }
                }
                if (pathTimer.getElapsedTimeSeconds() > 6) {
                    setPathState(-1);
                }
                break;

        }
    }


}
    