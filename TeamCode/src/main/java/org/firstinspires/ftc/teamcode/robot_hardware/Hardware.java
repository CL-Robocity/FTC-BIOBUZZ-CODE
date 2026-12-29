package org.firstinspires.ftc.teamcode.robot_hardware;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

/**
 * Inizializza Pinpoint, motori di movimento, servo della torretta, flywheel e
 * intake, con direzioni e modalità di funzionamento.
 * <p>
 * Utilizzo:
 * new Hardware(hardwareMap, telemetry), con il robot fermo (calibrazione IMU).
 * Nomi nella configurazione: pinpoint, lf, lb, rf, rb, ts, rfm, lfm, intake.
 */

public class Hardware {

    // variabile motori di movimento
    public DcMotor lfD; // sinistro avanti
    public DcMotor lbD; // sinistro dietro
    public DcMotor rfD; // destro avanti
    public DcMotor rbD; // destro dietro
    public DcMotorEx rfm, lfm; // motore destro e sinisyto flywheel
    public DcMotor intake;
    public GoBildaPinpointDriver pinpoint;
    public Servo turretservo; //servomotore per torretta di prova


    public Hardware(HardwareMap hw, Telemetry telemetry) throws InterruptedException {

        // ================= PINPOINT =================
        pinpoint = hw.get(
                GoBildaPinpointDriver.class,
                "pinpoint"
        );

// Configurazione dead wheels goBILDA 4-Bar
        pinpoint.setEncoderResolution(
                GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD
        );

// Offset rispetto al centro geometrico del robot
        pinpoint.setOffsets(
                -102.5,
                -57.5,
                DistanceUnit.MM
        );

// Direzione iniziale degli encoder
        pinpoint.setEncoderDirections(
                GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.REVERSED
        );

// Il robot deve rimanere fermo durante questa operazione
        pinpoint.resetPosAndIMU();

// aspetta la fine della calibrazione IMU (robot fermo!)
        Thread.sleep(300);
        long t0 = System.currentTimeMillis();
        while (System.currentTimeMillis() - t0 < 3000) {
            pinpoint.update();
            if (pinpoint.getDeviceStatus() == GoBildaPinpointDriver.DeviceStatus.READY) break;
            Thread.sleep(10);
        }

        telemetry.addData("Pinpoint", pinpoint.getDeviceStatus());

        telemetry.addData("Pinpoint", "Configured");

        // riconoscimento motori di movimento
        lfD = hw.get(DcMotor.class, "lf");
        lbD = hw.get(DcMotor.class, "lb");
        rfD = hw.get(DcMotor.class, "rf");
        rbD = hw.get(DcMotor.class, "rb");


        // set direzione motori
        lfD.setDirection(DcMotor.Direction.REVERSE);
        lbD.setDirection(DcMotor.Direction.REVERSE);
        rfD.setDirection(DcMotor.Direction.FORWARD);
        rbD.setDirection(DcMotor.Direction.FORWARD);

        // set per runnare i motori
        lfD.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        lbD.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rbD.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rfD.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // set movimento a potenza 0
        lfD.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        lbD.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rfD.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rbD.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);


        // riconoscimento servomotori
        turretservo = hw.get(Servo.class, "ts");


        // flywheel
        rfm = hw.get(DcMotorEx.class, "rfm");
        lfm = hw.get(DcMotorEx.class, "lfm");

        lfm.setDirection(DcMotorEx.Direction.FORWARD);
        rfm.setDirection(DcMotorEx.Direction.REVERSE);

        lfm.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rfm.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        lfm.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rfm.setMode(DcMotor.RunMode.RUN_USING_ENCODER);


        // intake
        intake = hw.get(DcMotor.class, "intake");

        intake.setDirection(DcMotor.Direction.FORWARD);

        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

}