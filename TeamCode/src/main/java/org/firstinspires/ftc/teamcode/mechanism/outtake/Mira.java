package org.firstinspires.ftc.teamcode.mechanism.outtake;

import com.acmerobotics.dashboard.config.Config;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.robot_hardware.Hardware;

@Config
public class Mira {
    // DA MISURARE: posa di partenza rispetto al centro del campo (metri, gradi)
    public static double START_X = 0, START_Y = 0, START_H = 0;

    // DA VERIFICARE: punto in cui il polinomio ha il suo picco
    public static double BERSAGLIO_X = 0.35, BERSAGLIO_Y = -0.35;

    private final Hardware hardware;
    public double x, y, angolo, distanza, direzione;

    public Mira(Hardware hardware) {
        this.hardware = hardware;
        hardware.pinpoint.setPosition(new Pose2D(DistanceUnit.METER, START_X, START_Y,
                AngleUnit.DEGREES, START_H));
    }

    public void update() {
        Pose2D p = hardware.pinpoint.getPosition();
        x = p.getX(DistanceUnit.METER);
        y = p.getY(DistanceUnit.METER);
        angolo = BalisticaPolinomio.eval(x, y); // NaN fuori da +-1,8 m
        distanza = Math.hypot(BERSAGLIO_X - x, BERSAGLIO_Y - y);
        double versoBersaglio = Math.toDegrees(Math.atan2(BERSAGLIO_Y - y, BERSAGLIO_X - x));
        direzione = AngleUnit.normalizeDegrees(versoBersaglio - p.getHeading(AngleUnit.DEGREES));
    }
}
