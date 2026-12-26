/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Practica3;

import java.util.Random;

/**
 * Clase productor que tendrá el funcionamiento de acolar números a la cola mediante hilos
 * @author Airam
 */
public class Productor extends Thread {

    private ColaLenta lacola;

    /**
     * Constructor del Productor
     * @param lacola Objeto tipo ColaLenta usado para simular el comportamiento de la cola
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
     * Método que mediante hilos acolará números en la cola y mostrará el id del hilo y número acolado
     */
    public void producir() {

        Random r = new Random(System.currentTimeMillis());
        Thread h1 = Thread.currentThread();

        for (int i = 0; i < 101; i++) {
            float num = r.nextFloat(0,100);
            try {
                lacola.acola(num);
                System.out.println("Soy el hilo tipo A con id " + h1.threadId() + " y he introducido el numero : " + num + " en la cola.");
            } catch (Exception e) {
                System.out.println("Excepcion" + e.getMessage());
            }

        }
    }

}
