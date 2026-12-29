package org.firstinspires.ftc.teamcode.Movmts;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.RobotHardware.RobotHardware;

public class StandardMvmnt {
    private final RobotHardware Robot;
    private final Gamepad gamepad;
    private final PositionHold hold;
    private final HeadingPIDF headingPID = new HeadingPIDF();

    double SPEED = 0.5;
    double speed = SPEED;

    private static final double DEADBAND_LEFT  = 0.4;
    private static final double DEADBAND_RIGHT = 0.2;
    private static final double RIPRENDI_GRADI = 4.0;

    private double offsetCampo = 0;
    private double heading = 0;
    private boolean ruotava = false;
    private boolean agganciato = false;
    private boolean holdAbilitato = true;

    public StandardMvmnt(RobotHardware robot, Gamepad GamePad) {
        this.Robot   = robot;
        this.gamepad = GamePad;
        this.hold    = new PositionHold(robot);
    }

    public void move() {
        Robot.pinpoint.update();
        boolean odoOk = Robot.pinpoint.getDeviceStatus()
                == GoBildaPinpointDriver.DeviceStatus.READY;

        if (odoOk) {
            heading = HeadingPIDF.wrap(rawHeading() + offsetCampo);
            headingPID.update(heading);
        } else {
            headingPID.reset();
        }

        speedControl(gamepad.left_bumper, gamepad.left_trigger);

        double lX = deadband(gamepad.left_stick_x,  DEADBAND_LEFT);
        double lY = deadband(gamepad.left_stick_y,  DEADBAND_LEFT);
        double rX = deadband(gamepad.right_stick_x, DEADBAND_RIGHT);

        // ── rotazione ────────────────────────────────────────────
        double correzione = 0;
        if (rX != 0) {
            ruotava = true;
            agganciato = false;
        } else if (odoOk) {
            if (ruotava) { headingPID.blocca(); ruotava = false; }
            correzione = headingPID.correzione();
        }

        // ── stick fermi ──────────────────────────────────────────
        if (!isMoving()) {
            if (Math.abs(headingPID.getErrore()) > RIPRENDI_GRADI) agganciato = false;
            else if (!odoOk || headingPID.isFermo()) agganciato = true;

            // prima si sistema l'angolo, poi PositionHold tiene la posizione
            if (agganciato && holdAbilitato) {
                hold.updateIdle();
            } else {
                hold.onDriverControl();
                setMotori(0, 0, 0, correzione);
            }
            return;
        }

        agganciato = false;
        hold.onDriverControl();
        setMotori(lX, -lY, rX, correzione);
    }

    //--------------------------------------------
    //       CONTROLLO MOTORI MOVIMENTO
    //--------------------------------------------
    /** La velocità scala solo i comandi del driver, non la correzione dell'angolo. */
    private void setMotori(double x, double y, double rot, double correzione) {
        double[] p = {y + x + rot, y - x + rot, y - x - rot, y + x - rot}; // lf, lb, rf, rb
        normalizza(p);

        double[] c = {correzione, correzione, -correzione, -correzione};
        for (int i = 0; i < 4; i++) p[i] = p[i] * speed + c[i];
        normalizza(p);

        Robot.lfD.setPower(p[0]);
        Robot.lbD.setPower(p[1]);
        Robot.rfD.setPower(p[2]);
        Robot.rbD.setPower(p[3]);
    }

    private static void normalizza(double[] p) {
        double max = 1;
        for (double v : p) max = Math.max(max, Math.abs(v));
        for (int i = 0; i < p.length; i++) p[i] /= max;
    }

    /** true se almeno uno stick supera la sua deadband. */
    public boolean isMoving() {
        return deadband(gamepad.left_stick_x,  DEADBAND_LEFT)  != 0
                || deadband(gamepad.left_stick_y,  DEADBAND_LEFT)  != 0
                || deadband(gamepad.right_stick_x, DEADBAND_RIGHT) != 0;
    }

    private static double deadband(double v, double threshold) {
        return Math.abs(v) < threshold ? 0 : v;
    }

    /** Stesso uso che in FieldCentricMvmnt: orientamento del robot sul campo. */
    public void setHeadingCampo(double gradi) {
        Robot.pinpoint.update();
        offsetCampo = gradi - rawHeading();
        heading = HeadingPIDF.wrap(gradi);
        headingPID.reset();
    }

    private double rawHeading() {
        return Robot.pinpoint.getPosition().getHeading(AngleUnit.DEGREES);
    }

    // ── telemetria / toggle ──────────────────────────────────────
    public void    setHoldEnabled(boolean enabled) { holdAbilitato = enabled; hold.setEnabled(enabled); }
    public boolean isHolding()       { return hold.isHolding(); }
    public String  getHoldState()    { return hold.getState(); }
    public double  getHoldErrorCm()  { return hold.getErrorCm(); }
    public double  getHeading()       { return heading; }
    public double  getHeadingTarget() { return headingPID.getTarget(); }
    public double  getHeadingErrore() { return headingPID.getErrore(); }

    //--------------------------------------------
    //       CONTROLLO VELOCITA DI MOVIMENTO
    //--------------------------------------------
    private void speedControl(boolean left_bumper, double left_trigger) {
        if (left_bumper) {
            speed = 1; // l1  --> velocità massima
        } else if (left_trigger >= 0.1) {
            speed = (SPEED - 0.1) * (1 - left_trigger) + 0.1; // l2 --> frenata
        } else {
            speed = SPEED;
        }
    }
}
