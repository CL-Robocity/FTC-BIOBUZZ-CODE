package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Movmts.FieldCentricMvmnt;
import org.firstinspires.ftc.teamcode.RobotHardware.RobotHardware;

@TeleOp(name = "TeleOp Field Centric", group = "Drive")
public class TeleOpField extends LinearOpMode {

    @Override
    public void runOpMode() throws InterruptedException {
        RobotHardware robot = new RobotHardware();
        robot.init(hardwareMap, telemetry); // robot fermo!
        FieldCentricMvmnt drive = new FieldCentricMvmnt(robot, gamepad1);

        telemetry.addLine("Pronto");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {
            drive.move();

            telemetry.addData("Modalità", drive.getRiferimento());
            telemetry.addData("Heading", "%.1f", drive.getHeading());
            telemetry.addData("Target", "%.1f", drive.getHeadingTarget());
            telemetry.addData("Errore", "%.1f", drive.getHeadingErrore());
            telemetry.addData("Hold", drive.getHoldState());
            telemetry.addData("Stick dx", "%.2f", gamepad1.right_stick_x);
            telemetry.addData("Pinpoint", robot.pinpoint.getDeviceStatus());
            telemetry.update();
        }
    }
}