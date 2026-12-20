package org.firstinspires.ftc.teamcode.general;

import com.qualcomm.robotcore.hardware.Gamepad;

public class Controller {

    private final Gamepad driver, operator;

    public Controller(Gamepad driver, Gamepad operator) { // da i parametri del gamepad1 e gamepad2 alla classe Controls tramite Gamepad
        this.driver = driver; // verrà poi inizializzato gamepad1, normalmente
        this.operator = operator; // verrà poi inizializzato gamepad2, normalmente
    }


    public double strafe() {
        return shape(driver.right_stick_x);
    }

    public double forward() {
        return shape(driver.right_stick_y);
    }

    public double turn() {
        return shape(driver.left_stick_x);
    }

    public double breek() {
        return driver.left_trigger;
    }

    public boolean accel() {
        return driver.left_bumper;
    }

    // da fare mappatura per controlli intake


    private static final double DEADZONE = 0.05; // per lo stick drift

    private static final double PRECISION_FACTOR = 3; // fattore di precisione della velocità perché la elevo al PRECISION_FACTOR


    private double shape(double v) { // annulla lo stick drift e eleva al cubo la velocità per maggiore precisione alle basse velocità
        if (Math.abs(v) < DEADZONE) return 0.0;
        return Math.pow(v, PRECISION_FACTOR);

    }


}
