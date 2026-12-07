import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Barrido de hiperparametros usando SOLO entrenar (train + valid). Nunca abre test.
 * Para cada combinacion (tasa, lote, epocas) y cada semilla ejecuta:
 *     java -jar transformer-ds.jar entrenar --tasa T --lote L --epocas E --semilla S --ds alumno --salida DIR
 * y lee DIR/historial_validacion.csv. Aplica la misma regla que el motor: la epoca elegida es la de
 * mayor macro-F1 de validacion, y en empate la de menor perdida de validacion.
 *
 * Uso (desde la carpeta que contiene transformer-ds.jar):
 *     java Barrido.java [numSemillas=8] [semillaBase=100]
 * Se puede interrumpir y volver a ejecutar: las corridas ya hechas se reutilizan.
 */
public class Barrido {

    // Edita estas listas si quieres probar otros valores.
    static final double[] TASAS = {0.0005, 0.0015, 0.003};
    static final int[] LOTES = {8, 16, 32};
    static final int[] EPOCAS = {8, 14, 20};

    record Mejor(int epoca, double macroF1, double exactitud, double perdida) { }

    record Config(double tasa, int lote, int epocas) {
        String nombre() { return String.format(Locale.US, "tasa%s_lote%d_ep%d", plano(tasa), lote, epocas); }
    }

    public static void main(String[] args) throws Exception {
        int nSemillas = args.length > 0 ? Integer.parseInt(args[0]) : 8;
        int semillaBase = args.length > 1 ? Integer.parseInt(args[1]) : 100;
        String jar = "transformer-ds.jar";
        if (!Files.exists(Paths.get(jar))) {
            System.out.println("No encuentro " + jar + " en " + Paths.get("").toAbsolutePath());
            return;
        }
        String java = ProcessHandle.current().info().command().orElse("java");
        Path raiz = Paths.get("resultados", "barrido");
        Files.createDirectories(raiz);

        List<Config> configs = new ArrayList<>();
        for (double t : TASAS) for (int l : LOTES) for (int e : EPOCAS) configs.add(new Config(t, l, e));
        int total = configs.size() * nSemillas, hechas = 0;
        long inicio = System.currentTimeMillis();
        System.out.println(configs.size() + " configuraciones x " + nSemillas + " semillas = " + total + " corridas (solo entrenar).");

        Map<Config, List<Mejor>> resultados = new LinkedHashMap<>();
        for (Config c : configs) {
            List<Mejor> lista = new ArrayList<>();
            for (int i = 0; i < nSemillas; i++) {
                int semilla = semillaBase + i;
                Path dir = raiz.resolve(c.nombre() + "_s" + semilla);
                Path historial = dir.resolve("historial_validacion.csv");
                if (!Files.exists(historial)) {
                    List<String> cmd = List.of(java, "-jar", jar, "entrenar",
                            "--tasa", plano(c.tasa()), "--lote", String.valueOf(c.lote()),
                            "--epocas", String.valueOf(c.epocas()), "--semilla", String.valueOf(semilla),
                            "--ds", "alumno", "--salida", dir.toString());
                    Process p = new ProcessBuilder(cmd).redirectErrorStream(true)
                            .redirectOutput(raiz.resolve(c.nombre() + "_s" + semilla + ".log").toFile()).start();
                    int codigo = p.waitFor();
                    if (codigo != 0 || !Files.exists(historial)) {
                        System.out.println("  ERROR (codigo " + codigo + ") en " + c.nombre() + " semilla " + semilla
                                + ". Revisa resultados/barrido/" + c.nombre() + "_s" + semilla + ".log");
                        hechas++;
                        continue;
                    }
                }
                lista.add(mejorEpoca(historial));
                hechas++;
            }
            resultados.put(c, lista);
            long seg = (System.currentTimeMillis() - inicio) / 1000;
            long faltan = hechas == 0 ? 0 : seg * (total - hechas) / hechas;
            System.out.printf(Locale.US, "[%d/%d] %s listo | transcurrido %ds | faltan ~%ds%n", hechas, total, c.nombre(), seg, faltan);
        }
        resumir(resultados, raiz.getParent());
    }

    static Mejor mejorEpoca(Path csv) throws IOException {
        List<String> lineas = Files.readAllLines(csv, StandardCharsets.UTF_8);
        String cab = lineas.get(0).replace("\uFEFF", "");
        String sep = cab.contains(",") ? "," : ";";
        List<String> cols = Arrays.asList(cab.split(sep, -1));
        int iEpoca = cols.indexOf("epoca"), iLoss = cols.indexOf("loss_valid");
        int iExa = cols.indexOf("exactitud_valid"), iF1 = cols.indexOf("macro_f1_valid");
        if (iEpoca < 0 || iLoss < 0 || iExa < 0 || iF1 < 0) throw new IOException("Columnas inesperadas en " + csv + ": " + cab);
        Mejor mejor = null;
        for (int k = 1; k < lineas.size(); k++) {
            if (lineas.get(k).isBlank()) continue;
            String[] f = lineas.get(k).split(sep, -1);
            Mejor m = new Mejor(Integer.parseInt(f[iEpoca].trim()), Double.parseDouble(f[iF1]),
                    Double.parseDouble(f[iExa]), Double.parseDouble(f[iLoss]));
            boolean gana = mejor == null || m.macroF1() > mejor.macroF1() + 1e-9
                    || (Math.abs(m.macroF1() - mejor.macroF1()) <= 1e-9 && m.perdida() < mejor.perdida());
            if (gana) mejor = m;
        }
        return mejor;
    }

    // 0.0005 en vez de 5.0E-4 (mas legible y seguro como argumento de linea de comandos)
    static String plano(double d) { return java.math.BigDecimal.valueOf(d).toPlainString(); }

    static double media(List<Double> v) { return v.stream().mapToDouble(Double::doubleValue).average().orElse(Double.NaN); }

    static double desv(List<Double> v) {
        if (v.size() < 2) return Double.NaN;
        double m = media(v), s = 0;
        for (double x : v) s += (x - m) * (x - m);
        return Math.sqrt(s / (v.size() - 1));
    }

    record Fila(Config c, int n, double f1, double sd, double exa, double epoca, double perdida) { }

    static void resumir(Map<Config, List<Mejor>> res, Path carpeta) throws IOException {
        List<Fila> filas = new ArrayList<>();
        for (Map.Entry<Config, List<Mejor>> e : res.entrySet()) {
            List<Mejor> l = e.getValue();
            if (l.isEmpty()) continue;
            List<Double> f1 = l.stream().map(Mejor::macroF1).toList();
            filas.add(new Fila(e.getKey(), l.size(), media(f1), desv(f1),
                    media(l.stream().map(Mejor::exactitud).toList()),
                    media(l.stream().map(m -> (double) m.epoca()).toList()),
                    media(l.stream().map(Mejor::perdida).toList())));
        }
        filas.sort(Comparator.comparingDouble(Fila::f1).reversed());
        if (filas.isEmpty()) { System.out.println("Sin resultados."); return; }

        Fila mejor = filas.get(0);
        double ee = mejor.sd() / Math.sqrt(mejor.n());
        StringBuilder csv = new StringBuilder("tasa,lote,epocas,semillas,macro_f1_valid_media,desv,exactitud_valid_media,epoca_elegida_media,perdida_valid_media,dentro_de_1EE\n");
        System.out.println("\nRanking por macro-F1 de VALIDACION (media sobre semillas). EE de la mejor = " + String.format(Locale.US, "%.4f", ee));
        System.out.println(" #  tasa     lote epocas | macroF1 +/- desv | exact.  | epoca | perdida | empate");
        int pos = 1;
        for (Fila f : filas) {
            boolean empate = f.f1() >= mejor.f1() - ee;
            System.out.println(String.format(Locale.US, "%2d  %-7s  %3d  %3d    | %.4f +/- %.4f | %.4f | %5.1f | %.4f  | %s",
                    pos++, plano(f.c().tasa()), f.c().lote(), f.c().epocas(), f.f1(), f.sd(), f.exa(), f.epoca(), f.perdida(), empate ? "dentro de 1 EE" : ""));
            csv.append(String.format(Locale.US, "%s,%d,%d,%d,%.6f,%.6f,%.6f,%.2f,%.6f,%s%n", plano(f.c().tasa()), f.c().lote(), f.c().epocas(),
                    f.n(), f.f1(), f.sd(), f.exa(), f.epoca(), f.perdida(), empate));
        }
        Path salida = carpeta.resolve("barrido_ranking.csv");
        Files.writeString(salida, csv.toString(), StandardCharsets.UTF_8);
        long empatadas = filas.stream().filter(f -> f.f1() >= mejor.f1() - ee).count();
        System.out.println("\nRanking guardado en " + salida);
        System.out.println(empatadas + " configuraciones quedan dentro de 1 error estandar de la mejor: sus diferencias no son distinguibles del ruido.");
    }
}
