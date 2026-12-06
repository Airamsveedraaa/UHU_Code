package practica2;

/**
 * Una transicion de un AFD: (estado origen, simbolo, estado destino).
 *
 * f(q, a) = p: "si estoy en q y leo a, paso a p". 
 * f : Q x Sigma -> Q, asi quecada transicion tiene un solo destino.
 * Los estados se guardan como numeros: su posicion en la lista de estados del automata.
 *
 * @author Airam
 * @author Laura
 */
public class TransicionAFD {

    private int origen;
    private char simbolo;
    private int destino;

    /**
     * Crea la transicion f(origen, simbolo) = destino.
     *
     * @param origen  estado de partida
     * @param simbolo simbolo que se lee
     * @param destino estado al que se llega
     */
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
