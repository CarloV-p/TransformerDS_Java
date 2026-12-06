package utp.transformerds.alumno;

import utp.transformerds.data.Muestra;
import utp.transformerds.ds.Estructuras;

/** Repositorio de muestras como lista simplemente enlazada con cabeza y cola. */
public final class RepositorioEnlazado implements Estructuras.Repositorio {

    private static final class Nodo {
        final Muestra dato;
        Nodo siguiente;

        Nodo(Muestra dato) {
            this.dato = dato;
        }
    }

    private Nodo primero;
    private Nodo ultimo;
    private int cantidad;

    /** Agrega al final si el ID es nuevo. O(n) por la verificación de duplicado. */
    public boolean insertar(Muestra muestra) {
        if (buscar(muestra.id()) != null) {
            return false;
        }
        Nodo nuevo = new Nodo(muestra);
        if (ultimo == null) {
            primero = nuevo;
        } else {
            ultimo.siguiente = nuevo;
        }
        ultimo = nuevo;
        cantidad++;
        return true;
    }

    /** Devuelve la muestra guardada o null. O(n). */
    public Muestra buscar(String id) {
        for (Nodo actual = primero; actual != null; actual = actual.siguiente) {
            if (actual.dato.id().equals(id)) {
                return actual.dato;
            }
        }
        return null;
    }

    /** Retira el nodo con ese ID. Cubre primero, medio y último. O(n). */
    public boolean eliminar(String id) {
        Nodo anterior = null;
        Nodo actual = primero;
        while (actual != null && !actual.dato.id().equals(id)) {
            anterior = actual;
            actual = actual.siguiente;
        }
        if (actual == null) {
            return false;
        }
        if (anterior == null) {
            primero = actual.siguiente;
        } else {
            anterior.siguiente = actual.siguiente;
        }
        if (actual == ultimo) {
            ultimo = anterior;
        }
        cantidad--;
        return true;
    }

    /** O(1). */
    public int cantidad() {
        return cantidad;
    }

    /** Arreglo nuevo en orden de inserción. O(n). */
    public Muestra[] recorrer() {
        Muestra[] copia = new Muestra[cantidad];
        int i = 0;
        for (Nodo actual = primero; actual != null; actual = actual.siguiente) {
            copia[i++] = actual.dato;
        }
        return copia;
    }
}