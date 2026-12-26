package practica1a;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * Menu en modo texto con las 5 opciones del enunciado
 *
 * @author Airam
 * @author Laura
 */
public class MenuTexto {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        //Dataset cargado con la opcion 2 y que usa la opcion 3. Empieza vacio
        ArrayList<Punto> datos = new ArrayList<>();
        String nombreDataset = "";
        //Variables que usan varias opciones del switch
        int opcion;
        int n;
        boolean peor;

        do {
            System.out.println("\n1. Crear fichero .tsp aleatorio");
            System.out.println("2. Cargar dataset");
            System.out.println("3. Comprobar estrategias");
            System.out.println("4. Comparar todas las estrategias");
            System.out.println("5. Comparar 2 estrategias");
            System.out.println("0. Salir");
            System.out.print("Opcion: ");
            opcion = sc.nextInt();
            //nextInt deja el salto de linea sin leer
            sc.nextLine();

            switch (opcion) {
                case 1:
                    System.out.print("Numero de puntos: ");
                    n = sc.nextInt();
                    sc.nextLine();
                    peor = preguntarPeorCaso(sc);
                    try {
                        FicheroTSP.crearAleatorio(n, peor, "");
                        System.out.println("Creado dataset" + n + ".tsp");
                    } catch (Exception e) {
                        System.out.println("No se ha podido crear el fichero: " + e.getMessage());
                    }
                    break;

                case 2:
                    System.out.print("Nombre del fichero .tsp (vacio para generar uno aleatorio): ");
                    String nombre = sc.nextLine().trim();
                    try {
                        if (nombre.isEmpty()) {
                            System.out.print("Numero de puntos: ");
                            n = sc.nextInt();
                            sc.nextLine();
                            peor = preguntarPeorCaso(sc);
                            //crearAleatorio guarda datasetN.tsp y devuelve los puntos
                            datos = FicheroTSP.crearAleatorio(n, peor, "");
                            nombreDataset = "dataset" + n + ".tsp";
                        } else {
                            datos = FicheroTSP.leer(nombre);
                            nombreDataset = nombre;
                        }
                        System.out.println("Cargado " + nombreDataset + " con " + datos.size() + " puntos");
                    } catch (Exception e) {
                        System.out.println("No se ha podido cargar: " + e.getMessage());
                    }
                    break;

                //Las opciones 3, 4 y 5 solo llaman a Estrategias, que devuelve la tabla ya hecha
                case 3:
                    if (datos.size() < 2) {
                        System.out.println("Primero carga un dataset (opcion 2)");
                    } else {
                        System.out.println(Estrategias.comprobar(datos, nombreDataset));
                    }
                    break;

                case 4:
                    peor = preguntarPeorCaso(sc);
                    //medirTiempos hace las mediciones y tablaTiempos las convierte en texto
                    System.out.println(Estrategias.tablaTiempos(Estrategias.medirTiempos(peor), peor));
                    break;

                case 5:
                    for (int i = 0; i < 4; i++) {
                        System.out.println((i + 1) + ". " + Estrategias.NOMBRES[i]);
                    }
                    //Se resta 1 porque el usuario escribe de 1 a 4 y las posiciones van de 0 a 3
                    System.out.print("Primera estrategia: ");
                    int e1 = sc.nextInt() - 1;
                    System.out.print("Segunda estrategia: ");
                    int e2 = sc.nextInt() - 1;
                    sc.nextLine();
                    if (e1 < 0 || e1 > 3 || e2 < 0 || e2 > 3 || e1 == e2) {
                        System.out.println("Tienen que ser dos estrategias distintas del 1 al 4");
                    } else {
                        peor = preguntarPeorCaso(sc);
                        System.out.println(Estrategias.compararDos(e1, e2, peor));
                    }
                    break;

                case 0:
                    System.out.println("Fin del programa");
                    break;

                default:
                    System.out.println("Opcion no valida");
            }
        } while (opcion != 0);
    }

    //Metodo aparte porque la misma pregunta se repite en las opciones 1, 2, 4 y 5
    //true si se contesta s: peor caso, todos los puntos con la misma x
    private static boolean preguntarPeorCaso(Scanner sc) {
        System.out.print("Peor caso, todos los puntos con la misma x? (s/n): ");
        return sc.nextLine().trim().equalsIgnoreCase("s");
    }
}
