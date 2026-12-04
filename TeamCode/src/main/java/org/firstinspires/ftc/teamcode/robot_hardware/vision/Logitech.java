package org.firstinspires.ftc.teamcode.robot_hardware.vision;

//prova
//git prova2

import android.util.Size;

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

public class Logitech {

    private AprilTagProcessor aprilTagProcessor;
    /// analizza le immagini e trova i tag
    private VisionPortal visionPortal;
    /// passa le immagini da analizzare
    private List<AprilTagDetection> detectedTags = new ArrayList<>();
    /// lista di tag visti
    private Telemetry telemetry;

    public Logitech(HardwareMap hwMap, Telemetry telemetry) {
        this.telemetry = telemetry;

        aprilTagProcessor = new AprilTagProcessor.Builder() ///disegna sull'immagine della cam con l'ID
                .setDrawTagID(true)
                .setDrawTagOutline(true)
                .setDrawAxes(true)
                .setDrawCubeProjection(true)
                .setOutputUnits(DistanceUnit.CM, AngleUnit.DEGREES)
                .build();


        VisionPortal.Builder builder = new VisionPortal.Builder();  ///sceglie la cam, imposta la risoluzione e collega il processore
        builder.setCamera(hwMap.get(WebcamName.class, "Logitech"));
        builder.setCameraResolution(new Size(640, 480));
        builder.addProcessor(aprilTagProcessor);

        visionPortal = builder.build(); ///per farla partire
    }

    public void update() {
        detectedTags = aprilTagProcessor.getDetections(); /// controlla i tag riconosciuti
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


    /// restituisce cluster dell'alleanza che è utilizzabile
    /// Nessuno se non c'è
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
        if (visionPortal != null) {
            visionPortal.close();
        }
    }
}
