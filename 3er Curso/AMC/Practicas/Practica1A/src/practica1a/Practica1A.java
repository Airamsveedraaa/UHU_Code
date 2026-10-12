/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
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

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {

        ArrayList<Punto> puntos = new ArrayList<Punto>();
        Random r = new Random(System.currentTimeMillis());
        //Generar 10 numeros de prueba
        for (int i = 0; i < 10; i++) {
            double numX = r.nextDouble();
            double numY = r.nextDouble();
            Punto pi = new Punto(numX, numY);
            puntos.add(pi);

        }

        //Debug mostrar todos los puntos para asegurarnos de distancia
        for (int i = 0; i < puntos.size(); i++) {
            System.out.println(puntos.get(i));

        }

        ParPuntos minimos1 = exhaustivo(puntos);
        ParPuntos minimos2 = exhaustivoMejorado(puntos);

        System.out.println("La distancia minima es aquella entre los puntos: " + minimos1.getP1() + " y " + minimos1.getP2());
        System.out.println("Con una distancia de: " + minimos1.getP1().distancia(minimos1.getP2()) + " unidades");

        System.out.println("La distancia minima es aquella entre los puntos: " + minimos2.getP1() + " y " + minimos2.getP2());
        System.out.println("Con una distancia de: " + minimos2.getP1().distancia(minimos2.getP2()) + " unidades");
    }

}
