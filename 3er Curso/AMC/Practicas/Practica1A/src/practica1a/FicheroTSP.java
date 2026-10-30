package practica1a;

import java.io.BufferedReader;   //lee un fichero de texto línea a línea
import java.io.FileReader;       //abre un fichero para leer caracteres
import java.io.FileWriter;       //abre (o crea) un fichero para escribir caracteres
import java.io.IOException;      //excepción que lanzan las operaciones de lectura/escritura
import java.io.PrintWriter;      //permite escribir con printf/println en un fichero
import java.util.ArrayList;
import java.util.Locale;         //configuración regional (idioma, separador decimal...)

/**
 * Lectura y escritura de ficheros en formato TSPLIB (.tsp).
 *
 * @author Airam
 * @author Laura
 */
public class FicheroTSP {

    /**
     * Lee un fichero .tsp y devuelve sus puntos.
     * Solo importan dos cosas del fichero:
     *  - el entero al final de la línea DIMENSION (cuántos puntos hay)
     *  - "id x y" que vienen después de NODE_COORD_SECTION
     */
    //Se usa en la opcion 2 (cargar dataset) y en las pruebas
    public static ArrayList<Punto> leer(String ruta) throws Exception {
        ArrayList<Punto> puntos = new ArrayList<>();
        int dimension = -1; //todavía no hemos leído la línea DIMENSION
        boolean enCoordenadas = false; //true cuando ya hemos pasado NODE_COORD_SECTION

        // try-with-resources: el "try (...)" cierra el fichero automáticamente al terminar,
        // aunque salte una excepción
        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            String linea;
            //readLine() devuelve la siguiente línea sin el salto de línea,
            // o null cuando se llega al final del fichero
            while ((linea = br.readLine()) != null) {
                linea = linea.trim(); //trim() quita espacios y tabuladores al principio y al final

                if (linea.isEmpty()) {
                    continue; //ignoramos líneas vacías
                }

                if (!enCoordenadas) { //va buscando hasta encontrar
                    //Cabecera. Hay ficheros con "DIMENSION: 52" y otros con "DIMENSION: 493",
                    //por eso buscamos los ':' en lugar de asumir una posición fija
                    if (linea.startsWith("DIMENSION")) {
                        // indexOf(':') = posición del ':'; substring(pos+1) = todo lo que va detrás
                        String valor = linea.substring(linea.indexOf(':') + 1).trim();
                        dimension = Integer.parseInt(valor); //convierte el texto en int
                    } else if (linea.startsWith("NODE_COORD_SECTION")) {
                        enCoordenadas = true;  //a partir de la siguiente línea vienen los puntos
                    }
                } else {
                    //Zona de coordenadas: termina con EOF o cuando ya tenemos todos los puntos
                    if (linea.equals("EOF") || puntos.size() == dimension) {
                        break;
                    }
                    // split("\\s+") parte la línea por uno o más espacios/tabuladores seguidos
                    String[] partes = linea.split("\\s+");
                    int id = Integer.parseInt(partes[0]);
                    double x = Double.parseDouble(partes[1]);
                    double y = Double.parseDouble(partes[2]);
                    puntos.add(new Punto(id, x, y));
                }
            }
        }

        //Por si el fichero esta incompleto: avisa, pero devuelve los puntos que haya leido
        if (dimension != -1 && puntos.size() != dimension) {
            System.out.println("Aviso: DIMENSION indica " + dimension
                    + " puntos pero se han leído " + puntos.size());
        }
        return puntos;
    }

    /**
     * Escribe los puntos en un fichero .tsp con el formato TSPLIB
     * y las coordenadas con 10 cifras decimales.
     *
     * @param ruta   ruta del fichero a crear, p. ej. "dataset567.tsp" o "Exhaustivo.tsp"
     * @param nombre lo que se pone en la línea NAME, p. ej. "dataset567"
     */
    //Se usa en la opcion 1 (datasetN.tsp) y en la opcion 3 (Exhaustivo.tsp, ExhaustivoPoda.tsp...)
    public static void escribir(String ruta, String nombre, ArrayList<Punto> puntos) throws Exception {
        // PrintWriter sobre FileWriter: crea el fichero (o lo sobrescribe si ya existe)
        try (PrintWriter pw = new PrintWriter(new FileWriter(ruta))) {
            pw.println("NAME: " + nombre);
            pw.println("TYPE: TSP");
            pw.println("COMMENT: " + nombre);
            pw.println("DIMENSION: " + puntos.size());
            pw.println("EDGE_WEIGHT_TYPE: EUC_2D");
            pw.println("NODE_COORD_SECTION");
            for (Punto p : puntos) {
                //Locale.US obliga a usar PUNTO decimal
                //%d = entero, %.10f = decimal con 10 cifras, %n = salto de línea
                pw.printf(Locale.US, "%d %.10f %.10f%n", p.getId(), p.getX(), p.getY());
            }
            pw.println("EOF");
        }
    }

    /**
     * Genera n puntos aleatorios y los guarda en "datasetN.tsp"
     *
     * @param carpeta carpeta donde guardarlo ("" = carpeta del proyecto)
     * @return los puntos generados, para poder cargarlos directamente en memoria
     */
    //Opcion 1 y opcion 2 con datos aleatorios: el enunciado pide guardar siempre el dataset generado
    public static ArrayList<Punto> crearAleatorio(int n, boolean mismaX, String carpeta) throws Exception {
        ArrayList<Punto> puntos = GeneradorPuntos.rellenarPuntos(n, mismaX);
        String nombre = "dataset" + n;   // p. ej. "dataset567"
        escribir(carpeta + nombre + ".tsp", nombre, puntos);
        return puntos;
    }
}
