package practica2;

import java.util.ArrayList;

/**
 * Una transicion de un AFND: (estado origen, simbolo, lista de estados destino).
 *
 * Funcion de transicion devuelve un conjunto de estados:
 * f(q, a) = {p1, p2, ...}. Por eso, con el mismo origen y simbolo se puede ir
 * a varios estados a la vez, y el destino es una lista.
 *
 * @author Airam
 * @author Laura
 */
public class TransicionAFND {

    private int origen;
    private char simbolo;
    private ArrayList<Integer> destinos;

    /**
     * Crea la transicion f(origen, simbolo) = destinos.
     *
     * @param origen   estado de partida
     * @param simbolo  simbolo que se lee
     * @param destinos estados a los que se puede llegar
     */
    public TransicionAFND(int origen, char simbolo, ArrayList<Integer> destinos) {
        this.origen = origen;
        this.simbolo = simbolo;
        this.destinos = destinos;
    }

    public int getOrigen() {
        return origen;
    }

    public char getSimbolo() {
        return simbolo;
    }

    public ArrayList<Integer> getDestinos() {
        return destinos;
    }
}
