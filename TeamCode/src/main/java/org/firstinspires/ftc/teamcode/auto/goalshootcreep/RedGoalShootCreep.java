package org.firstinspires.ftc.teamcode.auto.goalshootcreep;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierCurve;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.PathChain;
import com.pedropathing.util.Timer;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.util.Robot;
import org.firstinspires.ftc.teamcode.util.StateInfo;

@Autonomous(name = "Red Goal Shoot Creep Auto")
public class RedGoalShootCreep extends OpMode {
    private TelemetryManager panelsTelemetry; // Panels Telemetry instance
    public Follower follower; // Pedro Pathing follower instance
    private int pathState = 0; // Current autonomous path state (state machine)
    private Paths paths; // Paths defined in the Paths class
    private boolean pathRunning = false;
    private final Timer pathTimer = new Timer();

    private Robot robot;


    public static class Paths {
        public PathChain shoot;

        public Paths(Follower follower) {
            shoot = follower.pathBuilder().addPath(
                            new BezierCurve(
                                    new Pose(144 - 15.203, 113.425),
                                    new Pose(144 - 59.010, 112.463),
                                    new Pose(144 - 59.173, 134.180)
                            )
                    ).setLinearHeadingInterpolation(Math.toRadians(180), Math.toRadians(0))

                    .build();
        }
    }

    @Override

    public void init() {
        robot = new Robot(hardwareMap);
        panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();
        StateInfo.alliance = StateInfo.Alliance.RED;

        follower = Constants.createFollower(hardwareMap);
        follower.setStartingPose(new Pose(144 - 13.68429172510519, 111.4053295932679, Math.toRadians(180)));

        paths = new Paths(follower); // Build paths

        panelsTelemetry.debug("Status", "Initialized");
        panelsTelemetry.update(telemetry);
    }

    @Override
    public void loop() {
        follower.update(); // Update Pedro Pathing
        autonomousPathUpdate(); // Update autonomous state machine

        if (pathState < 0) {
            requestOpModeStop();
        }

        // Log values to Panels and Driver Station
        panelsTelemetry.debug("Path State", pathState);
        panelsTelemetry.debug("X", follower.getPose().getX());
        panelsTelemetry.debug("Y", follower.getPose().getY());
        panelsTelemetry.debug("Heading", follower.getPose().getHeading());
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
                    follower.followPath(paths.shoot); // Follow this path.
                    pathRunning = true;
                    robot.setLauncherVelocityOnDistance(robot.getAllianceGoalPose(StateInfo.Alliance.RED).distanceFrom(paths.shoot.endPoint()));
                }
                if (!follower.isBusy()) {
                    pathRunning = false;
                    setPathState(1); // Update to next path state
                }
                break;

            case 1:
                //start running feeder and intake
                //start running feeder and intake
                if (Math.abs(robot.launcher.getVelocity() -
                        robot.getLauncherVelocityOnDistance(
                                robot.getAllianceGoalPose(StateInfo.Alliance.RED).distanceFrom(paths.shoot.endPoint())))
                        >= 60
                ) {
                    robot.stopFeeder();
                    robot.stopIntake();
                } else {
                    if (pathTimer.getElapsedTimeSeconds() > 3) {
                        robot.runIntake();
                        robot.runFeeder();
                    }
                }

                if (pathTimer.getElapsedTimeSeconds() > 15) {
                    setPathState(-1);
                }
                break;
        }
    }
}