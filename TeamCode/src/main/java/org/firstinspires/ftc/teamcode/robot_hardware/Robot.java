package org.firstinspires.ftc.teamcode.robot_hardware;

import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.robot_hardware.vision.LimeLight;

public class Robot{

    public Hardware hardware;
    public LimeLight vision;

    public void init(HardwareMap hw, Telemetry telemetry) throws InterruptedException{
        hardware.init(hw, telemetry);
        vision = new LimeLight(hw);
    }

    public void Update(){
        vision.update();
    }

    public void Start(){
        vision.start();
    }

    public void Stop(){
        vision.stop();
    }
}
