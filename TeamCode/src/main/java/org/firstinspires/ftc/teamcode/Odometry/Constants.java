package org.firstinspires.ftc.teamcode.Odometry;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

import java.util.OptionalDouble;

/**
 * Configurazione di Pedro Pathing 3.
 * Ogni blocco si sostituisce per intero con il codice generato dal tuner corrispondente
 * (http://192.168.43.1:10158, scheda "Java"). Gli import servono anche al codice incollato.
 */
public class Constants {

    // ── 1. Mecanum Tuner ─────────────────────────────────────────────
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("lf");
        c.backLeftName.set("lb");
        c.frontRightName.set("rf");
        c.backRightName.set("rb");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
    });

    // ── 2. Pinpoint Tuner ────────────────────────────────────────────
    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(-4.035);   // era forwardPodY (pollici)
        c.yPodOffset.set(-2.264);   // era strafePodX (pollici)
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
    });

    // ── 3. Foresight Tuner ───────────────────────────────────────────
    // Sostituisci la riga qui sotto con il blocco generato dal tuner.
    public static ForesightConfig foresightConfig = null;

    public static Follower createFollower(HardwareMap hardwareMap) {
        if (foresightConfig == null) {
            throw new IllegalStateException(
                    "Manca il tuning: esegui il Foresight Tuner e incolla il risultato in Constants.java");
        }
        return new Follower(
                new PinpointLocalizer(hardwareMap, localizerConfig),
                new Mecanum(hardwareMap, drivetrainConfig),
                new Foresight(foresightConfig));
    }
}
