package org.firstinspires.ftc.teamcode.mechanism.outtake;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.robot_hardware.Hardware;
import org.junit.Before;
import org.junit.Test;

public class MiraTest {
    private Hardware hw;
    private Mira mira;

    @Before
    public void setUp() {
        hw = mock(Hardware.class);
        hw.pinpoint = mock(GoBildaPinpointDriver.class);
        mira = new Mira(hw);
    }

    private void robotIn(double x, double y, double heading) {
        when(hw.pinpoint.getPosition()).thenReturn(
                new Pose2D(DistanceUnit.METER, x, y, AngleUnit.DEGREES, heading));
        mira.update();
    }

    // Valgono con BERSAGLIO = (0.35, -0.35): se lo cambi, aggiorna questi numeri
    @Test
    public void distanzaEDirezioneDalCentro() {
        robotIn(0, 0, 0);
        assertEquals(Math.hypot(0.35, 0.35), mira.distanza, 1e-6);
        assertEquals(-45, mira.direzione, 1e-6);
    }

    @Test
    public void direzioneRelativaAlRobot() {
        robotIn(0, 0, 90);
        assertEquals(-135, mira.direzione, 1e-6);
    }

    @Test
    public void angoloNaNFuoriDalCampo() {
        robotIn(2.0, 0, 0);
        assertTrue(Double.isNaN(mira.angolo));
    }
}
