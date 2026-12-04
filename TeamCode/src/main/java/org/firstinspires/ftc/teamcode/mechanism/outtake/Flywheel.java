package org.firstinspires.ftc.teamcode.mechanism.outtake;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.robot_hardware.Hardware;

public class Flywheel {
    Hardware hardware;
    private static final double kp = 0;
    private static final double kd = 0;
    private static final double ki = 0;
    private static final double kf = 13.5;
    private  static final double FlywheelVelocity = 200000000;


    public Flywheel(HardwareMap hw, Telemetry telemetry){
        final Hardware hardware = new Hardware();
        hardware.rfm.setVelocityPIDFCoefficients(kp, kd, ki, kf);
        hardware.lfm.setVelocityPIDFCoefficients(kp, kd, ki, kf);
    }



    public void FlyControl(int FlyState) {
        switch(FlyState){
            case 1:
                hardware.rfm.setVelocity(FlywheelVelocity);
                hardware.lfm.setVelocity(FlywheelVelocity);
                break;

            case 0:
                hardware.rfm.setVelocity(0);
                hardware.lfm.setVelocity(0);
                break;

            default:
                hardware.rfm.setVelocity(0);
                hardware.lfm.setVelocity(0);
                break;
        }

    }
}
