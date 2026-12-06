package utp.transformerds.alumno;

import utp.transformerds.data.Muestra;
import utp.transformerds.ds.Estructuras;

/**
 * Pruebas de contrato de RepositorioEnlazado, sin librerias externas.
 * Se ejecuta con Run File y muestra una linea por prueba.
 */
public final class PruebaRepositorio {

    private static int total = 0;
    private static int aprobadas = 0;

    public static void main(String[] args) {
        ejecutar("vacio al crear", PruebaRepositorio::vacioAlCrear);
        ejecutar("insertar conserva el orden", PruebaRepositorio::insertarConservaOrden);
        ejecutar("ID duplicado se rechaza", PruebaRepositorio::duplicadoSeRechaza);
        ejecutar("buscar existente y ausente", PruebaRepositorio::buscarExistenteYAusente);
        ejecutar("eliminar el primero", PruebaRepositorio::eliminarPrimero);
        ejecutar("eliminar uno del medio", PruebaRepositorio::eliminarMedio);
        ejecutar("eliminar el ultimo e insertar despues", PruebaRepositorio::eliminarUltimoEInsertar);
        ejecutar("eliminar un ID ausente", PruebaRepositorio::eliminarAusente);
        ejecutar("eliminar el unico elemento", PruebaRepositorio::eliminarUnico);
        ejecutar("vaciar y reutilizar", PruebaRepositorio::vaciarYReutilizar);
        ejecutar("recorrer devuelve una copia", PruebaRepositorio::recorrerEsCopia);

        System.out.println("Pruebas aprobadas: " + aprobadas + "/" + total);
        if (aprobadas != total) {
            System.exit(1);
        }
    }

    // Pruebas

    private static void vacioAlCrear() {
        Estructuras.Repositorio repo = nuevo();
        exigir(repo.cantidad() == 0, "cantidad debe ser 0");
        exigir(repo.estaVacio(), "estaVacio debe ser true");
        exigir(repo.recorrer().length == 0, "recorrer debe devolver un arreglo vacio");
        exigir(repo.buscar("a") == null, "buscar en vacio debe devolver null");
        exigir(!repo.eliminar("a"), "eliminar en vacio debe devolver false");
    }

    private static void insertarConservaOrden() {
        Estructuras.Repositorio repo = conIds("c", "a", "b");
        exigir(repo.cantidad() == 3, "cantidad debe ser 3");
        exigirOrden(repo, "c", "a", "b");
    }

    private static void duplicadoSeRechaza() {
        Estructuras.Repositorio repo = conIds("a", "b");
        Muestra otra = new Muestra("a", "otro texto", new String[]{"x"});
        exigir(!repo.insertar(otra), "insertar con ID repetido debe devolver false");
        exigir(repo.cantidad() == 2, "la cantidad no debe cambiar");
        exigir(repo.buscar("a").texto().equals("texto a"), "debe quedar la muestra original");
        exigirOrden(repo, "a", "b");
    }

    private static void buscarExistenteYAusente() {
        Estructuras.Repositorio repo = conIds("a", "b", "c");
        exigir(repo.buscar("b") != null && repo.buscar("b").id().equals("b"), "debe encontrar b");
        exigir(repo.buscar("z") == null, "debe devolver null para z");
        exigir(repo.cantidad() == 3, "buscar no cambia la cantidad");
    }

    private static void eliminarPrimero() {
        Estructuras.Repositorio repo = conIds("a", "b", "c");
        exigir(repo.eliminar("a"), "debe eliminar a");
        exigir(repo.cantidad() == 2, "cantidad debe ser 2");
        exigir(repo.buscar("a") == null, "a ya no debe existir");
        exigirOrden(repo, "b", "c");
    }

    private static void eliminarMedio() {
        Estructuras.Repositorio repo = conIds("a", "b", "c");
        exigir(repo.eliminar("b"), "debe eliminar b");
        exigir(repo.cantidad() == 2, "cantidad debe ser 2");
        exigirOrden(repo, "a", "c");
    }

    private static void eliminarUltimoEInsertar() {
        Estructuras.Repositorio repo = conIds("a", "b", "c");
        exigir(repo.eliminar("c"), "debe eliminar c");
        exigirOrden(repo, "a", "b");
        // Si la cola no se actualizo, este nuevo elemento se perderia.
        exigir(repo.insertar(muestra("d")), "debe insertar d");
        exigir(repo.cantidad() == 3, "cantidad debe ser 3");
        exigirOrden(repo, "a", "b", "d");
    }

    private static void eliminarAusente() {
        Estructuras.Repositorio repo = conIds("a", "b");
        exigir(!repo.eliminar("z"), "eliminar un ausente debe devolver false");
        exigir(repo.cantidad() == 2, "la cantidad no debe cambiar");
        exigirOrden(repo, "a", "b");
    }

    private static void eliminarUnico() {
        Estructuras.Repositorio repo = conIds("a");
        exigir(repo.eliminar("a"), "debe eliminar a");
        exigir(repo.estaVacio(), "debe quedar vacio");
        exigir(repo.recorrer().length == 0, "recorrer debe quedar vacio");
        exigir(repo.insertar(muestra("b")), "debe aceptar una insercion nueva");
        exigirOrden(repo, "b");
    }

    private static void vaciarYReutilizar() {
        Estructuras.Repositorio repo = conIds("a", "b", "c");
        exigir(repo.eliminar("b") && repo.eliminar("a") && repo.eliminar("c"), "debe eliminar los tres");
        exigir(repo.cantidad() == 0 && repo.estaVacio(), "debe quedar vacio");
        exigir(repo.insertar(muestra("x")) && repo.insertar(muestra("y")), "debe reutilizarse");
        exigirOrden(repo, "x", "y");
    }

    private static void recorrerEsCopia() {
        Estructuras.Repositorio repo = conIds("a", "b");
        Muestra[] copia = repo.recorrer();
        copia[0] = null;
        exigirOrden(repo, "a", "b");
        exigir(repo.cantidad() == 2, "la cantidad no debe cambiar");
    }

    // Apoyo

    private static Estructuras.Repositorio nuevo() {
        return new RepositorioEnlazado();
    }

    private static Muestra muestra(String id) {
        return new Muestra(id, "texto " + id, new String[]{"x"});
    }

    private static Estructuras.Repositorio conIds(String... ids) {
        Estructuras.Repositorio repo = nuevo();
        for (String id : ids) {
            exigir(repo.insertar(muestra(id)), "no se pudo insertar " + id);
        }
        return repo;
    }

    private static void exigirOrden(Estructuras.Repositorio repo, String... esperados) {
        Muestra[] real = repo.recorrer();
        exigir(real.length == esperados.length,
                "recorrer devolvio " + real.length + " elementos y se esperaban " + esperados.length);
        for (int i = 0; i < esperados.length; i++) {
            exigir(real[i].id().equals(esperados[i]),
                    "posicion " + i + ": se esperaba " + esperados[i] + " y salio " + real[i].id());
        }
    }

    private static void exigir(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    private static void ejecutar(String nombre, Runnable prueba) {
        total++;
        try {
            prueba.run();
            aprobadas++;
            System.out.println("[OK] " + nombre);
        } catch (AssertionError | RuntimeException e) {
            System.out.println("[FALLA] " + nombre + " | " + e.getMessage());
        }
    }

    private PruebaRepositorio() {
    }
}
