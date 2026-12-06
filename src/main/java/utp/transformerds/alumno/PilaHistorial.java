package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;

public final class PilaHistorial implements Estructuras.Pila {

    private static final class Nodo {
        final Resultado dato;
        final Nodo debajo;

        Nodo(Resultado dato, Nodo debajo) {
            this.dato = dato;
            this.debajo = debajo;
        }
    }

    private Nodo tope;
    private int tamanio;

    public void apilar(Resultado resultado) {
        tope = new Nodo(resultado, tope);
        tamanio++;
    }

    public Resultado cima() {
        return tope == null ? null : tope.dato;
    }

    public Resultado desapilar() {
        if (tope == null) {
            return null;
        }
        Resultado dato = tope.dato;
        tope = tope.debajo;
        tamanio--;
        return dato;
    }

    public int cantidad() {
        return tamanio;
    }
}