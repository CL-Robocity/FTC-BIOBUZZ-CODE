package org.firstinspires.ftc.teamcode.mechanism.outtake;

import static org.junit.Assert.assertEquals;
import static org.mockito.AdditionalMatchers.eq;
import static org.mockito.Mockito.*;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.robot_hardware.Hardware;
import org.junit.Before;
import org.junit.Test;

public class AllignshootTest {
    private Hardware hw;
    private Allignshoot align;

    @Before
    public void setUp() {
        hw = mock(Hardware.class);
        hw.turretservo = mock(Servo.class);
        hw.pinpoint = mock(GoBildaPinpointDriver.class);
        align = new Allignshoot(hw);
    }

    // posizione attesa con SERVO_CENTER 0.5, GEAR_RATIO 0.625, SERVO_RANGE_DEG 300
    private double pos(double gradi) {
        return 0.5 + gradi * 0.625 / 300;
    }

    @Test
    public void sceglieLAngoloEquivalentePiuVicino() {
        assertEquals(190, align.closestEquivalent(-170, 170), 1e-9);
        assertEquals(-60, align.closestEquivalent(300, 0), 1e-9);
    }

    @Test
    public void puntaA90Gradi() {
        align.punta(90);
        verify(hw.turretservo).setPosition(eq(pos(90), 1e-9));
    }

    @Test
    public void oltreIlLimiteFaIlGiroDallAltraParte() {
        align.punta(170);
        align.punta(-170); // diventa 190
        verify(hw.turretservo).setPosition(eq(pos(190), 1e-9));
        align.punta(-120); // 240 supera 230, quindi torna a -120
        verify(hw.turretservo).setPosition(eq(pos(-120), 1e-9));
    }

    @Test
    public void turnservoCompensaLaRotazioneDelRobot() {
        when(hw.pinpoint.getPosition()).thenReturn(
                new Pose2D(DistanceUnit.MM, 0, 0, AngleUnit.DEGREES, 90));
        align.turnservo(mock(Telemetry.class));
        verify(hw.turretservo).setPosition(eq(pos(-90), 1e-9));
    }
}
