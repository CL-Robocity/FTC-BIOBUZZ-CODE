package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.general.Controller;
import org.firstinspires.ftc.teamcode.general.Robot;

@TeleOp(name = "prova mappature", group = "OpModes")
public class provamappe extends LinearOpMode {
    @Override
    public void runOpMode() throws InterruptedException {

        Robot robot;

        try {
            robot = new Robot(hardwareMap, telemetry);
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
        robot.Start();

        while (opModeIsActive()) {
            robot.Update();
            ctrl.update();

            robot.standardMvmnt.move(ctrl, robot.hardware);


            robot.limeLight.pipeLineSwitch(1);
            telemetry.addData("Colore palla riconosciuto", (robot.limeLight.currentPipeLine == 1) ? "rosso"
                    : (robot.limeLight.currentPipeLine == 2) ? "Blu"
                    : "Giallo");
            telemetry.addData("Limelight", (robot.limeLight.isAvailable()) ? "attiva" : "non collegata");
            telemetry.update();
        }

    }
}
