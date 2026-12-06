package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Solicitud;

public final class ColaInferencia implements Estructuras.Cola {

    private static final class Nodo {
        final Solicitud dato;
        Nodo siguiente;

        Nodo(Solicitud dato) {
            this.dato = dato;
        }
    }

    private Nodo frente;
    private Nodo fin;
    private int tamanio;

    public void encolar(Solicitud solicitud) {
        Nodo nuevo = new Nodo(solicitud);
        if (fin == null) {
            frente = nuevo;
        } else {
            fin.siguiente = nuevo;
        }
        fin = nuevo;
        tamanio++;
    }

    public Solicitud frente() {
        return frente == null ? null : frente.dato;
    }

    public Solicitud desencolar() {
        if (frente == null) {
            return null;
        }
        Solicitud dato = frente.dato;
        frente = frente.siguiente;
        if (frente == null) {
            fin = null;
        }
        tamanio--;
        return dato;
    }

    public int cantidad() {
        return tamanio;
    }
}