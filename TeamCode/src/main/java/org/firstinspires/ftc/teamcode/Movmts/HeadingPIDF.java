package org.firstinspires.ftc.teamcode.Movmts;
import androidx.annotation.RequiresPermission;

import com.qualcomm.robotcore.util.ReadWriteFile;

import org.firstinspires.ftc.robotcore.internal.system.AppUtil;

import java.io.File;

/** Controllo dell'angolo del robot. Angoli in gradi, positivi in senso antiorario */
public class HeadingPIDF{
    // ------------------DA TARARE-------------------
    public static double kP = 0.015;   // potenza per grado di errore
    public static double kI = 0.0;     // lascia 0 se non resta un errore fisso
    public static double kD = 0.0015;  // frena in base alla velocità (gradi/s)
    public static double kF = 0.06;    // potenza minima per vincere l'attrito

    public static double MAX_POWER  = 0.5;
    public static double TOLLERANZA = 0.7;   // gradi
    public static double SNAP_GRADI = 3.0;   // distanza da 0/90/180/270 per agganciarsi
    public static double T_ARRESTO  = 0.10;  // s: quanto il robot "scivola" dopo il rilascio

    private double target, heading, integrale, velocita, dt;
    private long lastTime = 0;

    public HeadingPIDF() {carica(); }

    // ---- valori salvati sul Control Hub dall'autp-taratura ---------
    private static File file() {
        return AppUtil.getInstance().getSettingsFile("heading_pidf.txt");
    }

    public static void salva(){
        ReadWriteFile.writeFile(file(), kP + "," + kI + "," + kD + "," + kF + "," + T_ARRESTO);
    }

    public static void carica (){
        if (!file().exists()) return;
        String[] v = ReadWriteFile.readFile(file()).trim().split(",");
        if (v.length != 5) return;
        kP = Double.parseDouble(v[0]);
        kI = Double.parseDouble(v[1]);
        kD = Double.parseDouble(v[2]);
        kF = Double.parseDouble(v[3]);
        T_ARRESTO = Double.parseDouble(v[4]);
    }

    public static void cancella(){
        file().delete();
    }

    /** Imposta direttamente l'angolo da raggiungere (usato dall'auto-taratura). */
    public void vaiA(double gradi){
        target = wrap(gradi);
        integrale = 0;
    }
    /** Da chiamare una volta per ciclo, prima di tutto il resto. */
    public void update(double nuovoHeading){
        long now = System.nanoTime();
        //primo ciclo, o classe non usata da un po':riparte dall'angolo attuale
        if (lastTime == 0 || now - lastTime > 500_000_000L) {
            target = nuovoHeading;
            velocita = 0;
            dt = 0;
        } else {
            dt = Math.max((now - lastTime) / 1e9, 0.001);
            double v = wrap(nuovoHeading - heading) / dt;
            velocita = 0.6 * v + 0.4 * velocita; // filtro leggero
        }
        heading = nuovoHeading;
        lastTime = now;
    }

    /** Da chiamare quando il driver lascia lo stick di rotazione. */
    public void blocca() {
        // punta dove il robot si fermerebbe, così non torna indietro
        double previsto = heading + velocita * T_ARRESTO;
        double multiplo = Math.round(previsto / 90.0) * 90.0;
        target = Math.abs(previsto - multiplo) <= SNAP_GRADI ? multiplo : previsto;
        target = wrap(target);
        integrale = 0;
    }

    /** Potenza di rotazione, con lo stesso segno dello stick destro (+ = orario). */
    public double correzione() {
        double errore = getErrore();

        if (Math.abs(errore) <= TOLLERANZA) {
            integrale = 0;
            return 0; // i motori sono in BRAKE
        }

        if (Math.abs(errore) < 10) integrale += errore * Math.min(dt, 0.05);
        else integrale = 0;

        double out = kP * errore
                + kI * integrale
                - kD * velocita
                + kF * Math.signum(errore);

        out = Math.max(-MAX_POWER, Math.min(MAX_POWER, out));
        return -out;
    }

    public boolean isFermo() {
        return Math.abs(getErrore()) <= TOLLERANZA && Math.abs(velocita) < 8;
    }

    public void reset() { lastTime = 0; integrale = 0; }

    public double getErrore() { return wrap(target - heading); }
    public double getTarget() { return target; }

    public static double wrap(double gradi) {
        while (gradi > 180)   gradi -= 360;
        while (gradi <= -180) gradi += 360;
        return gradi;
    }

}