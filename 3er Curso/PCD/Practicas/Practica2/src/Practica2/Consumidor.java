/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Practica2;


/**
 * Clase consumidor que hara el funcionamiento de desacolar numeros mediante hilos
 * @author Airam
 */
public class Consumidor implements Runnable {

    private ColaLenta lacola;

    /**
     * 
     * @param lacola Objeto tipo ColaLenta que usaremos en consumir para simular la cola     
     */
    public Consumidor(ColaLenta lacola) {
        this.lacola = lacola;
    }

    /**
     * Metodo run que llamará al método consumir
     */
    @Override
    public void run() {
        consumir();
    }

    /**
     * Método que mediante hilos desacolará números de la cola y mostrará el id del hilo y número desacolado
     */
    public void consumir() {
        for (int i = 0; i < 10; i++) {
            Thread h1 = Thread.currentThread();
            try {
                System.out.println("Soy el hilo tipo B con id " + h1.threadId() + " y he desacolado el número : " + lacola.desacola() + " de la cola.");
            } catch (Exception e) {
                System.out.println("Excepcion" + e.getMessage());
            }

        }
    }

}
