package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;

// ABB sin balanceo, ordenado por ID.
// Usa ciclos para que una secuencia de IDs ordenados no cause StackOverflowError.
// Altura: árbol vacío = 0 y un nodo = 1.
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

    // Inserta si el ID es nuevo. Si es null o ya existe, devuelve false. O(h).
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

    // Busca por ID y devuelve el resultado; si no existe, devuelve null. O(h).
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

    // Elimina un nodo con 0, 1 o 2 hijos. Si no existe, devuelve false. O(h).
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

        // Si tiene dos hijos, reemplazamos por el sucesor inorden.
        // El sucesor es el menor nodo del subárbol derecho.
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

        // Aquí el nodo tiene como máximo un hijo y lo reemplazamos.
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

    // Devuelve un arreglo nuevo ordenado por ID ascendente. O(n).
    public Resultado[] enOrden() {
        Resultado[] salida = new Resultado[cantidad];
        // Pila manual: el ABB puede degenerar en una lista.
        Nodo[] pila = new Nodo[cantidad];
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

    // Calcula la altura por niveles. Vacío = 0 y un nodo = 1. O(n).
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
