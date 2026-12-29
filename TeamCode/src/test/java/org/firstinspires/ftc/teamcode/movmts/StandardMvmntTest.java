package org.firstinspires.ftc.teamcode.movmts;

import static org.mockito.AdditionalMatchers.eq;
import static org.mockito.Mockito.*;

import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.general.Controller;
import org.firstinspires.ftc.teamcode.robot_hardware.Hardware;
import org.junit.Before;
import org.junit.Test;

public class StandardMvmntTest {
    private Hardware hw;
    private Controller ctrl;

    @Before
    public void setUp() {
        hw = mock(Hardware.class); // il costruttore vero non viene eseguito
        hw.lfD = mock(DcMotor.class);
        hw.lbD = mock(DcMotor.class);
        hw.rfD = mock(DcMotor.class);
        hw.rbD = mock(DcMotor.class);
        ctrl = mock(Controller.class);
    }

    private void verifica(double lf, double lb, double rf, double rb) {
        verify(hw.lfD).setPower(eq(lf, 1e-9));
        verify(hw.lbD).setPower(eq(lb, 1e-9));
        verify(hw.rfD).setPower(eq(rf, 1e-9));
        verify(hw.rbD).setPower(eq(rb, 1e-9));
    }

    @Test
    public void avantiAVelocitaNormale() {
        when(ctrl.forward()).thenReturn(-1.0); // stick in su = valore negativo
        new StandardMvmnt().move(ctrl, hw);
        verifica(0.7, 0.7, 0.7, 0.7);
    }

    @Test
    public void traslazioneLaterale() {
        when(ctrl.strafe()).thenReturn(1.0);
        new StandardMvmnt().move(ctrl, hw);
        verifica(0.7, -0.7, -0.7, 0.7);
    }

    @Test
    public void rotazione() {
        when(ctrl.turn()).thenReturn(1.0);
        new StandardMvmnt().move(ctrl, hw);
        verifica(0.7, 0.7, -0.7, -0.7);
    }

    @Test
    public void turbo() {
        when(ctrl.forward()).thenReturn(-1.0);
        when(ctrl.accel()).thenReturn(true);
        new StandardMvmnt().move(ctrl, hw);
        verifica(1, 1, 1, 1);
    }

    @Test
    public void frenoAlMassimo() {
        when(ctrl.forward()).thenReturn(-1.0);
        when(ctrl.breek()).thenReturn(1.0);
        new StandardMvmnt().move(ctrl, hw);
        verifica(0.1, 0.1, 0.1, 0.1);
    }

    @Test
    public void comandiCombinatiVengonoNormalizzati() {
        when(ctrl.forward()).thenReturn(-1.0);
        when(ctrl.strafe()).thenReturn(1.0);
        when(ctrl.turn()).thenReturn(1.0);
        new StandardMvmnt().move(ctrl, hw);
        verifica(0.7, 0.7 / 3, -0.7 / 3, 0.7 / 3);
    }
}
