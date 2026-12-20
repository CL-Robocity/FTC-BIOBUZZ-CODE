package org.firstinspires.ftc.teamcode.opmodes;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.general.Robot;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;


@TeleOp
public class AprilTagLogitech extends LinearOpMode {
    Robot robot;

    @Override
    public void runOpMode() throws InterruptedException {
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        robot = new Robot(hardwareMap, telemetry);

        boolean redAlliance = true; ///alleanza di default è la rossa


        waitForStart();
        robot.Start();

        while (opModeIsActive()) {
            robot.Update();


            telemetry.addData("Rilevamenti", robot.logitech.getDetectedTags().size()); ///num totale di tag visti al momento


            AprilTagClusterDetection target = robot.logitech.getScorableCluster(redAlliance); ///cerca il cluster

            if (target != null) {
                telemetry.addData("Cluster", target.metadata.name);
            } else {
                telemetry.addLine("Nessun cluster");
            }
            telemetry.update();
        }
        robot.Stop();
    }
}
