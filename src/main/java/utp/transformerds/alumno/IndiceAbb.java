package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;

/**
 * Índice de resultados como Árbol Binario de Búsqueda (sin balanceo), ordenado por ID.
 * Se implementa con ciclos (sin recursión) para que un árbol degenerado, por ejemplo
 * al insertar IDs ya ordenados, no provoque StackOverflowError.
 * Convención de altura (la misma que IndiceAvl): árbol vacío = 0, un solo nodo = 1.
 */
public final class IndiceAbb implements Estructuras.Indice {

    private static final class Nodo {
        private Resultado resultado;
        private Nodo izquierdo;
        private Nodo derecho;

        private Nodo(Resultado resultado) {
            this.resultado = resultado;
        }
    }

    private Nodo raiz;
    private int cantidad;

    /** Inserta si el ID es nuevo. Devuelve false si es null o si el ID ya existe. O(h). */
    public boolean insertar(Resultado resultado) {
        if (resultado == null) {
            return false;
        }
        long id = resultado.id();
        if (raiz == null) {
            raiz = new Nodo(resultado);
            cantidad++;
            return true;
        }
        Nodo actual = raiz;
        while (true) {
            long idActual = actual.resultado.id();
            if (id == idActual) {
                return false;
            }
            if (id < idActual) {
                if (actual.izquierdo == null) {
                    actual.izquierdo = new Nodo(resultado);
                    break;
                }
                actual = actual.izquierdo;
            } else {
                if (actual.derecho == null) {
                    actual.derecho = new Nodo(resultado);
                    break;
                }
                actual = actual.derecho;
            }
        }
        cantidad++;
        return true;
    }

    /** Devuelve el resultado con ese ID o null. O(h). */
    public Resultado buscar(long id) {
        Nodo actual = raiz;
        while (actual != null) {
            long idActual = actual.resultado.id();
            if (id == idActual) {
                return actual.resultado;
            }
            actual = id < idActual ? actual.izquierdo : actual.derecho;
        }
        return null;
    }

    /** Elimina el nodo con ese ID (0, 1 o 2 hijos). Devuelve false si no existe. O(h). */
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

        // Dos hijos: se copia el sucesor inorden (el menor del subárbol derecho)
        // y luego se quita el nodo del sucesor, que tiene a lo sumo un hijo.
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

        // Ahora 'actual' tiene como máximo un hijo: se reemplaza por ese hijo.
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

    /** Arreglo nuevo con todos los resultados ordenados por ID ascendente. O(n). */
    public Resultado[] enOrden() {
        Resultado[] salida = new Resultado[cantidad];
        Nodo[] pila = new Nodo[cantidad];   // pila explícita: en el peor caso el árbol es una lista
        int tope = 0;
        int posicion = 0;
        Nodo actual = raiz;
        while (actual != null || tope > 0) {
            while (actual != null) {
                pila[tope++] = actual;
                actual = actual.izquierdo;
            }
            actual = pila[--tope];
            salida[posicion++] = actual.resultado;
            actual = actual.derecho;
        }
        return salida;
    }

    public int cantidad() {
        return cantidad;
    }

    /** Altura del árbol por niveles (vacío = 0, un nodo = 1). O(n). */
    public int altura() {
        if (raiz == null) {
            return 0;
        }
        Nodo[] cola = new Nodo[cantidad];
        int frente = 0;
        int fin = 0;
        cola[fin++] = raiz;
        int niveles = 0;
        while (frente < fin) {
            int enNivel = fin - frente;
            niveles++;
            for (int i = 0; i < enNivel; i++) {
                Nodo nodo = cola[frente++];
                if (nodo.izquierdo != null) {
                    cola[fin++] = nodo.izquierdo;
                }
                if (nodo.derecho != null) {
                    cola[fin++] = nodo.derecho;
                }
            }
        }
        return niveles;
    }
}