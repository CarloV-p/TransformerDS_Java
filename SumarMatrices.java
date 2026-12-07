import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

/**
 * Suma las matrices de confusion de todas las corridas de un prefijo y muestra donde se equivoca el modelo.
 * Uso:  java SumarMatrices.java [carpeta=resultados] [prefijo=ajustado_s]
 * Lee el confusion_matrix.csv de cada carpeta que empiece con el prefijo (modo simple: fila = clase real, columna = clase predicha).
 * Guarda <carpeta>/matriz_suma_<prefijo>.csv
 */
public class SumarMatrices {
    public static void main(String[] a) throws Exception {
        Path raiz = Paths.get(a.length > 0 ? a[0] : "resultados");
        String prefijo = a.length > 1 ? a[1] : "ajustado_s";
        List<Path> archivos;
        try (Stream<Path> s = Files.list(raiz)) {
            archivos = s.filter(p -> Files.isDirectory(p) && p.getFileName().toString().startsWith(prefijo)
                    && Files.exists(p.resolve("confusion_matrix.csv"))).sorted().map(p -> p.resolve("confusion_matrix.csv")).collect(Collectors.toList());
        }
        if (archivos.isEmpty()) { System.out.println("No hay matrices en " + raiz + " con prefijo '" + prefijo + "'."); return; }

        String[] clases = null;
        int[][] suma = null;
        for (Path f : archivos) {
            List<String> l = Files.readAllLines(f, StandardCharsets.UTF_8);
            String[] cab = l.get(0).replace("\uFEFF", "").split(",");
            int n = cab.length - 1;
            if (clases == null) { clases = Arrays.copyOfRange(cab, 1, cab.length); suma = new int[n][n]; }
            for (int i = 0; i < n; i++) {
                String[] c = l.get(i + 1).split(",");
                for (int j = 0; j < n; j++) suma[i][j] += Integer.parseInt(c[j + 1].trim());
            }
        }
        final int[][] m = suma;   // copia final para poder usarla dentro de la expresion lambda
        int n = clases.length;
        long total = 0, aciertos = 0;
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) { total += suma[i][j]; if (i == j) aciertos += suma[i][j]; }

        System.out.println("Matrices sumadas: " + archivos.size() + " | predicciones totales: " + total
                + String.format(Locale.US, " | exactitud global %.4f", (double) aciertos / total));
        System.out.println("\nRecall por clase (aciertos / casos reales) y a donde van sus errores:");
        for (int i = 0; i < n; i++) {
            long sop = 0;
            for (int j = 0; j < n; j++) sop += suma[i][j];
            StringBuilder err = new StringBuilder();
            for (int j = 0; j < n; j++) if (j != i && suma[i][j] > 0) err.append(String.format(Locale.US, " %s %.1f%%;", clases[j], 100.0 * suma[i][j] / sop));
            System.out.println(String.format(Locale.US, "  %-16s recall %.3f |%s", clases[i], (double) suma[i][i] / sop, err));
        }
        List<String> pares = new ArrayList<>();
        List<int[]> idx = new ArrayList<>();
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (i != j && suma[i][j] > 0) idx.add(new int[]{i, j});
        idx.sort((x, y) -> m[y[0]][y[1]] - m[x[0]][x[1]]);
        System.out.println("\nConfusiones mas frecuentes (real -> predicha):");
        for (int k = 0; k < Math.min(6, idx.size()); k++) {
            int[] p = idx.get(k);
            System.out.println(String.format(Locale.US, "  %-16s -> %-16s %4d veces (%.1f%% de los casos de esa clase)", clases[p[0]], clases[p[1]], suma[p[0]][p[1]],
                    100.0 * suma[p[0]][p[1]] / Arrays.stream(suma[p[0]]).sum()));
        }
        StringBuilder csv = new StringBuilder("real_vs_predicha," + String.join(",", clases) + "\n");
        for (int i = 0; i < n; i++) {
            csv.append(clases[i]);
            for (int j = 0; j < n; j++) csv.append(',').append(suma[i][j]);
            csv.append('\n');
        }
        Path salida = raiz.resolve("matriz_suma_" + prefijo + ".csv");
        Files.writeString(salida, csv.toString(), StandardCharsets.UTF_8);
        System.out.println("\nMatriz sumada guardada en " + salida);
    }
}
