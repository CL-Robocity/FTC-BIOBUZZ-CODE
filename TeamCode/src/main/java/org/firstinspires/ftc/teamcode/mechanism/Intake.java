package org.firstinspires.ftc.teamcode.mechanism;

import com.acmerobotics.dashboard.config.Config;

import org.firstinspires.ftc.teamcode.robot_hardware.Hardware;
import org.firstinspires.ftc.teamcode.vision.LimeLight;

@Config
public class Intake {
    private Hardware hardware;
    private LimeLight limeLight;

    private final double POWER = 1.0;
    public static double AREA_BLOCK = 1.5;

    private boolean holding;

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
            double ta = limeLight.hasTarget() ? limeLight.getTa() : 0.0;
            holding = ta >= AREA_BLOCK;
        } else {
            holding = false;
        }

        hardware.intake.setPower(holding ? 0.0 : POWER);
    }
}
