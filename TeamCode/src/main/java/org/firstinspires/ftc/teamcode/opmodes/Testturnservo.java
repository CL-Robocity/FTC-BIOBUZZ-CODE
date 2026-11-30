package org.firstinspires.ftc.teamcode.opmodes;

import static org.firstinspires.ftc.teamcode.Shoot.Allignshoot.SERVO_CENTER;//serve per l'avvio

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.RobotHardware.RobotHardware;
import org.firstinspires.ftc.teamcode.Shoot.Allignshoot;
import org.firstinspires.ftc.teamcode.Movmts.StandardMvmnt;

import java.util.Date;

@TeleOp(name = "Testturnservo")
public class Testturnservo extends LinearOpMode {

    RobotHardware robot = new RobotHardware();
    StandardMvmnt move;                              // solo dichiarato
    private long tempo;
    private long maxtime;

    @Override
    public void runOpMode() throws InterruptedException {

        robot.init(hardwareMap, telemetry);
        telemetry.update();

        move = new StandardMvmnt(robot, gamepad1);   //  gamepad1
        Allignshoot align = new Allignshoot(robot);

        robot.turretservo.setPosition(SERVO_CENTER);

        waitForStart();



        while (opModeIsActive()) {

            tempo = System.currentTimeMillis();


            robot.pinpoint.update();
            move.move();
            align.turnservo(telemetry);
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