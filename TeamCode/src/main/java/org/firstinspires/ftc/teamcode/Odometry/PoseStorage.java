package org.firstinspires.ftc.teamcode.Odometry;

import android.content.Context;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.Locale;
// per saperlo precisamente si potrebbe usare un filtro di Kalman
public class PoseStorage {

    public static boolean valid = false;
    public static double  headingRad;      // radianti, convenzione Pedro
    public static double  x, y;            // pollici

    private static final String FILE_NAME   = "last_pose.txt";
    private static final long   MAX_AGE_MS  = 10 * 60 * 1000;   // dopo 10 min il file e' considerato vecchio

    /** Salva in memoria e su file. Chiamala a fine autonoma. */
    public static void save(Context ctx, double px, double py, double heading){
        x = px; y = py; headingRad = heading; valid = true;

        try (FileWriter w = new FileWriter(new File(ctx.getFilesDir(), FILE_NAME))){
            w.write(String.format(Locale.US, "%f %f %f %d",
                    px,py,heading, System.currentTimeMillis()));
        }catch(IOException ignored){
            //la variabile statica resta comunque valida
        }
    }
    /** Se in memoria non c'eì niente (app riavviata), prova a leggere il file. */
    public static void loadIfNeeded(Context ctx) {
        if (valid) return;

        File f = new File(ctx.getFilesDir(), FILE_NAME);
        if (!f.exists()) return;

        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String line = r.readLine();
            if (line == null) return;

            String[] p = line.trim().split("\\s+");
            long age = System.currentTimeMillis() - Long.parseLong(p[3]);
            if (age < 0 || age > MAX_AGE_MS) return;   // troppo vecchio (o orologio azzerato)

            x = Double.parseDouble(p[0]);
            y = Double.parseDouble(p[1]);
            headingRad = Double.parseDouble(p[2]);
            valid = true;
        } catch (Exception ignored) {
            // file rovinato: si ignora
        }
    }
}
