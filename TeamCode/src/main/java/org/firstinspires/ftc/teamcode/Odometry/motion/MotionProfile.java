package org.firstinspires.ftc.teamcode.Odometry.motion;

public class MotionProfile {

    /**
     * Dato t in [0,1] restituisce la potenza in [0,1] per setMaxPower().
     *
     * t < brakePoint  -> accelerazione: parte da vStart, cresce con pendenza accel,
     *                    mai sotto vMin (altrimenti con vStart = 0 il robot non parte)
     *                    e mai sopra vMax.
     * t >= brakePoint -> decelerazione: scende con pendenza decel, non sotto vMin.
     */
    public static double compute(double t, MotionConfig cfg) {
        double v =Math.min(cfg.vMax, Math.max(cfg.vStart + cfg.accel * t, cfg.vMin) );

        if (t > cfg.brakePoint) {
            v = Math.max(cfg.vMin, cfg.vMax - cfg.decel * (t - cfg.brakePoint));
        }

        double power = v / MotionConfig.V_PHYSICAL_MAX;
        return Math.min(1.0, Math.max(0.0, power));
    }
}
