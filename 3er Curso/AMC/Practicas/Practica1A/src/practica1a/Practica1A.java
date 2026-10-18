package practica1a;

import java.util.ArrayList;
import java.util.Random;
import static practica1a.Algoritmos.exhaustivo;
import static practica1a.Algoritmos.exhaustivoMejorado;

/**
 *
 * @author Airam
 * @author Laura
 */
  

    public class Practica1A {

        private static int pruebas = 0;
        private static int fallos = 0;

        /**
         * @param args the command line arguments
         */
        public static void main(String[] args) {
        System.out.println (
                

        "== Casos pequenos ==");
        probar(
                

        "2 puntos", lista(0, 0, 1, 1), true);
        probar(
                

        "3 puntos", lista(0, 0, 5, 5, 5.5, 5), true);
        probar(
                

        "4 puntos", lista(0, 0, 1, 0, 10, 10, 10, 10.5), true);
        // El par (4.9,5)-(5.1,5) queda uno a cada lado: solo lo encuentra la franja
        probar(
                

        "par que cruza la linea", lista(0, 0, 2, 8, 4.9, 5, 5.1, 5, 8, 0, 9, 9), true);
        probar(
                

        "todos en la misma X", lista(1, 0, 1, 5, 1, 2, 1, 2.3, 1, 9, 1, 7), true);
        // dmin = 0 -> la franja queda vacia
        probar(
                

        "dos puntos repetidos", lista(0, 0, 3, 3, 7, 1, 3, 3, 9, 9), true);

        System.out.println (
                

        "\n== Entradas no validas ==");
        comprobar(
                

        "null devuelve null", Algoritmos.DivideYVenceras(null) == null);
        comprobar(
                

        "1 punto devuelve null", Algoritmos.DivideYVenceras(lista(1, 1)) == null);

        System.out.println (
                

        "\n== Aleatorios, caso medio (solo se muestran fallos) ==");
        for (int n = 4; n <= 60; n++) {
            for (int rep = 0; rep < 20; rep++) {
                probar("medio n=" + n, GeneradorPuntos.rellenarPuntos(n, false), false);
            }
        }
        for (int n : new int[]{200, 500, 1500, 5000}) {
            for (int rep = 0; rep < 5; rep++) {
                probar("medio n=" + n, GeneradorPuntos.rellenarPuntos(n, false), false);
            }
        }

        System.out.println (
                

        "\n== Aleatorios, peor caso (misma X) ==");
        for (int n : new int[]{4, 5, 10, 200, 1500}) {
            probar("peor n=" + n, GeneradorPuntos.rellenarPuntos(n, true), true);
        }

        System.out.println (
                

        "\n== Ficheros TSP ==");
        for (String f : new String[]{"berlin52.tsp", "ch130.tsp", "ch150.tsp", "d493.tsp", "d657.tsp"}) {
            try {
                probar(f, FicheroTSP.leer(f), true);
            } catch (Exception e) {
                System.out.println("No se pudo leer " + f + ": " + e);
            }
        }

        System.out.println (
                
    

    "\n" + (pruebas - fallos) + "/" + pruebas + " pruebas correctas");
    }

    // Ejecuta los 3 algoritmos, cada uno con su propia copia, y compara las distancias
    private static void probar(String nombre, ArrayList<Punto> puntos, boolean mostrar) {
        pruebas++;
        try {
            ParPuntos e = Algoritmos.exhaustivo(new ArrayList<>(puntos));
            ParPuntos p = Algoritmos.exhaustivoMejorado(new ArrayList<>(puntos));
            ArrayList<Punto> copiaDyV = new ArrayList<>(puntos);
            ParPuntos d = Algoritmos.DivideYVenceras(copiaDyV);

            double de = dist(e), dp = dist(p), dd = dist(d);
            boolean ordenada = ordenadaPorX(copiaDyV);

            if (iguales(de, dp) && iguales(de, dd) && ordenada) {
                if (mostrar) {
                    System.out.printf("OK     %-25s %.8f%n", nombre, de);
                }
            } else {
                fallos++;
                System.out.printf("FALLO  %-25s exh=%.8f poda=%.8f dyv=%.8f ordenadaX=%b%n",
                        nombre, de, dp, dd, ordenada);
            }
        } catch (Throwable t) {   // Throwable para capturar tambien StackOverflowError
            fallos++;
            System.out.println("FALLO  " + nombre + " -> " + t);
        }
    }

    private static void comprobar(String nombre, boolean ok) {
        pruebas++;
        if (!ok) {
            fallos++;
        }
        System.out.println((ok ? "OK     " : "FALLO  ") + nombre);
    }

    private static double dist(ParPuntos par) {
        return par == null ? -1 : par.getP1().distancia(par.getP2());
    }

    private static boolean iguales(double a, double b) {
        return Math.abs(a - b) < 1e-9;
    }

    private static boolean ordenadaPorX(ArrayList<Punto> puntos) {
        for (int i = 1; i < puntos.size(); i++) {
            if (puntos.get(i - 1).getX() > puntos.get(i).getX()) {
                return false;
            }
        }
        return true;
    }

    // lista(x1, y1, x2, y2, ...) -> ArrayList de puntos con ids 1, 2, 3...
    private static ArrayList<Punto> lista(double... c) {
        ArrayList<Punto> puntos = new ArrayList<>();
        for (int i = 0; i < c.length; i += 2) {
            puntos.add(new Punto(i / 2 + 1, c[i], c[i + 1]));
        }
        return puntos;
    }
}
