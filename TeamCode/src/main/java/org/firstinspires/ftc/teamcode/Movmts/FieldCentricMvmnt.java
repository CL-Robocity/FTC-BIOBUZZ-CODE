package org.firstinspires.ftc.teamcode.Movmts;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.RobotHardware.RobotHardware;

public class FieldCentricMvmnt {

    public enum Riferimento {
        DRIVER, // stick avanti = avanti del driver (impostato con START)
        CAMPO   // stick avanti = asse X (0 gradi) delle odometrie
    }

    private final RobotHardware Robot;
    private final Gamepad gamepad;
    private final PositionHold hold;
    private final HeadingPIDF headingPID = new HeadingPIDF();

    double SPEED = 0.5;
    double speed = SPEED;

    private static final double DEADBAND_LEFT  = 0.4;
    private static final double DEADBAND_RIGHT = 0.2;
    private static final double RIPRENDI_GRADI = 4.0; // se ruotato oltre, riprende il controllo

    private Riferimento riferimento = Riferimento.DRIVER;
    private double offsetCampo = 0;  // correzione dell'heading del Pinpoint
    private double avantiDriver = 0; // direzione del driver nel campo (gradi)
    private double heading = 0;

    private boolean ruotava = false;
    private boolean agganciato = false;
    private boolean holdAbilitato = true;
    private boolean lastStart = false, lastBack = false;

    public FieldCentricMvmnt(RobotHardware robot, Gamepad GamePad) {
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
            headingPID.reset(); // niente correzioni con dati non validi
        }

        gestisciPulsanti();
        speedControl(gamepad.left_bumper, gamepad.left_trigger);

        // deadband radiale: non "aggancia" lo stick a 8 direzioni
        double lX = gamepad.left_stick_x;
        double lY = gamepad.left_stick_y;
        if (Math.hypot(lX, lY) < DEADBAND_LEFT) { lX = 0; lY = 0; }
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
        if (lX == 0 && lY == 0 && rX == 0) {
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

        // ── field centric ────────────────────────────────────────
        double avanti = -lY, destra = lX;
        double base = (riferimento == Riferimento.DRIVER) ? avantiDriver : 0;
        double a = odoOk ? Math.toRadians(heading - base) : 0; // senza odo: robot centric

        double y = avanti * Math.cos(a) - destra * Math.sin(a);
        double x = avanti * Math.sin(a) + destra * Math.cos(a);

        setMotori(x, y, rX, correzione);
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

    //--------------------------------------------
    //       RIFERIMENTO AVANTI
    //--------------------------------------------
    private void gestisciPulsanti() {
        // START: la direzione in cui guarda ora il robot diventa "avanti del driver"
        if (gamepad.start && !lastStart) avantiDriver = heading;
        // BACK: alterna tra DRIVER e CAMPO
        if (gamepad.back && !lastBack) {
            riferimento = (riferimento == Riferimento.DRIVER)
                    ? Riferimento.CAMPO : Riferimento.DRIVER;
        }
        lastStart = gamepad.start;
        lastBack  = gamepad.back;
    }

    public void setRiferimento(Riferimento r) { riferimento = r; }

    /** Angolo del driver nel campo, es. 90 o -90 in base all'alleanza. */
    public void setAvantiDriver(double gradi)  { avantiDriver = gradi; }

    /** Da chiamare allo start: dice al codice come è orientato il robot sul campo. */
    public void setHeadingCampo(double gradi) {
        Robot.pinpoint.update();
        offsetCampo = gradi - rawHeading();
        heading = HeadingPIDF.wrap(gradi);
        headingPID.reset();
    }

    private double rawHeading() {
        return Robot.pinpoint.getPosition().getHeading(AngleUnit.DEGREES);
    }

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

    public boolean isMoving() {
        return Math.hypot(gamepad.left_stick_x, gamepad.left_stick_y) >= DEADBAND_LEFT
                || deadband(gamepad.right_stick_x, DEADBAND_RIGHT) != 0;
    }

    private static double deadband(double v, double threshold) {
        return Math.abs(v) < threshold ? 0 : v;
    }

    // ── telemetria / toggle ──────────────────────────────────────
    public void    setHoldEnabled(boolean enabled) { holdAbilitato = enabled; hold.setEnabled(enabled); }
    public boolean isHolding()       { return hold.isHolding(); }
    public String  getHoldState()    { return hold.getState(); }
    public double  getHoldErrorCm()  { return hold.getErrorCm(); }
    public Riferimento getRiferimento() { return riferimento; }
    public double  getHeading()         { return heading; }
    public double  getHeadingTarget()   { return headingPID.getTarget(); }
    public double  getHeadingErrore()   { return headingPID.getErrore(); }
}
