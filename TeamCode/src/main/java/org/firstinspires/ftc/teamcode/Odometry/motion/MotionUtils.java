package org.firstinspires.ftc.teamcode.Odometry.motion;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Odometry.ActionHandler;
import org.firstinspires.ftc.teamcode.Odometry.AutonomaConfig;
import org.firstinspires.ftc.teamcode.Odometry.Constants;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;

public class MotionUtils {

    private static final double FOLLOW_TIMEOUT_S = 10.0;
    private static final double ALIGN_TIMEOUT_S  = 2.0;
    private static final double ALIGN_TOL_DEG    = 4.0;

    // Orologio del match + parcheggio d'emergenza
    private static ElapsedTime matchTimer = null;
    private static double parkAtS = Double.POSITIVE_INFINITY;


    // ══════════════════════════════════════════════════════════════════
    // ENTRY POINT UNICO — chiamato da Autonoma per ogni segmento
    // ══════════════════════════════════════════════════════════════════

    public static void executeSegment(LinearOpMode op,
                                      Follower follower,
                                      AutonomaConfig.Segment seg,
                                      ActionHandler actions,
                                      double prevX, double prevY) {

        switch (seg.type) {

            case "line":
            case "curve": {

                // 1. Allineamento preventivo all'heading iniziale
                if (!ensureStartHeading(
                        op,
                        follower,
                        seg.robot_heading.start)) {
                    return;
                }

                if (!op.opModeIsActive() || parkRequested()) return;

                // 2. Costruzione ed esecuzione del percorso
                Path path = buildPath(prevX, prevY, seg);

                // Del blocco "speed" del JSON si usa solo v_max, come tetto
                if (seg.speed != null) path = limitSpeed(path, seg.speed.v_max);

                followBlocking(op, follower, path, seg, actions);

                break;
            }

            default:
                throw new RuntimeException(
                        "Tipo segmento sconosciuto: " + seg.type
                );
        }

        if (!op.opModeIsActive() || parkRequested()) return;

        finishSegment(op, follower, seg, actions);
    }


    // ══════════════════════════════════════════════════════════════════
    // START HEADING ALIGNMENT
    // ══════════════════════════════════════════════════════════════════

    /**
     * Verifica che il robot sia orientato correttamente
     * prima di iniziare un nuovo segmento.
     *
     * Se l'heading attuale differisce da quello richiesto,
     * il robot ruota sul posto.
     */
    private static boolean ensureStartHeading(LinearOpMode op,
                                              Follower follower,
                                              double targetDeg) {

        double targetRad = Math.toRadians(targetDeg);
        double toleranceRad = Math.toRadians(ALIGN_TOL_DEG);

        double currentRad = follower.pose().heading();

        double error = normalizeAngle(targetRad - currentRad);

        // Se siamo già allineati non serve ruotare
        if (Math.abs(error) <= toleranceRad) {
            return true;
        }

        // Altrimenti esegue la rotazione sul posto
        return alignHeading(
                op,
                follower,
                targetDeg,
                ALIGN_TOL_DEG
        );
    }


    // ══════════════════════════════════════════════════════════════════
    // FINISH SEGMENT
    // ══════════════════════════════════════════════════════════════════

    /**
     * Fine segmento, nell'ordine dell'HUD:
     *
     * ALIGN -> azioni puntuali del nodo
     * -> action (wait).
     */
    private static void finishSegment(LinearOpMode op,
                                      Follower follower,
                                      AutonomaConfig.Segment seg,
                                      ActionHandler actions) {

        // 1. Align: ruota sul posto
        if (seg.align != null) {

            boolean aligned = alignHeading(
                    op,
                    follower,
                    seg.align,
                    ALIGN_TOL_DEG
            );

            if (!aligned) return;
        }

        if (!op.opModeIsActive() || parkRequested()) return;

        // 2. Azioni puntuali con after_segment == id
        actions.runPointActions(seg.id);

        if (!op.opModeIsActive() || parkRequested()) return;

        // 3. Action: "move" non fa nulla, {"wait": s} aspetta fermo
        AutonomaConfig.ParsedAction act =
                AutonomaConfig.parseAction(seg.action);

        if (act.type == AutonomaConfig.ActionType.WAIT) {
            actions.waitSeconds(act.duration);
        }
    }


    // ══════════════════════════════════════════════════════════════════
    // BUILD PATH
    // ══════════════════════════════════════════════════════════════════

    public static Path buildPath(double fromX,
                                 double fromY,
                                 AutonomaConfig.Segment seg) {

        Pose from = new Pose(fromX, fromY);
        Pose to   = new Pose(seg.to.x, seg.to.y);

        Path path;

        switch (seg.type) {

            case "line":
                path = line(from, to);
                break;

            case "curve": {
                if (seg.controls == null || seg.controls.isEmpty()) {
                    throw new RuntimeException(
                            "Segmento " + seg.id + ": curve senza control points");
                }

                // Come l'HUD: cubica con 2 punti di controllo.
                // Con un solo control point viene usato due volte;
                // con 2 o più si usano il primo e l'ultimo.
                AutonomaConfig.Point cA = seg.controls.get(0);
                AutonomaConfig.Point cB = seg.controls.get(seg.controls.size() - 1);

                path = curve(from, new Pose(cA.x, cA.y), new Pose(cB.x, cB.y), to);
                break;
            }

            default:
                throw new RuntimeException("Tipo segmento sconosciuto: " + seg.type);
        }

        double start = Math.toRadians(seg.robot_heading.start);
        double end   = Math.toRadians(seg.robot_heading.end);

        return Math.abs(normalizeAngle(end - start)) < Math.toRadians(1.0)
                ? path.constant(start)
                : path.linear(start, end);
    }

    /**
     * Tetto di velocita' valido solo per questo percorso: Pedro lo applica quando
     * lo inizia e lo toglie quando finisce. v_max e' in cm/s, Pedro usa pollici/s.
     * v_max <= 0 significa nessun limite.
     */
    private static Path limitSpeed(Path path, double vMaxCm) {
        if (vMaxCm <= 0) return path;
        return path.with(
                Constants.foresightConfig.maxVelocityConstraint.at(vMaxCm / 2.54));
    }


    // ══════════════════════════════════════════════════════════════════
    // FOLLOW BLOCKING (line / curve)
    // ══════════════════════════════════════════════════════════════════

    public static void followBlocking(LinearOpMode op,
                                      Follower follower,
                                      Path path,
                                      AutonomaConfig.Segment seg,
                                      ActionHandler actions) {

        follower.follow(path);

        ElapsedTime timer = new ElapsedTime();

        while (op.opModeIsActive()
                && follower.following()      // a fine percorso passa da solo in "hold"
                && !parkRequested()
                && timer.seconds() < FOLLOW_TIMEOUT_S) {

            follower.update();

            if (!follower.following()) break;

            // frazione di lunghezza d'arco, quella usata dall'HUD
            double progress = follower.completion();

            actions.updateAtPosition(seg.id + progress);

            op.telemetry.addData("progress", "%.3f", progress);
            op.telemetry.addData("pose", "x %.1f  y %.1f  h %.1f",
                    follower.pose().x(),
                    follower.pose().y(),
                    Math.toDegrees(follower.pose().heading()));
            op.telemetry.update();
        }

        if (!op.opModeIsActive() || parkRequested()) {
            follower.stop();
            return;
        }

        actions.updateAtPosition(seg.id + 1.0);
    }


    // ══════════════════════════════════════════════════════════════════
    // PARCHEGGIO D'EMERGENZA
    // ══════════════════════════════════════════════════════════════════

    /**
     * Da chiamare subito dopo waitForStart():
     * avvia l'orologio del match.
     */
    public static void startMatchClock(
            double matchDurationS,
            AutonomaConfig.Park park) {

        matchTimer = new ElapsedTime();

        parkAtS = (park == null)
                ? Double.POSITIVE_INFINITY
                : matchDurationS - park.trigger_time;
    }


    /**
     * True quando mancano meno di trigger_time secondi
     * (e il parcheggio è attivo).
     */
    public static boolean parkRequested() {

        return matchTimer != null
                && matchTimer.seconds() >= parkAtS;
    }


    /**
     * Lascia tutto e va in linea retta al punto di parcheggio,
     * con velocita' massima park.v.
     *
     * Nota: il JSON non contiene le zone vietate,
     * quindi qui non c'è l'aggiramento che l'HUD mostra
     * nella simulazione.
     */
    public static void goPark(LinearOpMode op,
                              Follower follower,
                              ActionHandler actions,
                              AutonomaConfig.Park park) {

        actions.stopAll();
        follower.stop();

        Pose cur = follower.pose();

        Path path = line(cur, new Pose(park.x, park.y))
                .linear(cur.heading(), Math.toRadians(park.heading));

        follower.follow(limitSpeed(path, park.v));

        ElapsedTime timer = new ElapsedTime();

        while (op.opModeIsActive()
                && follower.following()
                && timer.seconds() < FOLLOW_TIMEOUT_S) {

            follower.update();
        }
    }


    // ══════════════════════════════════════════════════════════════════
    // ALIGN
    // ══════════════════════════════════════════════════════════════════

    /**
     * Ruota il robot sul posto fino a raggiungere l'heading richiesto.
     *
     * @return true se l'allineamento è stato completato,
     *         false se è scaduto il timeout o l'OpMode è terminato.
     */
    public static boolean alignHeading(LinearOpMode op,
                                       Follower follower,
                                       double targetDeg,
                                       double toleranceDeg) {

        double targetRad = Math.toRadians(targetDeg);

        double toleranceRad = Math.toRadians(toleranceDeg);

        Pose current = follower.pose();

        // Mantiene la posizione X/Y e modifica solamente l'heading.
        follower.hold(new Pose(
                current.x(),
                current.y(),
                targetRad
        ));

        ElapsedTime timer = new ElapsedTime();

        boolean aligned = false;

        while (op.opModeIsActive()
                && !parkRequested()
                && timer.seconds() < ALIGN_TIMEOUT_S) {

            follower.update();

            double error = normalizeAngle(
                    targetRad - follower.pose().heading()
            );

            op.telemetry.addData("ALIGN target", "%.2f", targetDeg);
            op.telemetry.addData(
                    "ALIGN current",
                    "%.2f",
                    Math.toDegrees(follower.pose().heading())
            );
            op.telemetry.addData(
                    "ALIGN error",
                    "%.2f",
                    Math.toDegrees(error)
            );

            op.telemetry.update();

            if (Math.abs(error) <= toleranceRad) {
                aligned = true;
                break;
            }
        }

        follower.stop();

        return aligned;
    }


    // ══════════════════════════════════════════════════════════════════
    // ANGLE NORMALIZATION
    // ══════════════════════════════════════════════════════════════════

    /**
     * Normalizza un angolo nell'intervallo [-PI, PI].
     */
    private static double normalizeAngle(double angle) {

        while (angle > Math.PI) {
            angle -= 2 * Math.PI;
        }

        while (angle < -Math.PI) {
            angle += 2 * Math.PI;
        }

        return angle;
    }
}
