package org.firstinspires.ftc.teamcode.mechanism.outtake;

import org.firstinspires.ftc.teamcode.robot_hardware.Hardware;

public class Flywheel {
    private final Hardware hardware;
    public static final double kp = 0;
    public static final double kd = 0;
    public static final double ki = 0;
    public static final double kf = 13.5;

    // private static final double FlywheelVelocity = 2700;


    public Flywheel(Hardware hardware) {
        this.hardware = hardware;
        hardware.rfm.setVelocityPIDFCoefficients(kp, ki, kd, kf);
        hardware.lfm.setVelocityPIDFCoefficients(kp, ki, kd, kf);
    }


    public void flyControl(boolean on, double flywheelVelocity) {
        double v = (on) ? flywheelVelocity : 0;
        hardware.rfm.setVelocity(v);
        hardware.lfm.setVelocity(v);
    }

    public void getVelocityRight() {
        hardware.rfm.getVelocity();
    }

    public void getVelocityLeft() {
        hardware.lfm.getVelocity();
    }

}
