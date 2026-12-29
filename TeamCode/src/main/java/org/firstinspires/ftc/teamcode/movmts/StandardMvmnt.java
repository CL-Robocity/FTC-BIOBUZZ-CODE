package org.firstinspires.ftc.teamcode.movmts;


import org.firstinspires.ftc.teamcode.general.Controller;
import org.firstinspires.ftc.teamcode.robot_hardware.Hardware;

/**
 * Guida mecanum: combina i comandi del Controller nelle potenze dei quattro
 * motori e gestisce la velocità (normale 0.7, turbo 1, freno fino a 0.1).
 * <p>
 * Utilizzo:
 * Chiamare move(ctrl, robot.hardware) a ogni ciclo, dopo ctrl.update().
 */

public class StandardMvmnt {
    double SPEED = 0.7;
    double speed = SPEED;

    public void move(Controller ctrl, Hardware robot) {
        double lX = ctrl.strafe();
        double lY = -ctrl.forward();   // l'inversione resta qui, come nel tuo codice originale
        double rX = ctrl.turn();

        // gestione velocità movimento
        speedControl(ctrl.accel(), ctrl.breek());

        // la deadzone è già applicata da controller.shape()

        // definizione array motori e output movimento motori
        double[] MotArr = MotorOut(lX, lY, rX);
        robot.lfD.setPower(MotArr[0] * speed);
        robot.lbD.setPower(MotArr[1] * speed);
        robot.rfD.setPower(MotArr[2] * speed);
        robot.rbD.setPower(MotArr[3] * speed);
    }

    //--------------------------------------------
    //       CONTROLLO VELOCITA DI MOVIMENTO
    //--------------------------------------------
    private void speedControl(boolean accel, double brake) {
        if (accel) {
            speed = 1; // l1  --> velocità massima --> potenza 1
        } else if (brake >= 0.1) {
            speed = (SPEED - 0.1) * (1 - brake) + 0.1; // l2 --> frenata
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
