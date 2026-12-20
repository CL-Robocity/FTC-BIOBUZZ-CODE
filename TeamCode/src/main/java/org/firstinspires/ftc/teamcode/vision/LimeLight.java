package org.firstinspires.ftc.teamcode.vision;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class LimeLight {

    /// ----------------------------------------* LIMELIGHT *----------------------------------------

    public int currentPipeLine = 1;
    private boolean valid = false;

    private final double ALTEZZA_CAMERA = 29;
    private final double ANGOLO_CAMERA = 21.2;
    private final double ALTEZZA_PALLINA = 0;
    private double tx = 0, ty = 0, ta = 0, distance = Double.NaN;


    /// --------------------------------------------------------------------------------------------


    private final Limelight3A limelight;


    public LimeLight(HardwareMap hw) {
        limelight = hw.tryGet(Limelight3A.class, "limelight");
        if (limelight != null) {
            limelight.setPollRateHz(100);
            pipeLineSwitch(1); // 1 = red, 2 = blue, 3 = yellow
        }
    }


    public void start() {
        if (limelight != null) {
            limelight.start();
        }
    }


    public void stop() {
        if (limelight != null) {
            limelight.stop();
        } else return;
    }


    public void pipeLineSwitch(int i) {
        if (limelight != null) {
            limelight.pipelineSwitch(i);
            currentPipeLine = i;
        } else return;
    }


    private double computeDistance(double tyDeg) {
        double angolo = Math.toRadians(ANGOLO_CAMERA - tyDeg);
        if (angolo <= 0.01) return distance = Double.NaN;
        return (ALTEZZA_CAMERA - ALTEZZA_PALLINA) / Math.tan(angolo);
    }


    public void update() {
        if (limelight != null) {
            LLResult result = limelight.getLatestResult();
            valid = result != null && result.isValid();

            if (valid) {
                tx = result.getTx();
                ty = result.getTy();
                ta = result.getTa();
                distance = computeDistance(ty);
            } else {
                distance = Double.NaN;
                tx = 0;
                ty = 0;
                ta = 0;
            }
        }
    }


    /// true se la Limelight esiste nella config e risponde
    public boolean isConnected() {
        return limelight != null && limelight.isConnected();
    }

    /// true se sta ricevendo risultati (anche senza bersaglio)
    public boolean isRunning() {
        return limelight != null && limelight.isRunning();
    }

    /// true se vede un bersaglio valido (il tuo vecchio isAvailable)
    public boolean hasTarget() {
        return valid && !Double.isNaN(distance);
    }

    public double getTx() {
        return tx;
    }

    public double getTy() {
        return ty;
    }

    public double getTa() {
        return ta;
    }

    public double getDistance() {
        return distance;
    }

}