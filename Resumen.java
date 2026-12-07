import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.util.stream.*;

/**
 * Resume varias corridas: lee el archivo metrics.json de cada carpeta de resultados que empiece con el prefijo, y calcula
 * media, desviación estándar (muestral), mínimo y máximo de exactitud y macro-F1.
 * Uso:  java Resumen.java [carpeta=resultados] [prefijo=e14_s]
 */
public class Resumen {

    static double numero(String json, String clave) {
        Matcher m = Pattern.compile("\"" + clave + "\"\\s*:\\s*(-?[0-9.]+(?:[eE][-+]?\\d+)?)").matcher(json);
        if (!m.find()) throw new IllegalStateException("Falta '" + clave + "'");
        return Double.parseDouble(m.group(1));
    }

    static double media(double[] v) { return Arrays.stream(v).average().orElse(Double.NaN); }

    static double desv(double[] v) {
        if (v.length < 2) return Double.NaN;
        double m = media(v), s = 0;
        for (double x : v) s += (x - m) * (x - m);
        return Math.sqrt(s / (v.length - 1));
    }

    static String fila(String nombre, double[] v) {
        return String.format(Locale.US, "%-12s media %.4f | desv %.4f | min %.4f | max %.4f",
                nombre, media(v), desv(v), Arrays.stream(v).min().orElse(Double.NaN), Arrays.stream(v).max().orElse(Double.NaN));
    }

    public static void main(String[] args) throws IOException {
        Path raiz = Paths.get(args.length > 0 ? args[0] : "resultados");
        String prefijo = args.length > 1 ? args[1] : "e14_s";
        List<Path> dirs;
        try (Stream<Path> s = Files.list(raiz)) {
            dirs = s.filter(p -> Files.isDirectory(p) && p.getFileName().toString().startsWith(prefijo)
                            && Files.exists(p.resolve("metrics.json")))
                    .sorted(Comparator.comparing(p -> p.getFileName().toString())).collect(Collectors.toList());
        }
        if (dirs.isEmpty()) { System.out.println("No hay corridas en " + raiz + " con prefijo '" + prefijo + "'."); return; }

        List<double[]> filas = new ArrayList<>();
        Map<String, List<Double>> f1PorClase = new TreeMap<>();
        StringBuilder csv = new StringBuilder("corrida,semilla,exactitud,macro_f1,perdida,epoca\n");
        for (Path d : dirs) {
            String json = Files.readString(d.resolve("metrics.json"), StandardCharsets.UTF_8);
            double[] r = { numero(json, "semilla"), numero(json, "exactitud"), numero(json, "macro_f1"),
                    numero(json, "perdida"), numero(json, "epoca_seleccionada") };
            filas.add(r);
            csv.append(String.format(Locale.US, "%s,%.0f,%.6f,%.6f,%.6f,%.0f%n", d.getFileName(), r[0], r[1], r[2], r[3], r[4]));
            Matcher m = Pattern.compile("\"etiqueta\"\\s*:\\s*\"([^\"]+)\"[^}]*?\"f1\"\\s*:\\s*([0-9.]+)").matcher(json);
            while (m.find()) f1PorClase.computeIfAbsent(m.group(1), k -> new ArrayList<>()).add(Double.parseDouble(m.group(2)));
        }
        int n = filas.size();
        double[] exa = new double[n], mf1 = new double[n], per = new double[n], ep = new double[n];
        for (int i = 0; i < n; i++) { exa[i] = filas.get(i)[1]; mf1[i] = filas.get(i)[2]; per[i] = filas.get(i)[3]; ep[i] = filas.get(i)[4]; }

        System.out.println("Corridas leidas: " + n + "  (" + raiz + "\\" + prefijo + "*)");
        System.out.println(fila("exactitud", exa));
        System.out.println(fila("macro-F1", mf1));
        System.out.println(fila("perdida", per));
        System.out.println(String.format(Locale.US, "epoca elegida: media %.1f (min %.0f, max %.0f)", media(ep),
                Arrays.stream(ep).min().getAsDouble(), Arrays.stream(ep).max().getAsDouble()));
        System.out.println("\nF1 por clase (media +/- desv):");
        for (Map.Entry<String, List<Double>> e : f1PorClase.entrySet()) {
            double[] v = e.getValue().stream().mapToDouble(Double::doubleValue).toArray();
            System.out.println(String.format(Locale.US, "  %-16s %.4f +/- %.4f", e.getKey(), media(v), desv(v)));
        }
        Path salida = raiz.resolve("resumen_" + prefijo.replaceAll("_$", "") + ".csv");
        Files.writeString(salida, csv.toString(), StandardCharsets.UTF_8);
        System.out.println("\nDetalle por corrida guardado en " + salida);
    }
}
