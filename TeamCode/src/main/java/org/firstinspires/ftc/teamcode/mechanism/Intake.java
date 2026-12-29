package org.firstinspires.ftc.teamcode.mechanism;

import com.acmerobotics.dashboard.config.Config;

import org.firstinspires.ftc.teamcode.robot_hardware.Hardware;
import org.firstinspires.ftc.teamcode.vision.LimeLight;

/**
 * Controlla il motore dell'intake. Con autoStop attivo lo ferma quando la
 * Limelight vede una pallina avversaria grande e in basso nell'immagine
 * (area >= AREA_BLOCK e Y <= Y_MIN).
 * <p>
 * Utilizzo:
 * Chiamare intakeControl(run, reverse, autoStop) a ogni ciclo. reverse ha la
 * precedenza su tutto. AREA_BLOCK e Y_MIN si regolano da FTC Dashboard.
 */

@Config
public class Intake {
    Hardware hardware;
    LimeLight limeLight;

    private final double POWER = 1.0;
    public static double AREA_BLOCK = 8.0;
    public static double Y_MIN = -7.0;
    public static boolean holding;

    public Intake(Hardware hardware, LimeLight limeLight) {
        this.hardware = hardware;
        this.limeLight = limeLight;
    }

    public void intakeControl(boolean run, boolean reverse, boolean autoStop) {
        if (reverse) {
            holding = false;
            hardware.intake.setPower(-POWER);
            return;
        }

        if (!run) {
            holding = true;
            hardware.intake.setPower(0.0);
            return;
        }

        if (autoStop) {
            double ta = limeLight.getArea();
            double ty = limeLight.getY();
            holding = (ta >= AREA_BLOCK) && (ty <= Y_MIN);
        } else {
            holding = false;
        }

        hardware.intake.setPower(holding ? 0.0 : POWER);
    }
}
