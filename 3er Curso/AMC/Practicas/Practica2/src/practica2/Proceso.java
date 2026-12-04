package practica2;

/**
 * Interfaz del enunciado. La implementan AFD y AFND.
 *
 * @author Airam
 * @author Laura
 */
public interface Proceso {

    //true si estado es un estado final
    public abstract boolean esFinal(int estado);

    //true si la cadena es reconocida
    public abstract boolean reconocer(String cadena);

    //muestra las transiciones y estados finales
    public abstract String toString();
}