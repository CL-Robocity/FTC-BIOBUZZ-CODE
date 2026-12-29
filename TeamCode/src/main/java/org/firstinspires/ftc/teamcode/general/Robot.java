package org.firstinspires.ftc.teamcode.general;

import android.annotation.SuppressLint;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.mechanism.Intake;
import org.firstinspires.ftc.teamcode.mechanism.outtake.Allignshoot;
import org.firstinspires.ftc.teamcode.mechanism.outtake.Flywheel;
import org.firstinspires.ftc.teamcode.mechanism.outtake.Mira;
import org.firstinspires.ftc.teamcode.movmts.StandardMvmnt;
import org.firstinspires.ftc.teamcode.robot_hardware.Hardware;
import org.firstinspires.ftc.teamcode.vision.LimeLight;
import org.firstinspires.ftc.teamcode.vision.Logitech;

/**
 * Contenitore di tutto il robot: crea e raccoglie hardware, visione (Limelight e
 * Logitech), torretta, flywheel, intake e movimento.
 * <p>
 * Utilizzo:
 * new Robot(hardwareMap, telemetry) in inizializzazione; Start(alleanza) dopo
 * waitForStart(); Update() a ogni ciclo; Stop() alla fine.
 */

public class Robot {

    public Hardware hardware;
    public LimeLight limelight;
    public Allignshoot align;
    public StandardMvmnt standardMvmnt;
    public Logitech logitech;
    public Flywheel flywheel;
    public Intake intake;
    public Mira mira;

    @SuppressLint("NotConstructor")

    public Robot(HardwareMap hw, Telemetry telemetry) throws InterruptedException {
        hardware = new Hardware(hw, telemetry);
        limelight = new LimeLight(hw);
        align = new Allignshoot(hardware);
        logitech = new Logitech(hw, telemetry);
        flywheel = new Flywheel(hardware);
        standardMvmnt = new StandardMvmnt();
        intake = new Intake(hardware, limelight);
        mira = new Mira(hardware);
    }

    public void Update() {
        limelight.update();
        hardware.pinpoint.update();
        align.updatePose();
        logitech.update();
        mira.update();
    }

    public void Start(LimeLight.Alliance alliance) {
        limelight.start(alliance);
    }

    public void Stop() {
        limelight.stop();
        logitech.stop();
    }
}
