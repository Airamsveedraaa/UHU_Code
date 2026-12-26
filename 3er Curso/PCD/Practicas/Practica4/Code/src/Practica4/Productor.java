/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Practica4;

import java.util.Random;

/**
 * Clase productor que tendrá el funcionamiento de acolar números a la cola
 * mediante hilos
 *
 * @author Airam
 */
public class Productor extends Thread {

    private ColaLenta lacola;
    private Random r;

    /**
     * Constructor del Productor
     *
     * @param lacola Objeto tipo ColaLenta usado para simular el comportamiento
     * de la cola
     */
    public Productor(ColaLenta lacola) {
        this.lacola = lacola;
    }

    /**
     * Metodo run que llamará a producir
     */
    @Override
    public void run() {
        producir();
    }

    /**
     * Método que mediante hilos acolará números en la cola y mostrará el id del
     * hilo y número acolado
     */
    public void producir() {

        Thread h1 = Thread.currentThread();
        Random r = new Random();

        try {
            for (int i = 0; i < 15; i++) {
                float num = r.nextFloat(0, 100);
                int dormir = r.nextInt(1000, 3001);
                lacola.acola(num);
                System.out.println("Soy el hilo tipo Productor con id " + h1.threadId() + " y he introducido el numero : " + num + " en la cola.");
                Thread.sleep(dormir);
            }
        } catch (Exception e) {
            System.out.println("El hilo " + this.threadId() + " desiste: " + e.getMessage());
        }

    }
}
