package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.general.Controller;
import org.firstinspires.ftc.teamcode.general.Robot;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;

@TeleOp(name = "TeleOp - FTC", group = "OpModes")
public class MainTeleOp extends LinearOpMode {
    private static final boolean DEBUG_STATE = false;

    private enum Alliance {
        RED,
        BLUE
    }

    private Alliance alliance;
    private double maxTempo = 0;

    @Override
    public void runOpMode() throws InterruptedException {

        Robot robot;
        Controller controller = new Controller(gamepad1, gamepad2);

        alliance = Alliance.RED;

        try {

            robot = new Robot(hardwareMap, telemetry);

            robot.limeLight.pipeLineSwitch(alliance == Alliance.RED ? 1 : 2);

            telemetry.addLine("La vespa è in moto e pronta a partire!");
            telemetry.update();

        } catch (Exception a) {
            telemetry.addData("Errore durante l'inizializzazione: ", a.getMessage());
            telemetry.update();

            waitForStart();
            return; // Termina l'op mode
        }

        Controller ctrl = new Controller(gamepad1, gamepad2);
        ctrl.setMapping(Controller.Mapping.STANDARD);//nel merge non ho capito perche ha sballato sta roba ma comunque va

        waitForStart();

        robot.Start();

        while (opModeIsActive()) {

            robot.Update();
            ctrl.update();
            long start = System.nanoTime();

            /// Logitech
            AprilTagClusterDetection target = robot.logitech.getScorableCluster(alliance == Alliance.RED);

            robot.standardMvmnt.move(ctrl, robot.hardware);


            /// Intake
            robot.intake.intakeControl(ctrl.intakeRun(), ctrl.intakeReverse(), ctrl.intakeAutoStop());

            /// Flywheel
            robot.flywheel.flyControl(ctrl.flyRun(), 2700);


            /// Calcolo del tempo di loop
            double tempo = ((System.nanoTime()) - start) / 1e6;
            maxTempo = Math.max(maxTempo, tempo);

            /// Limelight
            telemetry.addData("Colore palla riconosciuto", (robot.limeLight.currentPipeLine == 1) ? "rosso"
                    : (robot.limeLight.currentPipeLine == 2) ? "Blu"
                    : "Giallo");
            telemetry.addData("LL collegata", robot.limeLight.isConnected());
            telemetry.addData("LL running", robot.limeLight.isRunning());
            telemetry.addData("LL pipeline", robot.limeLight.currentPipeLine);
            telemetry.addData("LL bersaglio", robot.limeLight.hasTarget());
            /// Logitech
            telemetry.addData("Rilevamenti", robot.logitech.getDetectedTags().size());
            telemetry.addData("Cluster", (target != null) ? target.metadata.name : "Nessun cluster");
            /// Allineamento torretta
            robot.align.turnservo(telemetry);
            /// Utilities
            telemetry.addData("Tempo loop", tempo);
            telemetry.addData("Loop più lungo: ", maxTempo);
            telemetry.addData("Fly on", ctrl.flyRun());
            telemetry.update();
        }
    }
}
