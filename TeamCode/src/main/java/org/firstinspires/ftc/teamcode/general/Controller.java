package org.firstinspires.ftc.teamcode.general;

import com.qualcomm.robotcore.hardware.Gamepad;

/**
 * Traduce il gamepad in comandi di guida, con deadzone e curva di risposta sugli stick.
 *
 * Utilizzo:
 * new Controller(gamepad1, gamepad2), poi setMapping(...). A ogni ciclo chiamare
 * update() e leggere strafe(), forward(), turn(), breek() e accel().
 */
public class Controller {

    // Elenco delle mappature disponibili
    public enum Mapping {
        SINGLEDRIVER,    // la vostra mappatura attuale
        STANDARD,   // movimento a sinistra, rotazione a destra
        DEFAULT //mappatura con solo movimento, niente meccanismi
    }

    private static final double DEADZONE = 0.05;      // per lo stick drift
    private static final double PRECISION_FACTOR = 1.5; // esponente della curva di risposta, può essere pari perche poi ce'è il mantenimento di segno

    private final Gamepad driver, operator;
    private Mapping mapping = Mapping.DEFAULT; //setta la mappatura default nel caso non venga chiamata alcuna mappa nella teleop

    // Valori letti all'ultimo update(), vanno dichiarati tutti i valori che vogliono utilizzare
    private double strafe, forward, turn, brake;
    private boolean accel;

    public Controller(Gamepad driver, Gamepad operator) {
        this.driver = driver;
        this.operator = operator;
    }

    public void setMapping(Mapping mapping) {
        this.mapping = mapping;
    }

    public Mapping getMapping() {
        return mapping;
    }

    // Da chiamare una volta a ogni ciclo, prima di leggere i comandi
    //assegnare tutte le variabili, anche se non si usano perchè altrimenti potrebbero rimanere i valori di prima, anche se, se non si cambia mappa durante l'esecuzione del codice in realtà non da problemi
    public void update() {
        switch (mapping) {
            case STANDARD:
                strafe = shape(driver.left_stick_x);
                forward = shape(driver.left_stick_y);
                turn = shape(driver.right_stick_x);
                brake = driver.left_trigger;
                accel = driver.left_bumper;
                break;

            case SINGLEDRIVER:
                strafe = shape(driver.left_stick_x);
                forward = shape(driver.left_stick_y);
                turn = shape(driver.right_stick_x);
                brake = driver.left_trigger;
                accel = driver.left_bumper;
                break;

            case DEFAULT:
            default:
                strafe = shape(driver.left_stick_x);
                forward = shape(driver.left_stick_y);
                turn = shape(driver.right_stick_x);
                brake = 0;
                accel = false;
                break;
        }
    }

    //anche qui bisogna returnare tutte le cose dichiarate prima
    public double strafe() {
        return strafe;
    }

    public double forward() {
        return forward;
    }

    public double turn() {
        return turn;
    }

    public double breek() {
        return brake;
    }

    public boolean accel() {
        return accel;
    }

    // Elimina lo stick drift e applica la curva mantenendo il segno
    //tipo a 0.5 del controller si muove di 0.25, però a 1 si muove di 1^2 quindi cmq 1
    //da provare diversi valori tra 1 e 2, se va bene 1 allora togliamo shape, sono conti in meno da fare
    private double shape(double v) {
        if (Math.abs(v) < DEADZONE) return 0.0;
        return Math.copySign(Math.pow(Math.abs(v), PRECISION_FACTOR), v);
    }


}
