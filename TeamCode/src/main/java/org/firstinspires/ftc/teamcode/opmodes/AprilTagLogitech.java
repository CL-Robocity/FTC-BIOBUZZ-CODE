package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.robot_hardware.vision.VisionLogitech;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
@TeleOp
public class AprilTagLogitech extends LinearOpMode {
    private final VisionLogitech tagWebcam = new VisionLogitech();

    @Override
    public void runOpMode() {
        tagWebcam.init(hardwareMap, telemetry);


        boolean redAlliance = true; ///alleanza di default è la rossa


        waitForStart();

        while (opModeIsActive()) {
            tagWebcam.update();

            telemetry.addData("Rilevamenti", tagWebcam.getDetectedTags().size()); ///num totale di tag visti al momento



            AprilTagClusterDetection target = tagWebcam.getScorableCluster(redAlliance); ///cerca il cluster
            if (target != null) {
                telemetry.addData("Cluster", target.metadata.name);
            } else {
                telemetry.addLine("Nessun cluster");
            }
            telemetry.update();
        }
        tagWebcam.stop();
    }
}
