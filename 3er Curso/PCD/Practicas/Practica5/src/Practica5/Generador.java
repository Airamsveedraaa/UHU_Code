/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package Practica5;

import java.awt.Frame;
import java.util.ArrayList;
import java.util.Random;

/**
 *
 * @author Airam
 */
public class Generador {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws InterruptedException {
        
        //Inicializacion de variables y recursos
        Random r = new Random(System.currentTimeMillis());
        ArrayList<Thread> hilos = new ArrayList<>();
        
        ElFrame f = new ElFrame();
        ElCanvas cv = new ElCanvas();
        
        f.add(cv);
        f.setSize(1920,1080);
        f.setTitle("Practica 5 concurrencia");
        f.setVisible(true);
        
        
        PuntosVenta pVentas = new PuntosVenta(cv);

        
        //Creacion de 50 hilos tarjeta/efectivo
        for (int i = 0; i < 50; i++) {
            //70% seran tarjeta (n <= 70) y el resto efectivo
            int n = r.nextInt(1,101);
            if(n <= 70){
                Thread tarjeta = new Thread(new Tarjeta(i+1,pVentas));
                hilos.add(tarjeta);
                hilos.get(i).start();
            }
            else{
                Thread efectivo = new Efectivo(i+1,pVentas);
                hilos.add(efectivo);
                hilos.get(i).start();
            }
            
            Thread.sleep(r.nextInt(1000,2001));
            
        }
        
        //Esperar a que acaben los 50 hilos
        for (int i = 0; i < 50; i++) {
            hilos.get(i).join();
            
        }
        
        System.exit(0);
        
        
    }
    //de 4 puntos de ventas, 2 en efectivo y tarjeta
    // clientes que pagan con efectivo solo, y otros que pagan con tarjeta o efectivo
    //los de efectivo tienen prioridad total en sus puntos de venta
    //tarjeta entrara a estos puntos de venta siempre y cuando no haya efectivos
    //efectivos mediante hilos heredereos de thread
    //tarjeta extiende runnable
    //Generador sera el main con el frame y el canvas, lanza un array de 50 y espera a los 50
    //tarjeta con su run, va a querer pagar a secas, depende de que haya huecos, y si el punto es de efectivo que ademas no hayan efectivos esperando
    //primera aproximacion, sin prioridades, si hay sitio paga y listo
    //En frame creo canvas, luego puntodeventa para mandarle el canvas
    //creo hilos
    //espero hilos
    //acabo y me largo
    //el canvas tendra las colas (2 arrays de cubos pa dibujar) y mete/saca monigotes
    //los numeros a pintar se guardaran en arraylist
}
