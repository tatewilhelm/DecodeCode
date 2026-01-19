package org.firstinspires.ftc.teamcode.util;

import com.pedropathing.geometry.Pose;

public class StateInfo {
    public static Pose endPose;
    public static Alliance alliance = Alliance.UNDEFINED;
    public enum Alliance {
        BLUE, RED, UNDEFINED;

        @Override
        public String toString()
        {
            String allianceString = null;
            switch (StateInfo.alliance) {
                case RED:
                    allianceString = "Red";
                    break;

                case BLUE:
                    allianceString = "Blue";
                    break;

                case UNDEFINED:
                    allianceString = "Undefined";
                    break;
            }
            return allianceString;
        }
    }
}
