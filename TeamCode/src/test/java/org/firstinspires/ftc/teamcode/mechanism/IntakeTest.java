package org.firstinspires.ftc.teamcode.mechanism;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.robot_hardware.Hardware;
import org.firstinspires.ftc.teamcode.vision.LimeLight;
import org.junit.Before;
import org.junit.Test;

public class IntakeTest {
    private Hardware hw;
    private LimeLight ll;
    private Intake intake;

    @Before
    public void setUp() {
        hw = mock(Hardware.class);
        hw.intake = mock(DcMotor.class);
        ll = mock(LimeLight.class);
        intake = new Intake(hw, ll);
    }

    private void pallina(double area, double y) {
        when(ll.getArea()).thenReturn(area);
        when(ll.getY()).thenReturn(y);
    }

    @Test
    public void reverseHaLaPrecedenza() {
        pallina(20, -20);
        intake.intakeControl(false, true, true);
        verify(hw.intake).setPower(-1.0);
        assertFalse(Intake.holding);
    }

    @Test
    public void spentoSeRunFalso() {
        intake.intakeControl(false, false, true);
        verify(hw.intake).setPower(0.0);
    }

    @Test
    public void siFermaSullaSoglia() {
        pallina(8.0, -7.0);
        intake.intakeControl(true, false, true);
        verify(hw.intake).setPower(0.0);
        assertTrue(Intake.holding);
    }

    @Test
    public void giraConPallinaLontana() {
        pallina(3.0, -10);
        intake.intakeControl(true, false, true);
        verify(hw.intake).setPower(1.0);
    }

    @Test
    public void senzaAutoStopIgnoraLaPallina() {
        pallina(20, -20);
        intake.intakeControl(true, false, false);
        verify(hw.intake).setPower(1.0);
    }
}
