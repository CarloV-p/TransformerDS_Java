package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;

public final class IndiceAbb implements Estructuras.Indice {
    private Nodo raiz;
    private int cantidad;

    @Override
    public boolean insertar(Resultado resultado) {
        if (raiz == null) {
            raiz = new Nodo(resultado);
            cantidad++;
            return true;
        }

        Nodo actual = raiz;
        while (true) {
            long id = resultado.id();
            if (id == actual.resultado.id()) {
                return false;
            }
            if (id < actual.resultado.id()) {
                if (actual.izquierdo == null) {
                    actual.izquierdo = new Nodo(resultado);
                    cantidad++;
                    return true;
                }
                actual = actual.izquierdo;
            } else {
                if (actual.derecho == null) {
                    actual.derecho = new Nodo(resultado);
                    cantidad++;
                    return true;
                }
                actual = actual.derecho;
            }
        }
    }

    @Override
    public Resultado buscar(long id) {
        Nodo actual = raiz;
        while (actual != null) {
            if (id == actual.resultado.id()) {
                return actual.resultado;
            }
            actual = id < actual.resultado.id() ? actual.izquierdo : actual.derecho;
        }
        return null;
    }

    @Override
    public boolean eliminar(long id) {
        Nodo padre = null;
        Nodo actual = raiz;
        while (actual != null && actual.resultado.id() != id) {
            padre = actual;
            actual = id < actual.resultado.id() ? actual.izquierdo : actual.derecho;
        }
        if (actual == null) {
            return false;
        }

        if (actual.izquierdo != null && actual.derecho != null) {
            Nodo padreSucesor = actual;
            Nodo sucesor = actual.derecho;
            while (sucesor.izquierdo != null) {
                padreSucesor = sucesor;
                sucesor = sucesor.izquierdo;
            }
            actual.resultado = sucesor.resultado;
            padre = padreSucesor;
            actual = sucesor;
        }

        Nodo hijo = actual.izquierdo != null ? actual.izquierdo : actual.derecho;
        if (padre == null) {
            raiz = hijo;
        } else if (padre.izquierdo == actual) {
            padre.izquierdo = hijo;
        } else {
            padre.derecho = hijo;
        }
        cantidad--;
        return true;
    }

    @Override
    public Resultado[] enOrden() {
        Resultado[] resultados = new Resultado[cantidad];
        llenarEnOrden(raiz, resultados, new int[1]);
        return resultados;
    }

    @Override
    public int cantidad() {
        return cantidad;
    }

    @Override
    public int altura() {
        return altura(raiz);
    }

    private void llenarEnOrden(Nodo nodo, Resultado[] resultados, int[] posicion) {
        if (nodo == null) {
            return;
        }
        llenarEnOrden(nodo.izquierdo, resultados, posicion);
        resultados[posicion[0]++] = nodo.resultado;
        llenarEnOrden(nodo.derecho, resultados, posicion);
    }

    private int altura(Nodo nodo) {
        if (nodo == null) {
            return 0;
        }
        return 1 + Math.max(altura(nodo.izquierdo), altura(nodo.derecho));
    }

    private static final class Nodo {
        private Resultado resultado;
        private Nodo izquierdo;
        private Nodo derecho;

        private Nodo(Resultado resultado) {
            this.resultado = resultado;
        }
    }
}
