
package org.firstinspires.ftc.teamcode;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ReadWriteFile;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.internal.system.AppUtil;
import org.firstinspires.ftc.teamcode.Movmts.FieldCentricMvmnt;
import org.firstinspires.ftc.teamcode.Movmts.HeadingPIDF;
import org.firstinspires.ftc.teamcode.Movmts.StandardMvmnt;
import org.firstinspires.ftc.teamcode.Odometry.ActionHandler;
import org.firstinspires.ftc.teamcode.Odometry.AutonomaConfig;
import org.firstinspires.ftc.teamcode.Odometry.Constants;
import org.firstinspires.ftc.teamcode.Odometry.JsonLoader;
import org.firstinspires.ftc.teamcode.Odometry.motion.MotionUtils;
import org.firstinspires.ftc.teamcode.RobotHardware.RobotHardware;

import java.util.logging.Handler;

/**
 * Diagnostica: il robot SI MUOVE. B = stop.
 * BASE (default): serve circa 1,5 x 1,5 m libero.
 * PERCORSO (premi Y in init): esegue test.json, robot nella posa di partenza, sul campo.
 */

@Autonomous(name = "Robot Doctor", group = "Test")
public class RobotDoctor extends LinearOpMode{
    private final RobotHardware robot = new RobotHardware();
    private final StringBuilder referto = new StringBuilder();
    private int errori = 0;
    private boolean percorso = false;
    private AutonomaConfig config;

    @Override
    public void runOpMode() throws InterruptedException{
        // 1) dispositivi presenti in configurazione
        for(String nome: new String[]{"lf", "lb", "rf", "rb"})
            esito("Config"+ nome, hardwareMap.tryGet(DcMotor.class , nome) != null, "");
        esito("Config pinpoint",
                hardwareMap.tryGet(GoBildaPinpointDriver.class, "pinpoint")!= null, "");

        if(errori == 0) robot.init(HardwareMap,telemetry);
        controllaJson();
    }


    //------------test.json----------
    private void controllaJson(){
        try{
            config = JsonLoader.load(hardwareMap.appContext, "test.json");
            esito("JSON partenza", config.start != null,"");
            esito("JSON unita'", "cm".equalsIgnoreCase(config.units), "units = " + config.units);
        }
    }
    private void esito(String nome, boolean ok, String dettaglio){
        if(!ok) errori++;
        referto.append(ok ? "OK         " : "ERRORE    ").append(nome)
                .append("  ").append(dettaglio).append('\n');
        telemetry.addLine(referto.toString());
        telemetry.update();
    }
}
