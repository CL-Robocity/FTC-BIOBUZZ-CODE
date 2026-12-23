package org.firstinspires.ftc.teamcode.general;

import com.qualcomm.robotcore.hardware.Gamepad;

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
    private boolean accel,intakeOn, intakeReverse,intakeAutoStop = true,lastAutoStopBtn,lastIntakeBtn;
    private boolean flyOn;          // stato del toggle
    private boolean lastFlyBtn;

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
        boolean intakeBtn = false, autoStopBtn = false, flyBtn = false;


        switch (mapping) {
            case STANDARD:
                strafe  = shape(driver.left_stick_x);
                forward = shape(driver.left_stick_y);
                turn    = shape(driver.right_stick_x);
                brake   = driver.left_trigger;
                accel   = driver.left_bumper;


                intakeBtn     = operator.right_trigger > 0.1;
                intakeReverse = operator.right_bumper;
                autoStopBtn   = operator.a;

                flyBtn = operator.b;
                break;

            case SINGLEDRIVER:
                strafe  = shape(driver.left_stick_x);
                forward = shape(driver.left_stick_y);
                turn    = shape(driver.right_stick_x);
                brake   = driver.left_trigger;
                accel   = driver.left_bumper;

                intakeBtn     = driver.right_trigger > 0.1;
                intakeReverse = driver.right_bumper;
                autoStopBtn   = driver.a;

                flyBtn = driver.b;
                break;

            case DEFAULT:
            default:
                strafe  = shape(driver.left_stick_x);
                forward = shape(driver.left_stick_y);
                turn    = shape(driver.right_stick_x);
                brake   = 0;
                accel   = false;

                intakeBtn     = false;
                intakeReverse = false;

                flyOn = false;   // niente meccanismi
                break;
        }

        if (flyBtn && !lastFlyBtn) flyOn = !flyOn;
        lastFlyBtn = flyBtn;
        if (intakeReverse) intakeOn = false;
        // toggle: cambia solo nel momento in cui il tasto viene premuto
        if (autoStopBtn && !lastAutoStopBtn) intakeAutoStop = !intakeAutoStop;
        lastAutoStopBtn = autoStopBtn;

        if (intakeBtn && !lastIntakeBtn)       intakeOn = !intakeOn;
    }
//anche qui bisogna returnare tutte le cose dichiarate prima
    public double strafe()  { return strafe; }
    public double forward() { return forward; }
    public double turn()    { return turn; }
    public double brake()   { return brake; }
    public boolean accel()  { return accel; }
    public boolean intakeRun()      { return intakeOn; }
    public boolean intakeReverse()  { return intakeReverse; }
    public boolean intakeAutoStop() { return intakeAutoStop; }
    public boolean flyRun() { return flyOn; }
    // Elimina lo stick drift e applica la curva mantenendo il segno
    //tipo a 0.5 del controller si muove di 0.25, però a 1 si muove di 1^2 quindi cmq 1
    //da provare diversi valori tra 1 e 2, se va bene 1 allora togliamo shape, sono conti in meno da fare
    private double shape(double v) {
        if (Math.abs(v) < DEADZONE) return 0.0;
        return Math.copySign(Math.pow(Math.abs(v), PRECISION_FACTOR), v);
    }
}