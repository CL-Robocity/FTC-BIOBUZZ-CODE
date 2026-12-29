package org.firstinspires.ftc.teamcode.general;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.junit.Before;
import org.junit.Test;

public class ControllerTest {
    private Gamepad driver;
    private Controller ctrl;

    @Before
    public void setUp() {
        driver = mock(Gamepad.class);
        ctrl = new Controller(driver, mock(Gamepad.class));
    }

    @Test
    public void deadzoneAzzeraIlDrift() {
        driver.left_stick_x = 0.04f;
        ctrl.update();
        assertEquals(0.0, ctrl.strafe(), 1e-6);
    }

    @Test
    public void curvaMantieneIlSegno() {
        driver.left_stick_x = -0.5f;
        ctrl.update();
        assertEquals(-Math.pow(0.5, 1.5), ctrl.strafe(), 1e-6);
    }

    @Test
    public void mappaDefaultIgnoraTurboEFreno() {
        driver.left_bumper = true;
        driver.left_trigger = 1f;
        ctrl.update();
        assertFalse(ctrl.accel());
        assertEquals(0.0, ctrl.breek(), 1e-6);
    }

    @Test
    public void mappaSingleDriverLeggeTurboEFreno() {
        ctrl.setMapping(Controller.Mapping.SINGLEDRIVER);
        driver.left_bumper = true;
        driver.left_trigger = 1f;
        ctrl.update();
        assertTrue(ctrl.accel());
        assertEquals(1.0, ctrl.breek(), 1e-6);
    }
}
