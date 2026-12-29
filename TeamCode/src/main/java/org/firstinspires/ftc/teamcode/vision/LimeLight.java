package org.firstinspires.ftc.teamcode.vision;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

/**
 * Comunica con lo script Python sulla Limelight: conteggio delle palline gialle e
 * di quelle della propria alleanza, più area e Y della pallina avversaria.
 * <p>
 * Utilizzo:
 * start(alleanza), poi impostaConteggio(gialle, proprie); update() a ogni ciclo
 * e i vari get...; stop() alla fine. Nome nella configurazione: limelight.
 */

public class LimeLight {

    /// ----------------------------------------* LIMELIGHT *----------------------------------------

    public enum Alliance {RED, BLUE}

    public static final int PIPELINE_ROSSA = 2;
    public static final int PIPELINE_BLU = 3;
    private int codiceAlleanza = 1;
    private static final long ETA_MASSIMA_MS = 100; // oltre questa durata la i dati sono vecchi

    /*
    // Servivano per calcolare la distanza della pallina, ma ora non ci serve più
    private final double ALTEZZA_CAMERA = 29;
    private final double ANGOLO_CAMERA = 21.2;
    private final double ALTEZZA_PALLINA = 0;
    private double tx = 0, ty = 0, ta = 0, distance = Double.NaN;*/

    private double idComando = 0;
    private double inizioGialle = 0;
    private double inizioProprie = 0;
    private boolean inAttesa = false;
    private boolean datiValidi = false;
    private int gialle = 0;
    private int proprie = 0;
    private boolean avversariaVisibile = false;
    private double area = 0;
    private double y = 0;
    private int fotogramma = 0;
    private double tempoCalcoloMs = 0;

    /// --------------------------------------------------------------------------------------------

    private final Limelight3A limelight;

    public LimeLight(HardwareMap hw) {
        limelight = hw.tryGet(Limelight3A.class, "limelight");
    }


    public void start(Alliance alliance) {
        if (limelight != null) {
            codiceAlleanza = alliance == Alliance.RED ? 1 : 2;
            limelight.setPollRateHz(100);
            limelight.start();

            limelight.pipelineSwitch(
                    alliance == Alliance.RED ? PIPELINE_ROSSA : PIPELINE_BLU
            );
        }
    }

    public void impostaConteggio(int nuoveGialle, int nuoveProprie) {
        // Un id sempre diverso, anche tra un OpMode e il successivo
        double nuovoId = System.currentTimeMillis() % 1000000 + 1;
        if (nuovoId == idComando) {
            nuovoId++;
        }
        idComando = nuovoId;
        inizioGialle = nuoveGialle;
        inizioProprie = nuoveProprie;
        inAttesa = true;
        inviaComando();
    }

    private void inviaComando() {
        if (limelight != null) {
            limelight.updatePythonInputs(new double[]{
                    idComando, inizioGialle, inizioProprie, 0, 0, 0, 0, 0});
        }
    }

    public void update() {
        datiValidi = false;
        avversariaVisibile = false;
        area = 0;
        y = 0;

        if (limelight != null) {
            LLResult risultato = limelight.getLatestResult();
            // Non si usa isValid(): i conteggi servono anche senza avversaria
            if (risultato != null && risultato.getStaleness() <= ETA_MASSIMA_MS) {
                double[] dati = risultato.getPythonOutput();
                // dati[6] conferma che sta girando lo script giusto
                if (dati != null && dati.length >= 8
                        && (int) dati[6] == codiceAlleanza) {
                    if (inAttesa && (long) dati[4] == (long) idComando) {
                        inAttesa = false;
                    }
                    datiValidi = true;
                    fotogramma = (int) dati[5];
                    tempoCalcoloMs = dati[7];
                    if (!inAttesa) {
                        gialle = (int) dati[0];
                        proprie = (int) dati[1];
                    }
                    avversariaVisibile = dati[3] > 0.5;
                    if (avversariaVisibile) {
                        area = risultato.getTa();
                        y = risultato.getTy();
                    }
                }
            }

            if (inAttesa) {
                inviaComando();
            }
        }
    }

    /**
     * false se la Limelight non risponde o i dati sono vecchi.
     */
    public boolean datiValidi() {
        return datiValidi;
    }

    /**
     * true quando la Limelight ha eseguito l'ultimo impostaConteggio().
     */
    public boolean conteggioImpostato() {
        return !inAttesa;
    }

    public int getGialle() {
        return gialle;
    }

    public int getProprie() {
        return proprie;
    }

    public int getTotale() {
        return gialle + proprie;
    }

    public boolean avversariaVisibile() {
        return avversariaVisibile;
    }

    /**
     * Area dell'avversaria in % dell'immagine; 0 se non visibile.
     */
    public double getArea() {
        return area;
    }

    /**
     * Y dell'avversaria in gradi; controllare prima avversariaVisibile().
     */
    public double getY() {
        return y;
    }

    public int getFotogramma() {
        return fotogramma;
    }

    public double getTempoCalcoloMs() {
        return tempoCalcoloMs;
    }

    public boolean isConnected() {
        return limelight != null && limelight.isConnected();
    }


    public void stop() {
        if (limelight != null) {
            limelight.stop();
        } else return;
    }


    /*

    // Vecchio codice funzionante, ma inutile e senza pipeline funzionanti

    public void pipeLineSwitch(int i) {
        if (limelight != null) {
            limelight.pipelineSwitch(i);
            currentPipeLine = i;
        } else return;
    }


    private double computeDistance(double tyDeg) {
        double angolo = Math.toRadians(ANGOLO_CAMERA - tyDeg);
        if (angolo <= 0.01) return distance = Double.NaN;
        return (ALTEZZA_CAMERA - ALTEZZA_PALLINA) / Math.tan(angolo);
    }


    public void update() {
        if (limelight != null) {
            LLResult result = limelight.getLatestResult();
            valid = result != null && result.isValid();

            if (valid) {
                tx = result.getTx();
                ty = result.getTy();
                ta = result.getTa();
                distance = computeDistance(ty);
            } else {
                distance = Double.NaN;
                tx = 0;
                ty = 0;
                ta = 0;
            }
        }
    }


    /// true se la Limelight esiste nella config e risponde
    public boolean isConnected() {
        return limelight != null && limelight.isConnected();
    }

    /// true se sta ricevendo risultati (anche senza bersaglio)
    public boolean isRunning() {
        return limelight != null && limelight.isRunning();
    }

    /// true se vede un bersaglio valido (il tuo vecchio isAvailable)
    public boolean hasTarget() {
        return valid && !Double.isNaN(distance);
    }

    public double getTx() {
        return tx;
    }

    public double getTy() {
        return ty;
    }

    public double getTa() {
        return ta;
    }

    public double getDistance() {
        return distance;
    }*/

}