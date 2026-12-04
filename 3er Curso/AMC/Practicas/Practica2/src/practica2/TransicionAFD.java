package practica2;

/**
 * Una transicion de un AFD: (estado origen, simbolo, estado destino).
 * Los estados se guardan como numeros: su posicion en la lista de estados del automata.
 *
 * @author Airam
 * @author Laura
 */
public class TransicionAFD {

    private int origen;
    private char simbolo;
    private int destino;

    public TransicionAFD(int origen, char simbolo, int destino) {
        this.origen = origen;
        this.simbolo = simbolo;
        this.destino = destino;
    }

    public int getOrigen() {
        return origen;
    }

    public char getSimbolo() {
        return simbolo;
    }

    public int getDestino() {
        return destino;
    }
}