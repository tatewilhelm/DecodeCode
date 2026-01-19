package org.firstinspires.ftc.teamcode.util;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.util.StateInfo;

/**
 * Pre-match setup OpMode:
 * - Sets StateInfo.alliance
 * - Sets StateInfo.endPose to a start pose you choose (based on alliance + start location)
 *
 * Use this BEFORE running your real DriverOp.
 */
@Configurable
@TeleOp(name = "StateInfo Setup")
public class StateInfoSetup extends OpMode {

    // ----------------------------
    // Edit these poses in code
    // ----------------------------
    public static Pose BLUE_FAR_ZONE_START  = new Pose(60, 9,  Math.toRadians(90));
    public static Pose BLUE_GOAL_ZONE_START = new Pose(15.5, 132, Math.toRadians(180));

    public static Pose RED_FAR_ZONE_START   = new Pose(60, 135, Math.toRadians(-90));
    public static Pose RED_GOAL_ZONE_START  = new Pose(128.5, 132, Math.toRadians(0));

    // Optional constant heading offset if your coordinate system is rotated
    public static double HEADING_OFFSET_RAD = 0.0; // e.g. Math.toRadians(90)

    private enum StartLocation { FAR_ZONE, GOAL_ZONE }

    private StateInfo.Alliance selectedAlliance = StateInfo.Alliance.BLUE;
    private StartLocation selectedLocation = StartLocation.FAR_ZONE;

    // simple debounce (since stock FTC Gamepad doesn't have wasPressed)
    private boolean prevDpadLeft, prevDpadRight, prevDpadUp, prevDpadDown;
    private boolean prevA, prevB, prevX;

    @Override
    public void init() {
        telemetry.setDisplayFormat(Telemetry.DisplayFormat.MONOSPACE);
        telemetry.addLine("StateInfo Setup loaded.");
        telemetry.addLine("Use controls to set alliance + start pose.");
        telemetry.update();
    }

    @Override
    public void loop() {
        // Edge detection
        boolean dpadLeft  = gamepad1.dpad_left;
        boolean dpadRight = gamepad1.dpad_right;
        boolean dpadUp    = gamepad1.dpad_up;
        boolean dpadDown  = gamepad1.dpad_down;

        boolean a = gamepad1.a;
        boolean b = gamepad1.b;
        boolean x = gamepad1.x;

        // ----------------------------
        // Selection controls
        // ----------------------------
        // Dpad Left/Right: alliance
        if (dpadLeft && !prevDpadLeft)  selectedAlliance = StateInfo.Alliance.BLUE;
        if (dpadRight && !prevDpadRight) selectedAlliance = StateInfo.Alliance.RED;

        // Dpad Up/Down: start location
        if (dpadUp && !prevDpadUp)   selectedLocation = StartLocation.GOAL_ZONE;
        if (dpadDown && !prevDpadDown) selectedLocation = StartLocation.FAR_ZONE;

        // A: Apply -> writes to StateInfo
        if (a && !prevA) applyToStateInfo();

        // B: Clear endPose only
        if (b && !prevB) StateInfo.endPose = null;

        // X: Full reset
        if (x && !prevX) {
            StateInfo.endPose = null;
            StateInfo.alliance = StateInfo.Alliance.UNDEFINED;
        }

        // Save previous
        prevDpadLeft = dpadLeft;
        prevDpadRight = dpadRight;
        prevDpadUp = dpadUp;
        prevDpadDown = dpadDown;
        prevA = a;
        prevB = b;
        prevX = x;

        // ----------------------------
        // Telemetry
        // ----------------------------
        telemetry.clearAll();
        telemetry.addLine("=== StateInfo Setup ===");
        telemetry.addLine("Dpad Left=BLUE | Right=RED");
        telemetry.addLine("Dpad Down=FAR  | Up=GOAL");
        telemetry.addLine("A: APPLY   B: clear endPose   X: reset all");
        telemetry.addLine("");

        telemetry.addLine("Selected alliance: " + selectedAlliance);
        telemetry.addLine("Selected start:    " + selectedLocation);
        telemetry.addLine("Preview pose:      " + computeSelectedPose());

        telemetry.addLine("");
        telemetry.addLine("StateInfo.alliance: " + StateInfo.alliance);
        telemetry.addLine("StateInfo.endPose:  " + StateInfo.endPose);
        telemetry.update();
    }

    private void applyToStateInfo() {
        StateInfo.alliance = selectedAlliance;
        StateInfo.endPose = computeSelectedPose();
    }

    private Pose computeSelectedPose() {
        Pose base;
        if (selectedAlliance == StateInfo.Alliance.RED) {
            base = (selectedLocation == StartLocation.GOAL_ZONE) ? RED_GOAL_ZONE_START : RED_FAR_ZONE_START;
        } else {
            // default BLUE if UNDEFINED selectedAlliance is never set to UNDEFINED here
            base = (selectedLocation == StartLocation.GOAL_ZONE) ? BLUE_GOAL_ZONE_START : BLUE_FAR_ZONE_START;
        }

        // apply heading offset
        double h = base.getHeading() + HEADING_OFFSET_RAD;
        return new Pose(base.getX(), base.getY(), h);
    }
}
