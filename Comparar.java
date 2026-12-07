import java.nio.file.*;
import java.util.*;

/**
 * Comparacion PAREADA por semilla entre dos corridas ya resumidas por Resumen.java.
 * Uso:  java Comparar.java resultados/resumen_semilla.csv resultados/resumen_ajustado_s.csv
 * (primero la base, despues la nueva). Usa solo las semillas que aparecen en ambos archivos.
 */
public class Comparar {
    static final double[] T95 = {0, 12.706, 4.303, 3.182, 2.776, 2.571, 2.447, 2.365, 2.306, 2.262, 2.228, 2.201, 2.179, 2.160,
            2.145, 2.131, 2.120, 2.110, 2.101, 2.093, 2.086, 2.080, 2.074, 2.069, 2.064, 2.060, 2.056, 2.052, 2.048, 2.045};

    static Map<Integer, double[]> leer(String ruta) throws Exception {
        Map<Integer, double[]> m = new TreeMap<>();
        List<String> l = Files.readAllLines(Paths.get(ruta));
        for (int i = 1; i < l.size(); i++) {
            if (l.get(i).isBlank()) continue;
            String[] f = l.get(i).split(",");
            m.put((int) Double.parseDouble(f[1]), new double[]{Double.parseDouble(f[2]), Double.parseDouble(f[3])});
        }
        return m;
    }

    static void analizar(String nombre, double[] d) {
        int n = d.length;
        double media = Arrays.stream(d).average().orElse(0), s = 0;
        for (double x : d) s += (x - media) * (x - media);
        double sd = Math.sqrt(s / (n - 1)), ee = sd / Math.sqrt(n);
        double t = n - 1 < T95.length ? T95[n - 1] : 1.96;
        long mejora = Arrays.stream(d).filter(x -> x > 0).count(), empata = Arrays.stream(d).filter(x -> x == 0).count();
        System.out.println(String.format(Locale.US, "%-10s diferencia media %+.4f | desv %.4f | IC95 [%+.4f, %+.4f] | mejora en %d, empata %d, empeora %d de %d",
                nombre, media, sd, media - t * ee, media + t * ee, mejora, empata, n - mejora - empata, n));
    }

    public static void main(String[] a) throws Exception {
        Map<Integer, double[]> base = leer(a[0]), nueva = leer(a[1]);
        List<Integer> comunes = new ArrayList<>(base.keySet());
        comunes.retainAll(nueva.keySet());
        if (comunes.size() < 2) { System.out.println("Hace falta al menos 2 semillas en comun."); return; }
        double[] dEx = new double[comunes.size()], dF1 = new double[comunes.size()];
        for (int i = 0; i < comunes.size(); i++) {
            dEx[i] = nueva.get(comunes.get(i))[0] - base.get(comunes.get(i))[0];
            dF1[i] = nueva.get(comunes.get(i))[1] - base.get(comunes.get(i))[1];
        }
        System.out.println("Comparacion pareada (nueva - base) sobre " + comunes.size() + " semillas en comun:");
        analizar("exactitud", dEx);
        analizar("macro-F1", dF1);
        System.out.println("\nSi el IC95 de la diferencia incluye 0, la mejora no se distingue del ruido.");
    }
}
