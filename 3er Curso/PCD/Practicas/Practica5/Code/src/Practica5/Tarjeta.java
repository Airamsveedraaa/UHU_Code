/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Practica5;

import java.util.Random;

/**
 *
 * @author Airam
 */
public class Tarjeta implements Runnable {

    private final int id;
    private PuntosVenta pVentas;
    private final Random r;

    public Tarjeta(int id, PuntosVenta pVentas) {
        this.r = new Random();
        this.id = id;
        this.pVentas = pVentas;
    }

    @Override
    public void run() {
        String l = "";
        System.out.println("Soy el Hilo tipo Tarjeta con id " + id);
        try {
            System.out.println("Soy el Hilo tipo tarjeta con id " + id + " y voy a intentar pagar");
            l = pVentas.pagaTarjeta(id);
            Thread.sleep(r.nextInt(2000, 4001));
            pVentas.saleTarjeta(id, l);
        } catch (InterruptedException ex) {
        }
        System.out.println("Soy el Hilo tipo tarjeta con id " + id + " y ya he pagado");

    }

}
