package org.firstinspires.ftc.teamcode.movmts;


import org.firstinspires.ftc.teamcode.robot_hardware.Hardware;

public class StandardMvmnt {


    Hardware hardware;
    double SPEED = 0.67;
    double speed = SPEED;

    public StandardMvmnt(Hardware hardware) {
        this.hardware = hardware;
    }

    public void move(double sinistro_y, double sinistro_x, double destro_x, double freno_btn, boolean acc_btn) {
        double lX = sinistro_x;
        double lY = -sinistro_y;
        double rX = destro_x;

        //gestione velocità movimento
        speedControl(acc_btn, freno_btn);

        // set joystick sinistro
        lX = Math.abs(lX) < .05 ? 0 : lX;
        lY = Math.abs(lY) < .05 ? 0 : lY;

        // set joystick destro
        rX = Math.abs(rX) < .05 ? 0 : rX;


        //definizione array motori e output movimento motori
        double[] MotArr = MotorOut(lX, lY, rX);
        hardware.lfD.setPower(MotArr[0] * speed);
        hardware.lbD.setPower(MotArr[1] * speed);
        hardware.rfD.setPower(MotArr[2] * speed);
        hardware.rbD.setPower(MotArr[3] * speed);
    }

    //--------------------------------------------
    //       CONTROLLO VELOCITA DI MOVIMENTO
    //--------------------------------------------
    private void speedControl(boolean left_bumper, double left_trigger) {
        if (left_bumper) {
            speed = 1; // l1  --> velocità massima --> potenza 1
        } else if (left_trigger >= 0.1) {
            speed = (SPEED - 0.1) * (1 - left_trigger) + 0.1; // l2 --> frenata
        } else {
            speed = SPEED; // velocità standard di sistema
        }
    }


    //--------------------------------------------
    //       CONTROLLO MOTORI MOVIMENTO
    //--------------------------------------------
    private double[] MotorOut(double lX, double lY, double rX) {
        double rot = rX;
        double y = lY, x = lX;

        double lf = y + x + rot;
        double lb = y - x + rot;
        double rf = y - x - rot;
        double rb = y + x - rot;
        double max = Math.max(1, Math.max(Math.abs(lf), Math.max(Math.abs(lb), Math.max(Math.abs(rf), Math.abs(rb)))));
        return new double[]{lf / max, lb / max, rf / max, rb / max};
    }


}
