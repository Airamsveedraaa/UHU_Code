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
public class Efectivo extends Thread{

    private final int id;
    private PuntosVenta pVentas;
    Random r ;

    public Efectivo(int id, PuntosVenta pVentas) {
        this.id=id;
        this.pVentas= pVentas;
        this.r = new Random();
    }
    
    @Override
    public void run(){
        
        System.out.println("Soy el Hilo tipo Efectivo con id " + id);
         try {
            System.out.println("Soy el Hilo tipo Efectivo con id " + id + " y voy a intentar pagar");
            pVentas.pagaEfectivo(id);
            Thread.sleep(r.nextInt(3000, 5001));
            pVentas.saleEfectivo(id);
        } catch (InterruptedException ex) {
        }
        System.out.println("Soy el Hilo tipo Efectivo con id " + id + " y ya he pagado");

        
    }
    
}
