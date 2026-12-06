package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;

/** Traduce etiquetas a índices de columna usando solo arreglos. */
public final class ArregloEtiquetas implements Estructuras.Etiquetas {

    /**
     * Devuelve un int[] nuevo con el índice (desde cero) de cada etiqueta, en el orden recibido.
     * Una etiqueta desconocida o repetida lanza IllegalArgumentException.
     * Costo: O(e * k), con e etiquetas y k clases.
     */
    public int[] codificar(String[] clases, String[] etiquetas) {
        int[] salida = new int[etiquetas.length];
        boolean[] usada = new boolean[clases.length];
        for (int i = 0; i < etiquetas.length; i++) {
            int indice = -1;
            for (int j = 0; j < clases.length; j++) {
                if (clases[j].equals(etiquetas[i])) {
                    indice = j;
                    break;
                }
            }
            if (indice == -1 || usada[indice]) {
                throw new IllegalArgumentException("Etiqueta desconocida o repetida: " + etiquetas[i]);
            }
            usada[indice] = true;
            salida[i] = indice;
        }
        return salida;
    }
}
