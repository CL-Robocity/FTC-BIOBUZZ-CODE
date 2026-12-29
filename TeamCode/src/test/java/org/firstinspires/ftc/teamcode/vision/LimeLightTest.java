package org.firstinspires.ftc.teamcode.vision;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

public class LimeLightTest {
    private Limelight3A camera;
    private LLResult risultato;
    private LimeLight ll;

    @Before
    public void setUp() {
        HardwareMap hw = mock(HardwareMap.class);
        camera = mock(Limelight3A.class);
        risultato = mock(LLResult.class);
        when(hw.tryGet(Limelight3A.class, "limelight")).thenReturn(camera);
        when(camera.getLatestResult()).thenReturn(risultato);
        ll = new LimeLight(hw);
        ll.start(LimeLight.Alliance.RED);
    }

    // dati: gialle, proprie, -, visibile, id comando, fotogramma, alleanza, ms
    private void arriva(long eta, double visibile, double id, double alleanza) {
        when(risultato.getStaleness()).thenReturn(eta);
        when(risultato.getPythonOutput()).thenReturn(
                new double[]{2, 3, 0, visibile, id, 10, alleanza, 5});
        when(risultato.getTa()).thenReturn(9.0);
        when(risultato.getTy()).thenReturn(-8.0);
        ll.update();
    }

    @Test
    public void leggeDatiValidi() {
        arriva(20, 1, 0, 1);
        assertTrue(ll.datiValidi());
        assertEquals(5, ll.getTotale());
        assertEquals(9.0, ll.getArea(), 1e-9);
        assertEquals(-8.0, ll.getY(), 1e-9);
    }

    @Test
    public void scartaDatiVecchi() {
        arriva(101, 1, 0, 1);
        assertFalse(ll.datiValidi());
        assertEquals(0, ll.getArea(), 1e-9);
    }

    @Test
    public void scartaDatiDellAltraAlleanza() {
        arriva(20, 1, 0, 2);
        assertFalse(ll.datiValidi());
    }

    @Test
    public void senzaAvversariaAreaZero() {
        arriva(20, 0, 0, 1);
        assertFalse(ll.avversariaVisibile());
        assertEquals(0, ll.getArea(), 1e-9);
    }

    @Test
    public void conteggioConfermatoSoloConLIdGiusto() {
        ll.impostaConteggio(0, 0);
        ArgumentCaptor<double[]> comando = ArgumentCaptor.forClass(double[].class);
        verify(camera).updatePythonInputs(comando.capture());
        double id = comando.getValue()[0];

        arriva(20, 0, id + 1, 1);
        assertFalse(ll.conteggioImpostato());
        arriva(20, 0, id, 1);
        assertTrue(ll.conteggioImpostato());
    }
}
