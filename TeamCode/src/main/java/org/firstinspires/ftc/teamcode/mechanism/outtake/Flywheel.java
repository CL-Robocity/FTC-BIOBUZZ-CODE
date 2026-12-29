package org.firstinspires.ftc.teamcode.mechanism.outtake;

import com.acmerobotics.dashboard.config.Config;

import org.firstinspires.ftc.teamcode.robot_hardware.Hardware;

/**
 * Controlla in velocità i due motori del flywheel, con coefficienti PIDF
 * modificabili da FTC Dashboard.
 * <p>
 * Utilizzo:
 * Chiamare flyControl(on, velocità) a ogni ciclo, con la velocità in tick/s
 * (es. 2700).
 */

@Config
public class Flywheel {
    private final Hardware hardware;
    public static double kp = 0;
    public static double ki = 0;
    public static double kd = 0;
    public static double kf = 13.5;
    private double lastKp = Double.NaN, lastKi, lastKd, lastKf;

    public Flywheel(Hardware hardware) {
        this.hardware = hardware;
    }

    public void applyNewPIDF() {
        if (kp == lastKp && ki == lastKi && kd == lastKd && kf == lastKf) return;
        hardware.lfm.setVelocityPIDFCoefficients(kp, ki, kd, kf);
        hardware.rfm.setVelocityPIDFCoefficients(kp, ki, kd, kf);
        lastKp = kp;
        lastKi = ki;
        lastKd = kd;
        lastKf = kf;
    }

    public void flyControl(boolean on, double flywheelVelocity) {
        applyNewPIDF();
        double v = (on) ? flywheelVelocity : 0;
        hardware.rfm.setVelocity(v);
        hardware.lfm.setVelocity(v);
    }

    public double getVelocityRight() {
        return hardware.rfm.getVelocity();
    }

    public double getVelocityLeft() {
        return hardware.lfm.getVelocity();
    }

}
