
package org.firstinspires.ftc.teamcode.Odometry.motion;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierCurve;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.PathBuilder;
import com.pedropathing.paths.PathChain;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Odometry.ActionHandler;
import org.firstinspires.ftc.teamcode.Odometry.AutonomaConfig;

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
                MotionConfig cfg = new MotionConfig(seg.speed);

                PathChain path = buildPath(
                        follower,
                        prevX,
                        prevY,
                        seg
                );

                followBlocking(op, follower, path, cfg, seg, actions);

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

        double currentRad = follower.getPose().getHeading();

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

    public static PathChain buildPath(Follower follower,
                                      double fromX,
                                      double fromY,
                                      AutonomaConfig.Segment seg) {

        Pose from = new Pose(fromX, fromY);
        Pose to = new Pose(seg.to.x, seg.to.y);

        double headingStartRad =
                Math.toRadians(seg.robot_heading.start);

        double headingEndRad =
                Math.toRadians(seg.robot_heading.end);

        boolean sameHeading =
                Math.abs(normalizeAngle(
                        headingEndRad - headingStartRad
                )) < Math.toRadians(1.0);


        switch (seg.type) {

            case "line": {

                PathBuilder builder = follower.pathBuilder()
                        .addPath(new BezierLine(from, to));

                if (sameHeading) {
                    builder.setConstantHeadingInterpolation(
                            headingStartRad
                    );
                } else {
                    builder.setLinearHeadingInterpolation(
                            headingStartRad,
                            headingEndRad
                    );
                }

                return builder.build();
            }


            case "curve": {

                if (seg.controls == null || seg.controls.isEmpty()) {
                    throw new RuntimeException(
                            "Segmento " + seg.id +
                                    ": curve senza control points"
                    );
                }

                // Come l'HUD: cubica con 2 punti di controllo.
                // Con un solo control point viene usato due volte;
                // con 2 o più si usano il primo e l'ultimo.

                AutonomaConfig.Point cA = seg.controls.get(0);

                AutonomaConfig.Point cB =
                        seg.controls.get(seg.controls.size() - 1);

                Pose c1 = new Pose(cA.x, cA.y);
                Pose c2 = new Pose(cB.x, cB.y);

                PathBuilder builder = follower.pathBuilder()
                        .addPath(new BezierCurve(from, c1, c2, to));

                if (sameHeading) {
                    builder.setConstantHeadingInterpolation(
                            headingStartRad
                    );
                } else {
                    builder.setLinearHeadingInterpolation(
                            headingStartRad,
                            headingEndRad
                    );
                }

                return builder.build();
            }


            default:
                throw new RuntimeException(
                        "Tipo segmento sconosciuto: " + seg.type
                );
        }
    }


    // ══════════════════════════════════════════════════════════════════
    // FOLLOW BLOCKING (line / curve)
    // ══════════════════════════════════════════════════════════════════

    public static void followBlocking(LinearOpMode op,
                                      Follower follower,
                                      PathChain path,
                                      MotionConfig cfg,
                                      AutonomaConfig.Segment seg,
                                      ActionHandler actions) {

        final boolean isCurve = "curve".equals(seg.type);

        follower.followPath(path, true);

        ElapsedTime timer = new ElapsedTime();

        while (op.opModeIsActive()
                && follower.isBusy()
                && !follower.atParametricEnd()
                && !parkRequested()
                && timer.seconds() < FOLLOW_TIMEOUT_S) {

            double t = follower.getCurrentTValue();

            // Posizione lungo il segmento come frazione
            // di lunghezza d'arco (quella dell'HUD).
            double progress = isCurve
                    ? follower.getPathCompletion()
                    : t;

            double power;

            if (isCurve) {

                // Curve: niente brake_point / decel.
                // La frenata la gestisce Pedro.

                power = Math.min(
                        1.0,
                        cfg.vMax / MotionConfig.V_PHYSICAL_MAX
                );

            } else {

                power = MotionProfile.compute(t, cfg);
            }

            follower.setMaxPower(power);

            actions.updateAtPosition(seg.id + progress);

            follower.update();

            op.telemetry.addData("t", "%.3f", t);
            op.telemetry.addData("progress", "%.3f", progress);
            op.telemetry.addData("power", "%.2f", power);
            op.telemetry.addData("pose", follower.getPose());

            op.telemetry.update();
        }

        follower.setMaxPower(1.0);

        if (!op.opModeIsActive() || parkRequested()) {
            follower.breakFollowing();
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
     * a potenza costante park.v.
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

        follower.breakFollowing();

        Pose cur = follower.getPose();

        PathChain path = follower.pathBuilder()
                .addPath(new BezierLine(
                        new Pose(cur.getX(), cur.getY()),
                        new Pose(park.x, park.y)
                ))
                .setLinearHeadingInterpolation(
                        cur.getHeading(),
                        Math.toRadians(park.heading)
                )
                .build();

        double power = Math.max(
                0.0,
                Math.min(
                        1.0,
                        park.v / MotionConfig.V_PHYSICAL_MAX
                )
        );

        follower.setMaxPower(power);

        follower.followPath(path, true);

        ElapsedTime timer = new ElapsedTime();

        while (op.opModeIsActive()
                && follower.isBusy()
                && !follower.atParametricEnd()
                && timer.seconds() < FOLLOW_TIMEOUT_S) {

            follower.update();
        }

        follower.setMaxPower(1.0);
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

        Pose current = follower.getPose();

        // Mantiene la posizione X/Y e modifica solamente l'heading.
        follower.holdPoint(new Pose(
                current.getX(),
                current.getY(),
                targetRad
        ));

        ElapsedTime timer = new ElapsedTime();

        boolean aligned = false;

        while (op.opModeIsActive()
                && !parkRequested()
                && timer.seconds() < ALIGN_TIMEOUT_S) {

            follower.update();

            double error = normalizeAngle(
                    targetRad - follower.getPose().getHeading()
            );

            op.telemetry.addData("ALIGN target", "%.2f", targetDeg);
            op.telemetry.addData(
                    "ALIGN current",
                    "%.2f",
                    Math.toDegrees(follower.getPose().getHeading())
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

        follower.breakFollowing();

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
