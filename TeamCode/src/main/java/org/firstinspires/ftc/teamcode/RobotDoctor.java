package org.firstinspires.ftc.teamcode;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.ReadWriteFile;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.internal.system.AppUtil;
import org.firstinspires.ftc.teamcode.Movmts.FieldCentricMvmnt;
import org.firstinspires.ftc.teamcode.Movmts.HeadingPIDF;
import org.firstinspires.ftc.teamcode.Movmts.StandardMvmnt;
import org.firstinspires.ftc.teamcode.Odometry.ActionHandler;
import org.firstinspires.ftc.teamcode.Odometry.AutonomaConfig;
import org.firstinspires.ftc.teamcode.Odometry.Constants;
import org.firstinspires.ftc.teamcode.Odometry.JsonLoader;
import org.firstinspires.ftc.teamcode.Odometry.motion.MotionUtils;
import org.firstinspires.ftc.teamcode.RobotHardware.RobotHardware;

/**
 * Diagnostica: il robot SI MUOVE. B = stop.
 * BASE (default): serve circa 1,5 x 1,5 m libero.
 * PERCORSO (premi Y in init): esegue test.json, robot nella posa di partenza, sul campo.
 */
@Autonomous(name = "Robot Doctor", group = "Test")
public class RobotDoctor extends LinearOpMode {

    private final RobotHardware robot = new RobotHardware();
    private final StringBuilder referto = new StringBuilder();
    private int errori = 0;
    private boolean percorso = false;
    private AutonomaConfig config;
    private Follower follower;

    @Override
    public void runOpMode() throws InterruptedException {
        // 1) dispositivi presenti in configurazione
        for (String nome : new String[]{"lf", "lb", "rf", "rb"})
            esito("Config " + nome, hardwareMap.tryGet(DcMotor.class, nome) != null, "");
        esito("Config pinpoint",
                hardwareMap.tryGet(GoBildaPinpointDriver.class, "pinpoint") != null, "");

        if (errori == 0) robot.init(hardwareMap, telemetry);
        controllaJson();
        esito("Pedro foresightConfig", Constants.foresightConfig != null,
                Constants.foresightConfig == null ? "manca: esegui il Foresight Tuner" : "");

        while (opModeInInit()) {
            if (gamepad1.y) percorso = true;
            if (gamepad1.a) percorso = false;
            // come in Autonoma: Pedro si crea in init, non dopo lo START
            if (percorso && errori == 0 && follower == null) {
                follower = Constants.createFollower(hardwareMap);
                follower.setPose(new Pose(config.start.x, config.start.y,
                        Math.toRadians(config.start.heading)));
            }
            if (percorso) telemetry.addData("PERCORSO test.json", errori == 0
                    ? "PRONTO" : "NON PARTE: correggi gli ERRORI");
            telemetry.addData("MODALITA", percorso
                    ? "PERCORSO (A per BASE)" : "BASE (Y per PERCORSO)");
            telemetry.addLine(referto.toString());
            telemetry.update();
        }

        // in PERCORSO servono anche JSON e Pedro a posto; in BASE bastano i dispositivi
        boolean avvia = robot.lfD != null && (!percorso || (errori == 0 && follower != null));
        if (avvia && opModeIsActive()) {
            try {
                if (percorso) provaPercorso();
                else eseguiTest();
            } catch (RuntimeException e) {
                esito("Test interrotto", false, e.getMessage());
            } finally {
                potenze(0, 0, 0, 0);
            }
        }

        referto.append("\nERRORI: ").append(errori);
        ReadWriteFile.writeFile(
                AppUtil.getInstance().getSettingsFile("doctor.txt"), referto.toString());

        while (opModeIsActive()) {
            telemetry.addLine(referto.toString());
            telemetry.update();
        }
    }

    private void eseguiTest() {
        // 2) batteria
        double volt = hardwareMap.voltageSensor.iterator().next().getVoltage();
        esito("Batteria", volt >= 12.5, String.format("%.1f V", volt));

        // 3) Pinpoint da fermo
        pausa(500);
        double[] a = posa();
        pausa(4000);
        double[] b = posa();
        double deriva = Math.abs(HeadingPIDF.wrap(b[2] - a[2]));
        esito("Deriva heading da fermo (4 s)", deriva < 0.2, String.format("%.2f gradi", deriva));
        double sposta = Math.hypot(b[0] - a[0], b[1] - a[1]);
        esito("Odometrie ferme", sposta < 1, String.format("%.1f cm", sposta));

        // 4) una ruota alla volta: {lf, lb, rf, rb}
        DcMotor[] motori = {robot.lfD, robot.lbD, robot.rfD, robot.rbD};
        String[] nomi = {"lf", "lb", "rf", "rb"};
        int[] versoAtteso = {-1, -1, 1, 1}; // segno della rotazione con potenza positiva
        for (int i = 0; i < 4; i++) {
            double[] p = new double[4];
            p[i] = 0.4;
            double[] avanti = muovi(p, 500, motori[i]);
            p[i] = -0.4;
            muovi(p, 500, motori[i]); // torna indietro

            esito("Corrente " + nomi[i], avanti[3] > 0.2, String.format("%.2f A", avanti[3]));
            esito("Verso " + nomi[i], avanti[2] * versoAtteso[i] > 1,
                    String.format("rotazione %.1f gradi", avanti[2]));
        }

        // 5) movimenti completi: controlla motori e direzione delle pod
        double[] r = muovi(new double[]{0.35, 0.35, 0.35, 0.35}, 600, null);
        esito("Avanti", r[0] > 5 && Math.abs(r[1]) < r[0] * 0.3, descrivi(r));
        r = muovi(new double[]{-0.35, -0.35, -0.35, -0.35}, 600, null);
        esito("Indietro", r[0] < -5 && Math.abs(r[1]) < -r[0] * 0.3, descrivi(r));
        r = muovi(new double[]{0.45, -0.45, -0.45, 0.45}, 600, null);
        esito("Strafe destra", r[1] < -5 && Math.abs(r[0]) < -r[1] * 0.3, descrivi(r));
        r = muovi(new double[]{-0.45, 0.45, 0.45, -0.45}, 600, null);
        esito("Strafe sinistra", r[1] > 5 && Math.abs(r[0]) < r[1] * 0.3, descrivi(r));

        // 6) le tue classi di guida, con un gamepad simulato
        provaGuida();

        // 7) rotazione PIDF di 90 gradi e ritorno
        provaPIDF(90);
        provaPIDF(-90);
    }

    // ── classi di guida ──────────────────────────────────────────
    private void provaGuida() {
        Gamepad finto = new Gamepad();
        StandardMvmnt std = new StandardMvmnt(robot, finto);
        double[] r = guida(finto, std::move, 0, -0.8, 0);
        esito("Standard: stick avanti", r[0] > 5 && Math.abs(r[1]) < r[0] * 0.35, descrivi(r));
        guida(finto, std::move, 0, 0.8, 0);
        r = guida(finto, std::move, 0.8, 0, 0);
        esito("Standard: stick destra", r[1] < -5 && Math.abs(r[0]) < -r[1] * 0.35, descrivi(r));
        guida(finto, std::move, -0.8, 0, 0);
        r = guida(finto, std::move, 0, 0, 0.6);
        esito("Standard: rotazione a destra", r[2] < -10,
                String.format("%.0f gradi", r[2]));
        guida(finto, std::move, 0, 0, -0.6);

        // si dice al codice che il robot guarda a sinistra (90), senza ruotarlo
        FieldCentricMvmnt fc = new FieldCentricMvmnt(robot, finto);
        fc.setHeadingCampo(90);
        r = guida(finto, fc::move, 0, -0.8, 0);
        esito("Field a 90: avanti = strafe destra",
                r[1] < -5 && Math.abs(r[0]) < -r[1] * 0.35, descrivi(r));
        guida(finto, fc::move, 0, 0.8, 0);
        r = guida(finto, fc::move, 0.8, 0, 0);
        esito("Field a 90: destra = indietro",
                r[0] < -5 && Math.abs(r[1]) < -r[0] * 0.35, descrivi(r));
        guida(finto, fc::move, -0.8, 0, 0);
    }

    private double[] guida(Gamepad finto, Runnable move, double x, double y, double rx) {
        double[] a = posa();
        finto.left_stick_x = (float) x;
        finto.left_stick_y = (float) y;
        finto.right_stick_x = (float) rx;
        long t0 = System.currentTimeMillis();
        while (System.currentTimeMillis() - t0 < 600) {
            controlla();
            move.run();
            sleep(10);
        }
        potenze(0, 0, 0, 0); // niente move() a stick fermi: PositionHold non interviene
        pausa(500);
        return differenza(a, posa());
    }

    // ── test.json ────────────────────────────────────────────────
    private void controllaJson() {
        try {
            config = JsonLoader.load(hardwareMap.appContext, "test.json");
            esito("JSON partenza", config.start != null, "");
            esito("JSON unita", "cm".equalsIgnoreCase(config.units), "units = " + config.units);
            int n = config.segments.size();
            for (int i = 0; i < n; i++) {
                AutonomaConfig.Segment s = config.segments.get(i);
                boolean curva = "curve".equals(s.type);
                boolean ok = s.id == i && s.to != null && s.robot_heading != null
                        && (curva || "line".equals(s.type))
                        && (!curva || (s.controls != null && !s.controls.isEmpty()));
                if (!ok) esito("JSON segmento " + i, false, "id, type, to, heading o controls");
            }
            if (config.mechanisms != null) {
                for (AutonomaConfig.Mechanism m : config.mechanisms) {
                    boolean ok = "point".equals(m.type)
                            ? m.mechanism != null && m.after_segment >= 0 && m.after_segment < n
                            : m.from != null && m.to != null && m.from.global() <= m.to.global()
                              && m.to.global() <= n;
                    if (!ok) esito("JSON meccanismo " + m.type, false, "tratto o segmento errato");
                }
            }
            config.convertToInches();
        } catch (RuntimeException e) {
            esito("JSON test.json", false, e.getMessage());
        }
    }

    // ── percorso vero, con le tue MotionUtils ────────────────────
    private void provaPercorso() {
        final long[] ciclo = {0, 0}; // ultimo istante, ciclo peggiore (ms)
        ActionHandler actions = new ActionHandler(this, robot, follower) {
            @Override
            public void updateAtPosition(double g) {
                long ora = System.currentTimeMillis();
                if (ciclo[0] != 0) ciclo[1] = Math.max(ciclo[1], ora - ciclo[0]);
                ciclo[0] = ora;
                super.updateAtPosition(g);
            }
        };
        actions.loadMechanisms(config.mechanisms);
        MotionUtils.startMatchClock(config.match_duration, null); // niente parcheggio

        double prevX = config.start.x, prevY = config.start.y;
        long inizio = System.currentTimeMillis();
        try {
            for (AutonomaConfig.Segment seg : config.segments) {
                controlla();
                ciclo[0] = 0;
                ciclo[1] = 0;
                long t0 = System.currentTimeMillis();
                MotionUtils.executeSegment(this, follower, seg, actions, prevX, prevY);
                double tempo = (System.currentTimeMillis() - t0) / 1000.0;
                controlla();

                Pose fine = follower.pose();
                double errCm = Math.hypot(fine.x() - seg.to.x, fine.y() - seg.to.y) * 2.54;
                double atteso = seg.align != null ? seg.align : seg.robot_heading.end;
                double errGradi = Math.abs(HeadingPIDF.wrap(
                        atteso - Math.toDegrees(fine.heading())));

                // tempo minimo teorico: linea retta a v_max, piu' le soste volute
                double minimo = 0;
                if (seg.speed != null && seg.speed.v_max > 0)
                    minimo = Math.hypot(seg.to.x - prevX, seg.to.y - prevY) * 2.54
                            / seg.speed.v_max;
                AutonomaConfig.ParsedAction az = AutonomaConfig.parseAction(seg.action);
                if (az.type == AutonomaConfig.ActionType.WAIT) minimo += az.duration;
                double soste = 0;
                if (config.mechanisms != null)
                    for (AutonomaConfig.Mechanism m : config.mechanisms)
                        if ("point".equals(m.type) && m.after_segment == seg.id)
                            soste = Math.max(soste, m.delay + m.time);
                minimo += soste;

                esito("Segmento " + seg.id, errCm < 5 && errGradi < 5, String.format(
                        "err %.1f cm, %.1f gradi | %.1f s (minimo %.1f) | ciclo max %d ms",
                        errCm, errGradi, tempo, minimo, ciclo[1]));
                if (errCm > 30) throw new RuntimeException("troppo fuori percorso, mi fermo");

                prevX = seg.to.x;
                prevY = seg.to.y;
            }
            double totale = (System.currentTimeMillis() - inizio) / 1000.0;
            esito("Durata totale", totale <= config.match_duration,
                    String.format("%.1f su %d s", totale, config.match_duration));
        } finally {
            actions.stopAll();
            follower.stop();
        }
    }

    private void provaPIDF(double angolo) {
        HeadingPIDF pid = new HeadingPIDF();
        double h = posa()[2];
        pid.update(h);
        pid.vaiA(h + angolo);
        double oltre = 0;
        long t0 = System.currentTimeMillis();
        while (System.currentTimeMillis() - t0 < 2500) {
            controlla();
            pid.update(posa()[2]);
            double c = pid.correzione();
            potenze(c, c, -c, -c);
            oltre = Math.max(oltre, -pid.getErrore() * Math.signum(angolo));
            sleep(10);
        }
        potenze(0, 0, 0, 0);
        double errore = Math.abs(pid.getErrore());
        esito("PIDF " + (int) angolo, errore < 2 && oltre < 3,
                String.format("errore %.1f, oltre %.1f gradi", errore, oltre));
    }

    /** Ritorna {cm avanti, cm a sinistra, gradi ruotati, ampere}. */
    private double[] muovi(double[] p, long ms, DcMotor daMisurare) {
        double[] a = posa();
        potenze(p[0], p[1], p[2], p[3]);
        double ampere = 0;
        long t0 = System.currentTimeMillis();
        while (System.currentTimeMillis() - t0 < ms) {
            controlla();
            if (daMisurare != null)
                ampere = Math.max(ampere, ((DcMotorEx) daMisurare).getCurrent(CurrentUnit.AMPS));
            sleep(10);
        }
        potenze(0, 0, 0, 0);
        pausa(400);
        double[] b = posa();

        double[] d = differenza(a, b);
        d[3] = ampere;
        return d;
    }

    /** Spostamento visto dal robot: {cm avanti, cm a sinistra, gradi, 0}. */
    private static double[] differenza(double[] a, double[] b) {
        double h = Math.toRadians(a[2]);
        double dx = b[0] - a[0], dy = b[1] - a[1];
        return new double[]{
                dx * Math.cos(h) + dy * Math.sin(h),
                -dx * Math.sin(h) + dy * Math.cos(h),
                HeadingPIDF.wrap(b[2] - a[2]),
                0};
    }

    /** {x cm, y cm, heading gradi} */
    private double[] posa() {
        robot.pinpoint.update();
        if (robot.pinpoint.getDeviceStatus() != GoBildaPinpointDriver.DeviceStatus.READY)
            throw new RuntimeException("Pinpoint: " + robot.pinpoint.getDeviceStatus());
        return new double[]{
                robot.pinpoint.getPosition().getX(DistanceUnit.CM),
                robot.pinpoint.getPosition().getY(DistanceUnit.CM),
                robot.pinpoint.getPosition().getHeading(AngleUnit.DEGREES)};
    }

    private void potenze(double lf, double lb, double rf, double rb) {
        if (robot.lfD == null) return;
        robot.lfD.setPower(lf);
        robot.lbD.setPower(lb);
        robot.rfD.setPower(rf);
        robot.rbD.setPower(rb);
    }

    private void controlla() {
        if (!opModeIsActive() || gamepad1.b) throw new RuntimeException("fermato");
    }

    private void pausa(long ms) {
        long t0 = System.currentTimeMillis();
        while (System.currentTimeMillis() - t0 < ms) {
            controlla();
            sleep(10);
        }
    }

    private static String descrivi(double[] r) {
        return String.format("avanti %.0f, sinistra %.0f cm", r[0], r[1]);
    }

    private void esito(String nome, boolean ok, String dettaglio) {
        if (!ok) errori++;
        referto.append(ok ? "OK      " : "ERRORE  ").append(nome)
                .append("  ").append(dettaglio).append('\n');
        telemetry.addLine(referto.toString());
        telemetry.update();
    }
}