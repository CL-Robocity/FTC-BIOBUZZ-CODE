package org.firstinspires.ftc.teamcode.mechanism.outtake;

import static org.mockito.Mockito.*;

import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.robot_hardware.Hardware;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class FlywheelTest {
    private Hardware hw;
    private Flywheel flywheel;
    private double kfOriginale;

    @Before
    public void setUp() {
        kfOriginale = Flywheel.kf;
        hw = mock(Hardware.class);
        hw.lfm = mock(DcMotorEx.class);
        hw.rfm = mock(DcMotorEx.class);
        flywheel = new Flywheel(hw);
    }

    @After
    public void ripristina() {
        Flywheel.kf = kfOriginale; // è static: non deve influenzare gli altri test
    }

    @Test
    public void accesoImpostaEntrambiIMotori() {
        flywheel.flyControl(true, 2700);
        verify(hw.lfm).setVelocity(2700.0);
        verify(hw.rfm).setVelocity(2700.0);
    }

    @Test
    public void spentoVaAZero() {
        flywheel.flyControl(false, 2700);
        verify(hw.lfm).setVelocity(0.0);
        verify(hw.rfm).setVelocity(0.0);
    }

    @Test
    public void pidfInviatoSoloQuandoCambia() {
        flywheel.flyControl(true, 2700);
        flywheel.flyControl(true, 2700);
        verify(hw.lfm, times(1)).setVelocityPIDFCoefficients(
                Flywheel.kp, Flywheel.ki, Flywheel.kd, Flywheel.kf);

        Flywheel.kf = kfOriginale + 1;
        flywheel.flyControl(true, 2700);
        verify(hw.lfm).setVelocityPIDFCoefficients(
                Flywheel.kp, Flywheel.ki, Flywheel.kd, kfOriginale + 1);
    }
}
