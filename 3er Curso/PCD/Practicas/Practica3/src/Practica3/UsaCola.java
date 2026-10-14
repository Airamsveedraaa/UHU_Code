/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package Practica3;

/**
 * Clase principal que hará uso de la cola llamando a sus métodos mediante hilos
 * @author Airam
 */
public class UsaCola {

    /**
     * Método principal que lanza el hilo productor y los hilos consumidores
     *
     * @param args
     * @throws InterruptedException ddebido a los join()
     */
    public static void main(String[] args) throws InterruptedException {
        ColaLenta c = new ColaLenta(10);
        Thread productor = new Productor(c);

        productor.start();
        productor.join();

        Thread consumidor1 = new Thread(new Consumidor(c));
        Thread consumidor2 = new Thread(new Consumidor(c));
        consumidor1.start();
        consumidor2.start();
        consumidor1.join();
        consumidor2.join();
    }
}
