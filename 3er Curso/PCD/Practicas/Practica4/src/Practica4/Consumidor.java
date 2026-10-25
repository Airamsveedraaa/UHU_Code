/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Practica4;

import java.util.Random;

/**
 * Clase consumidor que hara el funcionamiento de desacolar numeros mediante
 * hilos
 *
 * @author Airam
 */
public class Consumidor extends Thread {

    private ColaLenta lacola;
    private Random r;

    /**
     *
     * @param lacola Objeto tipo ColaLenta que usaremos en consumir para simular
     * la cola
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
     * Método que mediante hilos desacolará números de la cola y mostrará el id
     * del hilo y número desacolado
     */
    public void consumir() {
        Thread h1 = Thread.currentThread();
        Random r = new Random();
        try {
            for (int i = 0; i < 15; i++) {
                int dormir = r.nextInt(1000, 3001);
                System.out.println("Soy el hilo tipo Consumidor con id " + h1.threadId() + " y he sacado el numero : " + lacola.desacola() +" de la cola.");
                Thread.sleep(dormir);
            }
        } catch (Exception e) {
            System.out.println("El hilo " + this.threadId() + " desiste: " + e.getMessage());
        } finally {
            lacola.finalizar(); //al terminar, avisa a los productores que esperan hueco para que finalicen
        }
    }

}
