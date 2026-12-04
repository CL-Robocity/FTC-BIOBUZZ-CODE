package org.firstinspires.ftc.teamcode.general;

import android.annotation.SuppressLint;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.movmts.StandardMvmnt;
import org.firstinspires.ftc.teamcode.robot_hardware.Hardware;
import org.firstinspires.ftc.teamcode.robot_hardware.vision.LimeLight;
import org.firstinspires.ftc.teamcode.robot_hardware.vision.Logitech;
import org.firstinspires.ftc.teamcode.shoot.Allignshoot;

public class Robot {

    public Hardware hardware;
    public LimeLight limeLight;
    public Allignshoot align;
    public StandardMvmnt standardMvmnt = new StandardMvmnt();
    public Logitech logitech;

    @SuppressLint("NotConstructor")

    public Robot(HardwareMap hw, Telemetry telemetry) throws InterruptedException {
        hardware = new Hardware(hw, telemetry);
        limeLight = new LimeLight(hw);
        align = new Allignshoot(hardware);
        logitech = new Logitech(hw, telemetry);
    }

    public void Update() {
        limeLight.update();
        align.updatePose();
        hardware.pinpoint.update();
        logitech.update();
    }

    public void Start() {
        limeLight.start();
    }

    public void Stop() {
        limeLight.stop();
        logitech.stop();
    }
}
