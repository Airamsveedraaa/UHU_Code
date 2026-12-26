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
public class Esquis extends Thread{

    private final int id;
    private Equipamiento e;
    private Random r = new Random();
    
    public Esquis(int id, Equipamiento e) {
    
        this.id = id;
        this.e = e;
    
    }
    
    @Override
    public void run(){
        
        try {
            System.out.println("Cliente ESQUIS con id " + id + " llega");
            e.entraBotasE(id);
            System.out.println("Cliente ESQUIS con id " + id + " cogiendo botas...");
            Thread.sleep(r.nextInt(2000,3001));
            System.out.println("Cliente ESQUIS con id " + id + " yendo a por el traje");
            e.entraTraje(id,'E');
            e.saleBotasE(id);
            System.out.println("Cliente ESQUIS con id " + id + " eligiendo traje...");
            Thread.sleep(r.nextInt(2000,3001));
            System.out.println("Cliente ESQUIS con id " + id + " yendo a por los Esquis");
            e.entraEsqui(id);
            e.saleTraje(id,'E');
            System.out.println("Cliente ESQUIS con id " + id + " cogiendo Esquis...");
            Thread.sleep(r.nextInt(2000,3001));
            e.saleEsqui(id);
            System.out.println("Cliente ESQUIS con id " + id + " ha salido a las pistas");
        } catch (InterruptedException ex) {
            System.getLogger(Esquis.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        
    }
    
}
