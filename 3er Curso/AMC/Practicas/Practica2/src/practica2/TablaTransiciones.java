package practica2;

import java.util.ArrayList;

/**
 * Escribe la tabla de transiciones de un automata: una fila por estado y una
 * columna por simbolo (y otra para lambda en los AFND) "->" delante del estado
 * inicial y "*" delante de los finales "-" en las casillas sin transicion (en
 * el AFD, esas van al estado muerto)
 *
 * @author Airam
 * @author Laura
 */
public class TablaTransiciones {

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
