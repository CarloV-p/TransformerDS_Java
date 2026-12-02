package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;

public final class IndiceAvl implements Estructuras.Indice {

    // TODO: implementa nodos por ID, búsqueda, inserción, borrado y recorrido inorden.
    // Mantén las alturas y restaura el balance tras insertar y eliminar.
    private static final class Nodo {

        private Resultado resultado;
        private Nodo izquierdo;
        private Nodo derecho;
        private int altura;

        private Nodo(Resultado resultado) {
            this.resultado = resultado;
            this.altura = 1;
        }
    }
    private Nodo raiz;
    private int cantidad;

    private int altura(Nodo nodo) {
        return nodo == null ? 0 : nodo.altura;
    }

    private void actualizarAltura(Nodo nodo) {
        nodo.altura = 1 + Math.max(altura(nodo.izquierdo), altura(nodo.derecho));
    }

    private int factorBalance(Nodo nodo) {
        return nodo == null ? 0 : altura(nodo.izquierdo) - altura(nodo.derecho);
    }

    private Nodo rotarDerecha(Nodo nodo) {
        Nodo nuevaRaiz = nodo.izquierdo;
        Nodo subarbolTransferido = nuevaRaiz.derecho;

        nuevaRaiz.derecho = nodo;
        nodo.izquierdo = subarbolTransferido;

        actualizarAltura(nodo);
        actualizarAltura(nuevaRaiz);

        return nuevaRaiz;
    }

    private Nodo rotarIzquierda(Nodo nodo) {
        Nodo nuevaRaiz = nodo.derecho;
        Nodo subarbolTransferido = nuevaRaiz.izquierdo;

        nuevaRaiz.izquierdo = nodo;
        nodo.derecho = subarbolTransferido;

        //actualizarAltura(nodo);
        //actualizarAltura(nuevaRaiz);
        actualizarAltura(nodo);
        actualizarAltura(nuevaRaiz);

        return nuevaRaiz;
    }

    private Nodo rebalancear(Nodo nodo) {
        actualizarAltura(nodo);

        int balance = factorBalance(nodo);

        if (balance > 1) {
            if (factorBalance(nodo.izquierdo) < 0) {
                nodo.izquierdo = rotarIzquierda(nodo.izquierdo);
            }
            return rotarDerecha(nodo);
        }

        if (balance < -1) {
            if (factorBalance(nodo.derecho) > 0) {
                nodo.derecho = rotarDerecha(nodo.derecho);
            }
            return rotarIzquierda(nodo);
        }

        return nodo;
    }

    //public boolean insertar(Resultado resultado) { throw pendiente(); }
    //public Resultado buscar(long id) { throw pendiente(); }
    public boolean insertar(Resultado resultado) {
        if (resultado == null || buscar(resultado.id()) != null) {
            return false;
        }

        raiz = insertar(raiz, resultado);
        cantidad++;

        return true;
    }

    private Nodo insertar(Nodo nodo, Resultado resultado) {
        if (nodo == null) {
            return new Nodo(resultado);
        }

        if (resultado.id() < nodo.resultado.id()) {
            nodo.izquierdo = insertar(nodo.izquierdo, resultado);
        } else {
            nodo.derecho = insertar(nodo.derecho, resultado);
        }

        return rebalancear(nodo);
    }

    public Resultado buscar(long id) {
        Nodo actual = raiz;

        while (actual != null) {
            long idActual = actual.resultado.id();

            if (id == idActual) {
                return actual.resultado;
            }

            if (id < idActual) {
                actual = actual.izquierdo;
            } else {
                actual = actual.derecho;
            }
        }

        return null;
    }

    //public boolean eliminar(long id) { throw pendiente(); }
    public boolean eliminar(long id) {
        if (buscar(id) == null) {
            return false;
        }

        raiz = eliminar(raiz, id);
        cantidad--;

        return true;
    }

    private Nodo eliminar(Nodo nodo, long id) {
        if (id < nodo.resultado.id()) {
            nodo.izquierdo = eliminar(nodo.izquierdo, id);
        } else if (id > nodo.resultado.id()) {
            nodo.derecho = eliminar(nodo.derecho, id);
        } else {
            if (nodo.izquierdo == null) {
                return nodo.derecho;
            }

            if (nodo.derecho == null) {
                return nodo.izquierdo;
            }

            Nodo sucesor = menor(nodo.derecho);
            nodo.resultado = sucesor.resultado;
            nodo.derecho = eliminar(nodo.derecho, sucesor.resultado.id());
        }

        return rebalancear(nodo);
    }

    private Nodo menor(Nodo nodo) {
        Nodo actual = nodo;

        while (actual.izquierdo != null) {
            actual = actual.izquierdo;
        }

        return actual;
    }

    //public Resultado[] enOrden() { throw pendiente(); }
    public Resultado[] enOrden() {
        Resultado[] resultados = new Resultado[cantidad];
        llenarEnOrden(raiz, resultados, new int[]{0});
        return resultados;
    }

    private void llenarEnOrden(Nodo nodo, Resultado[] resultados, int[] posicion) {
        if (nodo == null) {
            return;
        }

        llenarEnOrden(nodo.izquierdo, resultados, posicion);

        resultados[posicion[0]] = nodo.resultado;
        posicion[0]++;

        llenarEnOrden(nodo.derecho, resultados, posicion);
    }

    //public int cantidad() { throw pendiente(); }
    //public int altura() { throw pendiente(); }
    public int cantidad() {
        return cantidad;
    }

    public int altura() {
        return altura(raiz);
    }

}
