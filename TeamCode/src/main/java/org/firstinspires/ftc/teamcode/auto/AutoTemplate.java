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
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;;
//import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
//
//@Autonomous(name = "Auto Template")
//public class AutoTemplate extends OpMode {
//    private TelemetryManager panelsTelemetry; // Panels Telemetry instance
//    public Follower follower; // Pedro Pathing follower instance
//    private int pathState = 0; // Current autonomous path state (state machine)
//    private Paths paths; // Paths defined in the Paths class
//    private boolean pathRunning = false;
//    private Timer pathTimer = new Timer();
//
//
//
//
//
//    /////////////////////////
//    // REPLACE PATHS HERE!!
//    /////////////////////////
//
//public static class Paths{}
//
//    @Override
//    public void init() {
//        panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();
//
//        follower = Constants.createFollower(hardwareMap);
//        follower.setStartingPose(new Pose(84.218793828892, 10.09, Math.toRadians(90)));
//
//        paths = new Paths(follower); // Build paths
//
//        panelsTelemetry.debug("Status", "Initialized");
//        panelsTelemetry.update(telemetry);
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
//    }
//
//
//    /** These change the states of the paths and actions. It will also reset the timers of the individual switches **/
//    public void setPathState(int pState) {
//        pathState = pState;
//        pathTimer.resetTimer();
//    }
//
//    public void autonomousPathUpdate() {
//        switch (pathState) {
//            case 0:
//                if (!pathRunning) {
//                    follower.followPath(paths.AliExpress); // Follow this path.
//                    pathRunning = true;
//                }
//                if (!follower.isBusy()) {
//                    pathRunning = false;
//                    setPathState(-1); // Update to next path state
//                }
//                break;
//
//        }
//    }
//}
