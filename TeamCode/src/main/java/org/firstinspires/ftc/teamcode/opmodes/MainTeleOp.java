package org.firstinspires.ftc.teamcode.opmodes;

import static org.firstinspires.ftc.teamcode.mechanism.outtake.Allignshoot.SERVO_CENTER;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.general.Controller;
import org.firstinspires.ftc.teamcode.general.Robot;
import org.firstinspires.ftc.teamcode.mechanism.Intake;
import org.firstinspires.ftc.teamcode.vision.LimeLight;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;

@TeleOp(name = "TeleOp - FTC", group = "OpModes")
public class MainTeleOp extends LinearOpMode {
    private double maxTempo;
    private final LimeLight.Alliance alliance = LimeLight.Alliance.RED;

    @Override
    public void runOpMode() throws InterruptedException {


        Robot robot;
        Controller controller = new Controller(gamepad1, gamepad2);

        try {

            telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
            robot = new Robot(hardwareMap, telemetry);

            robot.hardware.turretservo.setPosition(SERVO_CENTER);

            telemetry.addData("Alleanza", alliance);
            telemetry.addLine("La vespa è in moto e pronta a partire!");
            telemetry.update();

        } catch (Exception a) {
            telemetry.addData("Errore durante l'inizializzazione: ", a.getMessage());
            telemetry.update();

            waitForStart();
            return; // Termina l'op mode
        }

        Controller ctrl = new Controller(gamepad1, gamepad2);
        ctrl.setMapping(Controller.Mapping.SINGLEDRIVER);

        waitForStart();

        robot.Start(alliance);
        robot.limelight.impostaConteggio(0, 0);

        while (opModeIsActive()) {

            robot.Update();

            long start = System.nanoTime();

            /// Logitech
            AprilTagClusterDetection target = robot.logitech.getScorableCluster(alliance == LimeLight.Alliance.RED);

            /// Controlli e movimento
            ctrl.update();
            robot.standardMvmnt.move(ctrl, robot.hardware);

            /// Intake
            robot.intake.intakeControl(true, false, true);

            /// Flywheel
            robot.flywheel.flyControl(true, 2700);


            /// Calcolo del tempo di loop
            double tempo = ((System.nanoTime()) - start) / 1e6;
            maxTempo = Math.max(maxTempo, tempo);

            /// Torretta
            robot.align.punta(robot.mira.direzione);

            /*
             *  TELEMETRY: Questa è una prova, troppo lunga per le gare
             */

            /// Limelight
            telemetry.addData("Alleanza", alliance);
            telemetry.addData("LL collegata", robot.limelight.isConnected());
            telemetry.addData("Conteggio impostato", robot.limelight.conteggioImpostato());
            telemetry.addData("Gialle", robot.limelight.getGialle());
            telemetry.addData("Proprie", robot.limelight.getProprie());
            telemetry.addData("Totale", robot.limelight.getTotale());
            telemetry.addData("Avversaria visibile", robot.limelight.avversariaVisibile());
            telemetry.addData("Area (%)", "%.2f", robot.limelight.getArea());
            telemetry.addData("Y (gradi)", "%.2f", robot.limelight.getY());
            telemetry.addData("Fotogramma", robot.limelight.getFotogramma());
            telemetry.addData("Calcolo (ms)", "%.1f", robot.limelight.getTempoCalcoloMs());
            /// Intake
            telemetry.addData("Intake", (Intake.holding) ? "Stop" : "Acceso");
            /// Logitech
            telemetry.addData("Rilevamenti", robot.logitech.getDetectedTags().size());
            telemetry.addData("Cluster", (target != null) ? target.metadata.name : "Nessun cluster");
            /// Allineamento torretta
            telemetry.addData("x, y (m)", "%.2f, %.2f", robot.mira.x, robot.mira.y);
            telemetry.addData("Distanza (m)", "%.2f", robot.mira.distanza);
            telemetry.addData("Angolo di tiro", "%.1f", robot.mira.angolo);
            telemetry.addData("Torretta", "%.1f", robot.mira.direzione);
            /// Utilities
            telemetry.addData("Tempo loop", tempo);
            telemetry.addData("Loop più lungo: ", maxTempo);
            telemetry.update();
        }
        robot.Stop();
    }
}
