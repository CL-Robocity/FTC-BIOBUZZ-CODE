package org.firstinspires.ftc.teamcode.mechanism.outtake;

import org.firstinspires.ftc.teamcode.robot_hardware.Hardware;

public class Flywheel {
    private final Hardware hardware;


    private static final


    public Flywheel(Hardware hardware) {
        this.hardware = hardware;
    }

    public void FlyControl(int FlyState) {
        hardware.lfm.setVelocityPIDFCoefficients();
        switch(FlyState){
            case 1:

        }

    }
}
