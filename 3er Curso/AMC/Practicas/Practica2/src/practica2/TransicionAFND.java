package practica2;

import java.util.ArrayList;

/**
 * Una transicion de un AFND: (estado origen, simbolo, lista de estados destino).
 * Con el mismo origen y simbolo se puede ir a varios estados a la vez.
 *
 * @author Airam
 * @author Laura
 */
public class TransicionAFND {

    private int origen;
    private char simbolo;
    private ArrayList<Integer> destinos;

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