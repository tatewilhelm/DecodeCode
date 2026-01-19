package org.firstinspires.ftc.teamcode.auto;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.PathChain;
import com.pedropathing.util.Timer;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.util.StateInfo;

@Autonomous(name = "Blue Auto")
public class BlueAuto extends OpMode {
    private TelemetryManager panelsTelemetry; // Panels Telemetry instance
    public Follower follower; // Pedro Pathing follower instance
    private int pathState = 0; // Current autonomous path state (state machine)
    private Paths paths; // Paths defined in the Paths class
    private boolean pathRunning = false;
    private Timer pathTimer = new Timer();

    public static class Paths {
        public PathChain Scan;
        public PathChain Approach1;
        public PathChain Pickup1;
        public PathChain GoLaunch1;

        public Paths(Follower follower) {
            Scan = follower.pathBuilder().addPath(
                            new BezierLine(
                                    new Pose(60.000, 9.000),

                                    new Pose(55.000, 79.000)
                            )
                    ).setLinearHeadingInterpolation(Math.toRadians(90), Math.toRadians(128))

                    .build();

            Approach1 = follower.pathBuilder().addPath(
                            new BezierLine(
                                    new Pose(55.000, 79.000),

                                    new Pose(42.000, 84.000)
                            )
                    ).setLinearHeadingInterpolation(Math.toRadians(128), Math.toRadians(180))

                    .build();

            Pickup1 = follower.pathBuilder().addPath(
                            new BezierLine(
                                    new Pose(42.000, 84.000),

                                    new Pose(18.000, 84.000)
                            )
                    ).setTangentHeadingInterpolation()

                    .build();

            GoLaunch1 = follower.pathBuilder().addPath(
                            new BezierLine(
                                    new Pose(18.000, 84.000),

                                    new Pose(54.000, 81.000)
                            )
                    ).setLinearHeadingInterpolation(Math.toRadians(180), Math.toRadians(128))

                    .build();
        }
    }

    @Override
    public void init() {
        panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();

        follower = Constants.createFollower(hardwareMap);
        follower.setStartingPose(new Pose(60, 9, Math.toRadians(90)));

        paths = new Paths(follower); // Build paths

        panelsTelemetry.debug("Status", "Initialized");
        panelsTelemetry.update(telemetry);

        StateInfo.alliance = StateInfo.Alliance.BLUE;
    }

    @Override
    public void loop() {
        follower.update(); // Update Pedro Pathing
        autonomousPathUpdate(); // Update autonomous state machine

        if (pathState < 0)
        {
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
    public void stop()
    {
        StateInfo.endPose = follower.getPose();
    }


    /** These change the states of the paths and actions. It will also reset the timers of the individual switches **/
    public void setPathState(int pState) {
        pathState = pState;
        pathTimer.resetTimer();
    }
    public void autonomousPathUpdate() {
        switch (pathState) {
            case 0:
                if (!pathRunning) {
                    follower.followPath(paths.Scan); // Follow this path.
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
