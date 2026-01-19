
package org.firstinspires.ftc.teamcode.auto;
import com.pedropathing.util.Timer;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.TelemetryManager;
import com.bylazar.telemetry.PanelsTelemetry;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

import com.pedropathing.geometry.BezierLine;
import com.pedropathing.follower.Follower;
import com.pedropathing.paths.PathChain;
import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@Disabled
@Configurable // Panels
public class OldBlueAuto extends OpMode {
    DcMotorEx launcher, intake;
    CRServo lower_red, lower_black, upper_red, upper_black;
    private TelemetryManager panelsTelemetry; // Panels Telemetry instance
    public Follower follower; // Pedro Pathing follower instance
    private int pathState = 0; // Current autonomous path state (state machine)
    private Paths paths; // Paths defined in the Paths class
    private boolean pathRunning = false;
    private Timer pathTimer = new Timer();
    // Desmos regression: y = ax^3 + bx^2 + cx + d
    private static final double A = -0.0113342;
    private static final double B =  1.72486;
    private static final double C = -69.72252;
    private static final double D = 2208.47669;
    @Override
    public void init() {
        panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();

        follower = Constants.createFollower(hardwareMap);
        follower.setStartingPose(new Pose(60, 9, Math.toRadians(90)));

        paths = new Paths(follower); // Build paths

        panelsTelemetry.debug("Status", "Initialized");
        panelsTelemetry.update(telemetry);

        intake = hardwareMap.get(DcMotorEx.class, "intake");

        launcher = hardwareMap.get(DcMotorEx.class, "launcher");
        lower_red = hardwareMap.get(CRServo.class, "lr");
        upper_red = hardwareMap.get(CRServo.class, "ur");
        lower_black = hardwareMap.get(CRServo.class, "lb");
        upper_black = hardwareMap.get(CRServo.class, "ub");
        launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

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


    /** These change the states of the paths and actions. It will also reset the timers of the individual switches **/
        public void setPathState(int pState) {
            pathState = pState;
            pathTimer.resetTimer();
        }
        public void autonomousPathUpdate() {
            switch (pathState) {
                case 0:
                    launcher.setVelocity(1750);
                    if (!pathRunning) {
                        follower.followPath(paths.Scan);
                        pathRunning = true;
                    }
                    if (!follower.isBusy()) {
                        pathRunning = false;
                        setPathState(1);
                    }
                break;
            // spin up to 1700
            case 1:
                intake.setPower(-.6);
                lower_red.setPower(-1);
                lower_black.setPower(-1); //
                upper_red.setPower(1); // bl
                upper_black.setPower(1);
                //start running launcher and intake
                if (pathTimer.getElapsedTimeSeconds() > 10)
                {
                    setPathState(2);
                }

            case 2:
                    launcher.setVelocity(0);

                    if (!pathRunning) {
                        follower.followPath(paths.Approach1);
                        pathRunning = true;
                    }
                    if (!follower.isBusy()) {
                        pathRunning = false;
                        setPathState(3);
                    }
                    break;

            case 3:
                    if (!pathRunning) {
                        follower.followPath(paths.Pickup1);
                        pathRunning = true;
                    }
                    if (!follower.isBusy()) {
                        pathRunning = false;
                        setPathState(-1);
                    }
                    break;

            }
    }


}
    