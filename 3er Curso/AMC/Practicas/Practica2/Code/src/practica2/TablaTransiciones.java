package practica2;

import java.util.ArrayList;

/**
 * Escribe la tabla de transiciones de un automata:
 * una fila por estado y una columna por simbolo (y otra para lambda en los AFND)
 * "->" delante del estado inicial y "*" delante de los finales
 * "-" en las casillas sin transicion (en el AFD, esas van al estado muerto)
 * La tabla es otra forma de escribir la funcion de transicion f: la casilla
 * (fila q, columna a) es f(q, a).
 *
 * @author Airam
 * @author Laura
 */
public class TablaTransiciones {

    /**
     * Junta la tabla en un texto con todas las columnas del mismo ancho.
     *
     * @param columnas titulos de las columnas (los simbolos)
     * @param filas    titulo de cada fila (el estado con -> y *)
     * @param celdas   celdas[fila][columna] = lo que va en cada casilla
     * @return la tabla como texto
     */
    public static String escribir(ArrayList<String> columnas, String[] filas, String[][] celdas) {
        //Ancho de cada columna: el texto mas largo que haya en la tabla, mas 2 espacios de separacion
        int ancho = 3;
        for (int i = 0; i < columnas.size(); i++) {
            String c = columnas.get(i);
            ancho = Math.max(ancho, c.length());
        }
        for (int i = 0; i < filas.length; i++) {
            ancho = Math.max(ancho, filas[i].length());
            for (int j = 0; j < columnas.size(); j++) {
                ancho = Math.max(ancho, celdas[i][j].length());
            }
        }
        ancho = ancho + 2;

        //String.format funciona como printf pero devuelve el texto en vez de escribirlo.
        //"%-10s" = texto alineado a la izquierda ocupando 10 caracteres (rellena con espacios)
        String formato = "%-" + ancho + "s";

        //Cabecera: hueco de la columna de los estados y despues los simbolos
        String texto = String.format(formato, "");
        for (String c : columnas) {
            texto += String.format(formato, c);
        }
        texto += "\n";

        //Una linea por estado
        for (int i = 0; i < filas.length; i++) {
            texto += String.format(formato, filas[i]);
            for (int j = 0; j < columnas.size(); j++) {
                texto += String.format(formato, celdas[i][j]);
            }
            texto += "\n";
        }
        return texto;
    }

    /**
     * Titulo de la fila de un estado: "->" si es el inicial y "*" si es final.
     *
     * @param nombre  nombre del estado
     * @param inicial true si es el estado inicial
     * @param esFinal true si es un estado final
     * @return el titulo de la fila
     */
    public static String tituloFila(String nombre, boolean inicial, boolean esFinal) {
        String titulo = "";
        if (inicial) {
            titulo += "->";
        }
        if (esFinal) {
            titulo += "*";
        }
        return titulo + nombre;
    }
}
