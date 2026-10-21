/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package ejemplop4;

/**
 *
 * @author Airam
 */
public class EjemploP4 {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws InterruptedException {
        // TODO code application logic here

        Thread[] hilos = new Thread[5];
        Ordenador o = new Ordenador(0);

        for (int i = 0; i < 5; i++) {
            hilos[i] = new Hilo(i,o); //creo 5 hilos

        }
        
        for (int i = 0; i < 5; i++) {
            hilos[i].start(); //lanzo 5
        }
        
        for (int i = 0; i < 5; i++) {
            hilos[i].join(); //espero los 5
            
        }

    }

}
