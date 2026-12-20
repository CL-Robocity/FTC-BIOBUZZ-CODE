package org.firstinspires.ftc.teamcode.opmodes;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.general.Controller;
import org.firstinspires.ftc.teamcode.general.Robot;

@TeleOp(name = "TeleOp - FTC", group = "OpModes")
public class MainTeleOp extends LinearOpMode {
    private static final boolean DEBUG_STATE = false;

    @Override
    public void runOpMode() throws InterruptedException {

        Robot robot;
        Controller controller = new Controller(gamepad1, gamepad2);

        try {
            telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
            robot = new Robot(hardwareMap, telemetry);
            robot.limeLight.pipeLineSwitch(1);
            telemetry.addLine("La vespa è in moto e pronta a partire!");
            telemetry.update();
        } catch (Exception a) {
            telemetry.addData("Errore durante l'inizializzazione: ", a.getMessage());
            telemetry.update();

            waitForStart();
            return; // Termina l'op mode
        }


        waitForStart();
        robot.Start();

        while (opModeIsActive()) {
            robot.Update();


            robot.standardMvmnt.move(
                    controller.forward(),
                    controller.strafe(),
                    controller.turn(),
                    controller.breek(),
                    controller.accel()
            );

            telemetry.addData("Colore palla riconosciuto", (robot.limeLight.currentPipeLine == 1) ? "rosso"
                    : (robot.limeLight.currentPipeLine == 2) ? "Blu"
                    : "Giallo");
            telemetry.addData("LL collegata", robot.limeLight.isConnected());
            telemetry.addData("LL running", robot.limeLight.isRunning());
            telemetry.addData("LL pipeline", robot.limeLight.currentPipeLine);
            telemetry.addData("LL bersaglio", robot.limeLight.hasTarget());
            telemetry.update();
        }

    }
}
