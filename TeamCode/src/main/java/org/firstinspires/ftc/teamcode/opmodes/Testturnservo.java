package org.firstinspires.ftc.teamcode.opmodes;

import static org.firstinspires.ftc.teamcode.Shoot.Allignshoot.SERVO_CENTER;//serve per l'avvio

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.general.Robot;

@TeleOp(name = "Testturnservo")
public class Testturnservo extends LinearOpMode {

    Robot robot;
    private long tempo;
    private long maxtime;

    @Override
    public void runOpMode() throws InterruptedException {

        try {
            robot = new Robot(hardwareMap,telemetry);
            telemetry.addLine("La vespa è in moto e pronta a partire!");
            telemetry.update();

        } catch (Exception a) {
            telemetry.addData("Errore durante l'inizializzazione: ", a.getMessage());
            telemetry.update();

            waitForStart();
            return; // Termina l'op mode
        }

        robot.hardware.turretservo.setPosition(SERVO_CENTER);

        waitForStart();



        while (opModeIsActive()) {
            robot.Update();

            tempo = System.currentTimeMillis();

            robot.align.turnservo(telemetry);
            robot.standardMvmnt.move(gamepad1, robot.hardware);
            telemetry.update();
            
            if(System.currentTimeMillis()-tempo>maxtime)
            {
                maxtime=(long) (System.currentTimeMillis()-time);
            }
            telemetry.addData("tempo loop", System.currentTimeMillis()-tempo);
            telemetry.addData("loop più lungo",maxtime);
        }
    }
}