package practica1a;

import java.util.ArrayList;
import java.util.Random;   // generador de números aleatorios de Java (el equivalente a rand() de C)

/**
 * Generación de puntos aleatorios sin repetidos.
 *
 * @author Airam
 * @author Laura
 */
public class GeneradorPuntos {

    //Un único Random para todo el programa
    private static final Random r = new Random();

    /**
     * @param n número de puntos a generar
     * @param mismaX true = PEOR CASO (todos con x = 1); false = CASO MEDIO
     */
    public static ArrayList<Punto> rellenarPuntos(int n, boolean mismaX) {
        ArrayList<Punto> puntos = new ArrayList<>(n);
        int num, den; //num: numerador, den: denominador
        double x, y, aux1;

        if (mismaX) { //PEOR CASO: todos los puntos en la misma vertical
            for (int i = 0; i < n; i++) {
                aux1 = r.nextInt(1000) + 7; //entre 7 y 1006
                y = aux1 / ((double) i + 1 + i * 0.100);
                num = r.nextInt(3);
                y += ((i % 500) - num * (r.nextInt(100)));
                x = 1;
                puntos.add(new Punto(i + 1, x, y)); //los ids empiezan en 1
            }
        } else { //CASO MEDIO: puntos repartidos por el plano
            for (int i = 0; i < n; i++) {
                num = r.nextInt(4000) + 1; //entre 1 y 4000
                den = r.nextInt(11) + 7; //entre 7 y 17
                x = num / ((double) den + 0.37); //división con decimales
                y = (r.nextInt(4000) + 1) / ((double) (r.nextInt(11) + 7) + 0.37);
                puntos.add(new Punto(i + 1, x, y));
            }
        }
        return puntos;
    }
}
