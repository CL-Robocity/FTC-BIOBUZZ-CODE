package org.firstinspires.ftc.teamcode.general;

import android.annotation.SuppressLint;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.movmts.StandardMvmnt;
import org.firstinspires.ftc.teamcode.robot_hardware.Hardware;
import org.firstinspires.ftc.teamcode.robot_hardware.Vision;
import org.firstinspires.ftc.teamcode.shoot.Allignshoot;

public class Robot {

    public Hardware hardware;
    public Vision vision;
    public Allignshoot align;
    public StandardMvmnt standardMvmnt = new StandardMvmnt();

    @SuppressLint("NotConstructor")

    public Robot(HardwareMap hw, Telemetry telemetry) throws InterruptedException {
        hardware = new Hardware(hw, telemetry);
        vision = new Vision(hw);
        align = new Allignshoot(hardware);
    }

    public void Update() {
        vision.update();
        align.updatePose();
        hardware.pinpoint.update();
    }

    public void Start() {
        vision.start();
    }

    public void Stop() {
        vision.stop();
    }
}
