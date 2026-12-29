package org.firstinspires.ftc.teamcode.mechanism.outtake;

import static org.junit.Assert.*;

import org.junit.Test;

public class BalisticaPolinomioTest {

    // Valori calcolati dal polinomio attuale: segnalano modifiche involontarie,
    // non dimostrano che il tiro sia fisicamente giusto
    @Test
    public void valoriDiRiferimento() {
        assertEquals(70.763256603, BalisticaPolinomio.eval(0, 0), 1e-6);
        assertEquals(49.197981385, BalisticaPolinomio.eval(1, 1), 1e-6);
        assertEquals(48.136020175, BalisticaPolinomio.eval(-1, 0.5), 1e-6);
        assertEquals(85.216421830, BalisticaPolinomio.eval(0.35, -0.35), 1e-6);
    }

    @Test
    public void fuoriDominioRestituisceNaN() {
        assertTrue(Double.isNaN(BalisticaPolinomio.eval(1.81, 0)));
        assertTrue(Double.isNaN(BalisticaPolinomio.eval(0, -1.81)));
        assertTrue(Double.isNaN(BalisticaPolinomio.eval(Double.NaN, 0)));
    }

    @Test
    public void bordiInclusi() {
        assertFalse(Double.isNaN(BalisticaPolinomio.eval(1.8, 1.8)));
        assertFalse(Double.isNaN(BalisticaPolinomio.eval(-1.8, -1.8)));
    }
}
