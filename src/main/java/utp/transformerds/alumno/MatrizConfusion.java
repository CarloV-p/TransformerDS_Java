package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;

public final class MatrizConfusion implements Estructuras.Matriz {
    private final int[][] celdas;
    private final boolean multi;

    public MatrizConfusion(int clases, boolean multi) {
        this.celdas = new int[clases][multi ? 4 : clases];
        this.multi = multi;
    }

    public void registrar(int[] reales, int[] predichas) {
        if (!multi) {
            celdas[reales[0]][predichas[0]]++;
            return;
        }
        int clases = celdas.length;
        boolean[] esReal = new boolean[clases];
        boolean[] esPredicha = new boolean[clases];
        for (int i = 0; i < reales.length; i++) {
            esReal[reales[i]] = true;
        }
        for (int i = 0; i < predichas.length; i++) {
            esPredicha[predichas[i]] = true;
        }
        for (int k = 0; k < clases; k++) {
            int columna = (esReal[k] ? 2 : 0) + (esPredicha[k] ? 1 : 0);
            celdas[k][columna]++;
        }
    }

    public int[][] copia() {
        int[][] salida = new int[celdas.length][];
        for (int i = 0; i < celdas.length; i++) {
            salida[i] = new int[celdas[i].length];
            for (int j = 0; j < celdas[i].length; j++) {
                salida[i][j] = celdas[i][j];
            }
        }
        return salida;
    }
}