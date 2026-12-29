package org.firstinspires.ftc.teamcode.mechanism.outtake;

import com.acmerobotics.dashboard.config.Config;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.robot_hardware.Hardware;

/**
 * Muove il servo della torretta per compensare la rotazione del robot, usando
 * l'heading del Pinpoint: la torretta mantiene la direzione che aveva all'avvio.
 * currentangle() è ancora da implementare.
 * <p>
 * Utilizzo:
 * All'avvio mettere la torretta dritta (SERVO_CENTER), poi chiamare
 * turnservo(telemetry) a ogni ciclo. SERVO_RANGE_DEG, SERVO_CENTER e GEAR_RATIO
 * si regolano da FTC Dashboard.
 */

@Config
public class Allignshoot {
    private final Hardware hardware;

    // dimensioni campo in mm (366 cm x 366 cm)
    public static final double FIELD_DIMENSION_X = 3660;
    public static final double FIELD_DIMENSION_Y = 3660;
    public static double SERVO_RANGE_DEG = 300;   // adatta al tuo servo
    public static double SERVO_CENTER = 0.5;      // posizione con torretta dritta
    public static double GEAR_RATIO = 0.625; // test, da aggiustare con i cosi rev da provare a montare venerdì in quesot caso 1:2
    private double x, y, h;// per immagazzinare i dati da pose 2d updatepose
    private static final double TURRET_LIMIT_DEG = 230;
    private double turretAngle = 0;


    public void updatePose() {
        Pose2D p = hardware.pinpoint.getPosition();
        x = p.getX(DistanceUnit.MM);
        y = p.getY(DistanceUnit.MM);
        h = p.getHeading(AngleUnit.DEGREES);
    }

    public Allignshoot(Hardware hardware) {
        this.hardware = hardware;
    }

    public double currentangle(double servoactualposition) {
        double currentturretangle = 0.5;//????
        return currentturretangle;
    }

    public double closestEquivalent(double target, double current) {


        while (target - current > 180) target = target - 360;
        while (target - current < -180) target = target + 360;


        //if perche un controllo è sufficente a riportarlo a valori validi
        if (target > TURRET_LIMIT_DEG) target = target - 360;
        if (target < -TURRET_LIMIT_DEG) target = target + 360;

        return target;
    }

    // Punta la torretta a un angolo rispetto al fronte del robot (gradi, antiorario positivo)
    public void punta(double gradi) {
        turretAngle = closestEquivalent(gradi, turretAngle);
        double pos = SERVO_CENTER + turretAngle * GEAR_RATIO / SERVO_RANGE_DEG;
        hardware.turretservo.setPosition(Math.max(0, Math.min(1, pos)));
    }

    public void turnservo(Telemetry telemetry) {
        updatePose();
        double target = -h; //-h per compensare la rotazione del tobot
        turretAngle = closestEquivalent(target, turretAngle);

        double angoloServo = turretAngle * GEAR_RATIO; // rapporto gear ratio
        double pos = SERVO_CENTER + angoloServo / SERVO_RANGE_DEG;
        pos = Math.max(0, Math.min(1, pos));
        //gear ratio
        hardware.turretservo.setPosition(pos);

        telemetry.addData("posizione X", x);
        telemetry.addData("posizione Y", y);
        telemetry.addData("angolo robot", h);
        telemetry.addData("servo", pos);
        telemetry.addData("turretAngle", turretAngle);
    }
    //pse2d eperche da valori gia normalizzati

    /*Cosa controllare venerdì al banco

Con la torretta fisicamente dritta all'avvio e robot fermo, turretAngle deve restare a 0 e pos a 0.5.
*/


}