package practica2;

/**
 * Interfaz Proceso, la implementan AFD y AFND.
 *
 * Una interfaz es una lista de metodos que una clase se compromete a tener
 *
 * @author Airam
 * @author Laura
 */
public interface Proceso {

    /**
     * true si el estado pertenece a F (el conjunto de estados finales).
     *
     * @param estado numero del estado
     * @return true si es final
     */
    public abstract boolean esFinal(int estado);

    /**
     * true si el automata acepta la cadena, es decir, si la cadena pertenece
     * al lenguaje que reconoce el automata.
     *
     * @param cadena cadena de entrada
     * @return true si se acepta
     */
    public abstract boolean reconocer(String cadena);

    /**
     * Muestra las transiciones y los estados finales del automata.
     *
     * @return el automata como texto
     */
    public abstract String toString();
}
