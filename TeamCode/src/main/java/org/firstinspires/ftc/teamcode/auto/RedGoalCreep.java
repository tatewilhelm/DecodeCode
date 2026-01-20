//package org.firstinspires.ftc.teamcode.auto;
//
//import com.bylazar.telemetry.PanelsTelemetry;
//import com.bylazar.telemetry.TelemetryManager;
//import com.pedropathing.follower.Follower;
//import com.pedropathing.geometry.BezierCurve;
//import com.pedropathing.geometry.BezierLine;
//import com.pedropathing.geometry.Pose;
//import com.pedropathing.paths.PathChain;
//import com.pedropathing.util.Timer;
//import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//
//import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
//import org.firstinspires.ftc.teamcode.util.StateInfo;
//
//@Autonomous(name = "Red Goal Creep")
//public class RedGoalCreep extends OpMode {
//    private TelemetryManager panelsTelemetry; // Panels Telemetry instance
//    public Follower follower; // Pedro Pathing follower instance
//    private int pathState = 0; // Current autonomous path state (state machine)
//    private BlueAuto.Paths paths; // Paths defined in the Paths class
//    private boolean pathRunning = false;
//    private Timer pathTimer = new Timer();
//
//
//    public static class Paths {
//        public PathChain Path1;
//        public PathChain Path2;
//
//        public Paths(Follower follower) {
//            Path1 = follower.pathBuilder().addPath(
//                            new BezierCurve(
//                                    new Pose(128.707, 113.627),
//                                    new Pose(106.168, 110.825),
//                                    new Pose(107.097, 132.741)
//                            )
//                    ).setLinearHeadingInterpolation(Math.toRadians(180), Math.toRadians(180))
//
//                    .build();
//
//            Path2 = follower.pathBuilder().addPath(
//                            new BezierLine(
//                                    new Pose(107.097, 132.741),
//
//                                    new Pose(83.717, 132.693)
//                            )
//                    ).setTangentHeadingInterpolation()
//
//                    .build();
//        }
//    }
//
//
//    @Override
//    public void init() {
//        panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();
//
//        follower = Constants.createFollower(hardwareMap);
//        follower.setStartingPose(new Pose(108, 134.4, Math.toRadians(270)));
//
//        paths = new Paths(follower); // Build paths
//
//        panelsTelemetry.debug("Status", "Initialized");
//        panelsTelemetry.update(telemetry);
//
//        StateInfo.alliance = StateInfo.Alliance.BLUE;
//    }
//
//    @Override
//    public void loop() {
//        follower.update(); // Update Pedro Pathing
//        autonomousPathUpdate(); // Update autonomous state machine
//
//        if (pathState < 0)
//        {
//            requestOpModeStop();
//        }
//
//        // Log values to Panels and Driver Station
//        panelsTelemetry.debug("Path State", pathState);
//        panelsTelemetry.debug("X", follower.getPose().getX());
//        panelsTelemetry.debug("Y", follower.getPose().getY());
//        panelsTelemetry.debug("Heading", follower.getPose().getHeading());
//        panelsTelemetry.update(telemetry);
//    }
//
//    @Override
//    public void stop()
//    {
//        StateInfo.endPose = follower.getPose();
//    }
//
//
//    /** These change the states of the paths and actions. It will also reset the timers of the individual switches **/
//    public void setPathState(int pState) {
//        pathState = pState;
//        pathTimer.resetTimer();
//    }
//    public void autonomousPathUpdate() {
//        switch (pathState) {
//            case 0:
//                if (!pathRunning) {
//                    follower.followPath(paths.Scan); // Follow this path.
//                    pathRunning = true;
//                }
//                if (!follower.isBusy()) {
//                    pathRunning = false;
//                    setPathState(-1); // Update to next path state
//                }
//                break;
//        }
//    }
//}
