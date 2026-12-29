package org.firstinspires.ftc.teamcode.vision;

import android.util.Size;

import com.acmerobotics.dashboard.FtcDashboard;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.ArrayList;
import java.util.List;

/**
 * Gestisce la webcam Logitech: rileva AprilTag e cluster e invia il video a
 * FTC Dashboard. Se la camera manca, il resto del robot continua a funzionare.
 * <p>
 * Utilizzo:
 * update() a ogni ciclo, poi getDetectedTags(), getClusterByName(nome) o
 * getScorableCluster(rossa); stop() alla fine. Nome nella configurazione: Logitech.
 */

public class Logitech {

    private AprilTagProcessor aprilTagProcessor;
    private VisionPortal visionPortal;
    private List<AprilTagDetection> detectedTags = new ArrayList<>();
    private Telemetry telemetry;
    private boolean available = false;

    /// true solo se la camera è partita davvero

    public Logitech(HardwareMap hw, Telemetry telemetry) {
        this.telemetry = telemetry;

        try {
            aprilTagProcessor = new AprilTagProcessor.Builder()
                    .setDrawTagID(true)
                    .setDrawTagOutline(true)
                    .setDrawAxes(true)
                    .setDrawCubeProjection(true)
                    .setOutputUnits(DistanceUnit.CM, AngleUnit.DEGREES)
                    .build();

            VisionPortal.Builder builder = new VisionPortal.Builder();
            builder.setCamera(hw.get(WebcamName.class, "Logitech")); /// lancia eccezione se non esiste
            builder.setCameraResolution(new Size(640, 480));
            builder.addProcessor(aprilTagProcessor);

            visionPortal = builder.build();
            available = true;

            try {
                FtcDashboard.getInstance().startCameraStream(visionPortal, 15);
            } catch (Exception e) {
                /// il dashboard è opzionale: se manca, la camera funziona lo stesso
            }
        } catch (Exception e) {
            /// camera non trovata o non avviata: si va avanti senza visione
            available = false;
            visionPortal = null;
            aprilTagProcessor = null;
            if (telemetry != null) {
                telemetry.addLine("Logitech non disponibile: " + e.getMessage());
            }
        }
    }

    public boolean isAvailable() {
        return available;
    }

    public void update() {
        if (!available || aprilTagProcessor == null) {
            return; /// detectedTags resta vuota
        }
        try {
            detectedTags = aprilTagProcessor.getDetections();
        } catch (Exception e) {
            detectedTags = new ArrayList<>();
        }
    }

    public List<AprilTagDetection> getDetectedTags() {
        return detectedTags;
    }

    /// restituisce il cluster con quel nome oppure null se non è visibile
    public AprilTagClusterDetection getClusterByName(String name) {
        for (AprilTagDetection detection : detectedTags) {
            if (detection instanceof AprilTagClusterDetection) {
                AprilTagClusterDetection cluster = (AprilTagClusterDetection) detection;
                if (cluster.metadata.name.equalsIgnoreCase(name)) {
                    return cluster;
                }
            }
        }
        return null;
    }

    /// restituisce il cluster dell'alleanza utilizzabile, null se non c'è
    public AprilTagClusterDetection getScorableCluster(boolean redAlliance) {
        String prefix = redAlliance ? "R" : "B";
        AprilTagClusterDetection best = null;

        for (AprilTagDetection detection : detectedTags) {
            if (!(detection instanceof AprilTagClusterDetection)) {
                continue;
            }
            AprilTagClusterDetection cluster = (AprilTagClusterDetection) detection;

            boolean rightAlliance = cluster.metadata.name.toUpperCase().startsWith(prefix);

            if (rightAlliance && (best == null || cluster.percentClusterFound > best.percentClusterFound)) {
                best = cluster;
            }
        }
        return best;
    }

    public void stop() {
        try {
            FtcDashboard.getInstance().stopCameraStream();
        } catch (Exception e) {
            /// ignorato
        }
        if (visionPortal != null) {
            visionPortal.close();
            visionPortal = null;
        }
        available = false;
    }
}