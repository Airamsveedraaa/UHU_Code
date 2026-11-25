/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica8;

import java.util.Random;

/**
 *
 * @author Airam
 */
public class Tabla implements Runnable{

    private final int id;
    private Equipamiento e;
    private Random r = new Random();
    
    public Tabla(int id, Equipamiento e) {
    
        this.id = id;
        this.e = e;
    
    }

    @Override
    public void run(){
        
        try {
            System.out.println("Cliente TABLA con id " + id + " llega");
            e.entraBotasT(id);
            System.out.println("Cliente TABLA con id " + id + " cogiendo botas...");
            Thread.sleep(r.nextInt(2000,3001));
            System.out.println("Cliente TABLA con id " + id + " yendo a por el traje");
            e.entraTraje(id,'T');
            e.saleBotasT(id);
            System.out.println("Cliente TABLA con id " + id + " eligiendo traje...");
            Thread.sleep(r.nextInt(2000,3001));
            System.out.println("Cliente TABLA con id " + id + " yendo a por la Tabla");
            e.entraTabla(id);
            e.saleTraje(id,'E');
            System.out.println("Cliente TABLA con id " + id + " cogiendo Tabla...");
            Thread.sleep(r.nextInt(2000,3001));
            e.saleTabla(id);
            System.out.println("Cliente TABLA con id " + id + " ha salido a las pistas");
        } catch (InterruptedException ex) {
            System.getLogger(Tabla.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        
    }
    
}
