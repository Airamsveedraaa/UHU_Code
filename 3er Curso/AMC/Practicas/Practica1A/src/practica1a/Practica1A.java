/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package practica1a;

/**
 *
 * @author Airam
 */
public class Practica1A {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        Punto p0 = new Punto(0, 0);
        Punto p1 = new Punto(4, 3);

        double d = p0.distancia(p1);

        System.out.println("Distancia: " + d);
    }

}
