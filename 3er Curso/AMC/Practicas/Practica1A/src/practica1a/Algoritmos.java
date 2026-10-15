/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica1a;

import java.util.ArrayList;

/**
 *
 * @author Airam
 * @author Laura
 */
public class Algoritmos {

    public static ParPuntos exhaustivo(ArrayList<Punto> puntos) {
        if (puntos.size() < 2 || puntos == null) {
            return null;
        }

        //Distancia minima inicial a max para que se cumpla condicion
        double distanciaMin = Double.MAX_VALUE;
        //Suponemos 0 y 1 los mas cercanos inicialmente
        ParPuntos minimos = new ParPuntos(puntos.get(0), puntos.get(1));
        for (int i = 0; i < puntos.size() - 1; i++) {
            for (int j = i + 1; j < puntos.size(); j++) {
                double distanciaActual = puntos.get(i).distancia(puntos.get(j));
                if (distanciaActual < distanciaMin) {
                    distanciaMin = distanciaActual;
                    minimos.setP1(puntos.get(i));
                    minimos.setP2(puntos.get(j));
                }
            }

        }

        return minimos;
    }

    public static ParPuntos exhaustivoMejorado(ArrayList<Punto> puntos) {

        if (puntos.size() < 2 || puntos == null) {
            return null;
        }

        double distanciaMin = Double.MAX_VALUE;
        ParPuntos minimos = new ParPuntos(puntos.get(0), puntos.get(1));
        heapSort(puntos);
        for (int i = 0; i < puntos.size() - 1; i++) {
            int j = i + 1;
            while (j < puntos.size() && (puntos.get(j).getX() - puntos.get(i).getX() < distanciaMin)) {

                double distanciaActual = puntos.get(i).distancia(puntos.get(j));
                if (distanciaActual < distanciaMin) {
                    distanciaMin = distanciaActual;
                    minimos.setP1(puntos.get(i));
                    minimos.setP2(puntos.get(j));
                }
                j++;
            }

        }
        return minimos;
    }

    public static void heapSort(ArrayList<Punto> puntos) {
        int n = puntos.size();

        // Fase 1: construir el montículo de máximos
        for (int i = n / 2 - 1; i >= 0; i--) {
            hundir(puntos, i, n);
        }

        // Fase 2: sacar el mayor al final y encoger el montículo
        for (int fin = n - 1; fin > 0; fin--) {
            intercambiar(puntos, 0, fin);
            hundir(puntos, 0, fin);
        }
    }

    private static void hundir(ArrayList<Punto> puntos, int i, int tam) {
        while (true) {
            int izq = 2 * i + 1;
            int der = 2 * i + 2;
            int mayor = i;

            if (izq < tam && puntos.get(izq).getX() > puntos.get(mayor).getX()) {
                mayor = izq;
            }
            if (der < tam && puntos.get(der).getX() > puntos.get(mayor).getX()) {
                mayor = der;
            }
            if (mayor == i) {
                return;
            }
            intercambiar(puntos, i, mayor);
            i = mayor;
        }
    }

    private static void intercambiar(ArrayList<Punto> puntos, int a, int b) {
        Punto aux = puntos.get(a);
        puntos.set(a, puntos.get(b));
        puntos.set(b, aux);
    }

}
