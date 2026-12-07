import java.nio.file.*;
import java.util.*;

/**
 * Corrida FINAL: para una configuracion fija ejecuta entrenar + evaluar con muchas semillas.
 * Esta es la unica vez que se abre el conjunto de prueba con la configuracion elegida.
 *
 * Uso (desde la carpeta que contiene transformer-ds.jar):
 *     java Final.java --tasa 0.003 --lote 8 --epocas 20 [--semilla0 42] [--n 30] [--prefijo ajustado_s]
 * Es reanudable: salta las semillas que ya tienen metrics.json.
 */
public class Final {
    public static void main(String[] args) throws Exception {
        Map<String, String> o = new HashMap<>();
        for (int i = 0; i + 1 < args.length; i += 2) o.put(args[i], args[i + 1]);
        if (!o.containsKey("--tasa") || !o.containsKey("--lote") || !o.containsKey("--epocas")) {
            System.out.println("Uso: java Final.java --tasa 0.003 --lote 8 --epocas 20 [--semilla0 42] [--n 30] [--prefijo ajustado_s]");
            return;
        }
        String tasa = o.get("--tasa"), lote = o.get("--lote"), epocas = o.get("--epocas");
        int semilla0 = Integer.parseInt(o.getOrDefault("--semilla0", "42"));
        int n = Integer.parseInt(o.getOrDefault("--n", "30"));
        String prefijo = o.getOrDefault("--prefijo", "ajustado_s");
        String jar = "transformer-ds.jar";
        if (!Files.exists(Paths.get(jar))) { System.out.println("No encuentro " + jar + " en " + Paths.get("").toAbsolutePath()); return; }
        String java = ProcessHandle.current().info().command().orElse("java");
        Path raiz = Paths.get("resultados");
        Files.createDirectories(raiz);

        System.out.println("Configuracion: tasa " + tasa + ", lote " + lote + ", epocas " + epocas + " | semillas " + semilla0 + ".." + (semilla0 + n - 1));
        long inicio = System.currentTimeMillis();
        int errores = 0;
        for (int i = 0; i < n; i++) {
            int semilla = semilla0 + i;
            Path dir = raiz.resolve(prefijo + semilla);
            Path log = raiz.resolve(prefijo + semilla + ".log");
            if (Files.exists(dir.resolve("metrics.json"))) { System.out.println("[" + (i + 1) + "/" + n + "] semilla " + semilla + " ya completada"); continue; }
            Files.deleteIfExists(log);
            int c1 = ejecutar(java, log, "-jar", jar, "entrenar", "--tasa", tasa, "--lote", lote, "--epocas", epocas,
                    "--semilla", String.valueOf(semilla), "--ds", "alumno", "--salida", dir.toString());
            int c2 = c1 != 0 ? -1 : ejecutar(java, log, "-jar", jar, "evaluar", "--modelo", dir.resolve("modelo.tds").toString(),
                    "--ds", "alumno", "--salida", dir.toString());
            if (c1 != 0 || c2 != 0 || !Files.exists(dir.resolve("metrics.json"))) {
                errores++;
                System.out.println("[" + (i + 1) + "/" + n + "] ERROR en semilla " + semilla + ". Revisa " + log);
            } else {
                System.out.println("[" + (i + 1) + "/" + n + "] semilla " + semilla + " lista | transcurrido " + (System.currentTimeMillis() - inicio) / 1000 + " s");
            }
        }
        System.out.println("\nTerminado con " + errores + " errores. Siguiente paso:");
        System.out.println("  java Resumen.java resultados " + prefijo);
    }

    static int ejecutar(String java, Path log, String... args) throws Exception {
        List<String> cmd = new ArrayList<>();
        cmd.add(java);
        cmd.addAll(Arrays.asList(args));
        Process p = new ProcessBuilder(cmd).redirectErrorStream(true)
                .redirectOutput(ProcessBuilder.Redirect.appendTo(log.toFile())).start();
        return p.waitFor();
    }
}
