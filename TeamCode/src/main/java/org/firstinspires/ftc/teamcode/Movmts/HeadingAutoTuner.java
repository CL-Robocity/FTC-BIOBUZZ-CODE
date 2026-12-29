package org.firstinspires.ftc.teamcode.Movmts;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.RobotHardware.RobotHardware;

/** Auto-taratura della rotazione. Il robot gira sul posto: lascia spazio libero. B = stop. */
@TeleOp(name = "Auto Tuner Rotazione", group = "Tuning")
public class HeadingAutoTuner extends LinearOpMode {

    private static final double POTENZA_TEST = 0.35;

    private final RobotHardware robot = new RobotHardware();

    private static class Annullato extends RuntimeException {
        Annullato(String motivo) { super(motivo); }
    }

    @Override
    public void runOpMode() throws InterruptedException {
        robot.init(hardwareMap, telemetry);
        telemetry.addLine("Robot a terra, 1 m libero intorno. B = stop");
        telemetry.addLine("Y ora = cancella i valori salvati");
        telemetry.update();
        while (opModeInInit()) {
            if (gamepad1.y) HeadingPIDF.cancella();
        }
        if (isStopRequested()) return;

        String esito;
        try {
            esito = tara();
        } catch (Annullato e) {
            esito = "Annullato: " + e.getMessage();
        } finally {
            gira(0);
        }

        while (opModeIsActive()) {
            telemetry.addLine(esito);
            mostraValori();
            telemetry.update();
        }
    }

    private String tara() {
        HeadingPIDF pid = new HeadingPIDF();

        // 1) potenza minima per muoversi (kF), nelle due direzioni
        stato("Fase 1: attrito");
        double kF = (attrito(1) + attrito(-1)) / 2;

        // 2) velocità massima, tempo di risposta, scivolamento
        stato("Fase 2: risposta del robot");
        double[] a = risposta(1), b = risposta(-1);
        double vMax = (a[0] + b[0]) / 2;
        double tau  = (a[1] + b[1]) / 2;
        double tArr = (a[2] + b[2]) / 2;

        // 3) calcolo dei guadagni (risposta senza oscillazioni)
        double K  = vMax / Math.max(POTENZA_TEST - kF, 0.05);
        double wn = limita(1.2 / tau, 4, 9);
        HeadingPIDF.kF = limita(kF * 0.9, 0.02, 0.2);
        HeadingPIDF.kI = 0;
        HeadingPIDF.kP = wn * wn * tau / K;
        HeadingPIDF.kD = Math.max(0, (2 * wn * tau - 1) / K);
        HeadingPIDF.T_ARRESTO = limita(tArr, 0.02, 0.3);

        // 4) verifica con rotazioni di 90 gradi e ritocco
        double[] migliore = null;
        double punteggio = Double.MAX_VALUE;
        int buoni = 0;

        for (int i = 0; i < 12 && buoni < 3; i++) {
            stato("Fase 3: prova " + (i + 1) + "/12");
            double[] r = prova(pid, (i % 2 == 0) ? 90 : -90);
            double over = r[0], tempo = r[1], errore = r[2];
            boolean fermo = tempo >= 0;

            double p = over + (fermo ? tempo : 10);
            if (fermo && over <= 1.5 && p < punteggio) {
                punteggio = p;
                migliore = new double[]{HeadingPIDF.kP, HeadingPIDF.kD, HeadingPIDF.kF};
            }

            if (over > 1.5) {                       // va oltre
                HeadingPIDF.kD = HeadingPIDF.kD * 1.2 + 0.0001;
                HeadingPIDF.kP *= 0.9;
                buoni = 0;
            } else if (!fermo) {                    // non si assesta
                if (errore > HeadingPIDF.TOLLERANZA) HeadingPIDF.kF += 0.005;
                else HeadingPIDF.kD *= 1.1;
                buoni = 0;
            } else if (tempo > 1.3) {               // troppo lento
                HeadingPIDF.kP *= 1.15;
                buoni = 0;
            } else {
                buoni++;
            }
        }

        if (migliore == null) return "Nessuna prova valida: non ho salvato nulla.";
        HeadingPIDF.kP = migliore[0];
        HeadingPIDF.kD = migliore[1];
        HeadingPIDF.kF = migliore[2];
        HeadingPIDF.salva();
        return buoni >= 3 ? "FATTO: valori salvati."
                : "Salvati i migliori trovati, ma non stabili: rilancia il tuner.";
    }

    /** Aumenta la potenza finché il robot si muove. */
    private double attrito(int dir) {
        pausa(600);
        double inizio = heading();
        for (double u = 0.02; u <= 0.35; u += 0.005) {
            gira(dir * u);
            pausa(80);
            double delta = HeadingPIDF.wrap(heading() - inizio);
            if (Math.abs(delta) > 1.0) {
                gira(0);
                // potenza positiva = orario = heading che diminuisce
                if (delta * dir > 0) throw new Annullato("ruota al contrario, controlla i motori");
                return u;
            }
        }
        throw new Annullato("il robot non ruota");
    }

    /** Ritorna {velocità massima, tau, tempo di scivolamento}. */
    private double[] risposta(int dir) {
        pausa(800);
        double[] t = new double[300], v = new double[300];
        int n = 0;
        long t0 = System.nanoTime(), prima = t0;
        double hPrima = heading();
        gira(dir * POTENZA_TEST);

        while (n < 300 && secondi(t0) < 1.0) {
            pausa(20);
            double h = heading();
            long ora = System.nanoTime();
            v[n] = Math.abs(HeadingPIDF.wrap(h - hPrima)) / ((ora - prima) / 1e9);
            t[n] = (ora - t0) / 1e9;
            hPrima = h;
            prima = ora;
            n++;
        }

        double somma = 0;
        int quanti = 0;
        for (int i = 0; i < n; i++) {
            if (t[i] > 0.7) { somma += v[i]; quanti++; }
        }
        if (quanti == 0 || somma / quanti < 30) throw new Annullato("velocità troppo bassa");
        double vMax = somma / quanti;

        double tau = 0.5;
        for (int i = 0; i < n; i++) {
            if (v[i] >= 0.632 * vMax) { tau = t[i]; break; }
        }

        double hStop = heading();
        gira(0);
        pausa(800);
        double scivolo = Math.abs(HeadingPIDF.wrap(heading() - hStop)) / vMax;
        return new double[]{vMax, tau, scivolo};
    }

    /** Ritorna {overshoot, tempo per fermarsi (-1 se non ci riesce), errore finale}. */
    private double[] prova(HeadingPIDF pid, double angolo) {
        pausa(500);
        pid.reset();
        double h = heading();
        pid.update(h);
        pid.vaiA(h + angolo);

        double over = 0, tempo = -1;
        long t0 = System.nanoTime(), fermoDa = 0;

        while (secondi(t0) < 3.5) {
            pid.update(heading());
            gira(pid.correzione());
            over = Math.max(over, -pid.getErrore() * Math.signum(angolo));

            if (!pid.isFermo()) fermoDa = 0;
            else if (fermoDa == 0) fermoDa = System.nanoTime();
            else if (secondi(fermoDa) > 0.4) {
                tempo = (fermoDa - t0) / 1e9;
                break;
            }
            pausa(10);
        }
        gira(0);
        return new double[]{over, tempo, Math.abs(pid.getErrore())};
    }

    // ── utilità ──────────────────────────────────────────────────
    /** Potenza positiva = senso orario, come nelle classi di movimento. */
    private void gira(double u) {
        robot.lfD.setPower(u);
        robot.lbD.setPower(u);
        robot.rfD.setPower(-u);
        robot.rbD.setPower(-u);
    }

    private double heading() {
        controlla();
        robot.pinpoint.update();
        if (robot.pinpoint.getDeviceStatus() != GoBildaPinpointDriver.DeviceStatus.READY)
            throw new Annullato("Pinpoint non pronto");
        return robot.pinpoint.getPosition().getHeading(AngleUnit.DEGREES);
    }

    private void controlla() {
        if (!opModeIsActive() || gamepad1.b) throw new Annullato("fermato dal driver");
    }

    private void pausa(long ms) {
        long t0 = System.nanoTime();
        do {
            controlla();
            sleep(5);
        } while (secondi(t0) < ms / 1000.0);
    }

    private void stato(String fase) {
        telemetry.addLine(fase);
        mostraValori();
        telemetry.update();
    }

    private void mostraValori() {
        telemetry.addData("kP", "%.5f", HeadingPIDF.kP);
        telemetry.addData("kD", "%.5f", HeadingPIDF.kD);
        telemetry.addData("kF", "%.3f", HeadingPIDF.kF);
        telemetry.addData("T_ARRESTO", "%.3f", HeadingPIDF.T_ARRESTO);
    }

    private static double secondi(long da) { return (System.nanoTime() - da) / 1e9; }

    private static double limita(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
