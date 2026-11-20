/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica7;

import java.util.Random;

/**
 *
 * @author Airam
 */
public class Pareja implements Runnable{

    private final Pistas p;
    private final Random r = new Random();
    private final int id;
    
    public Pareja(Pistas p, int id){
        this.p = p;
        this.id = id;
    }
    
    @Override
    public void run() {
        
        try {
            System.out.println("Pareja con id: " + id + " llega");
            p.entraPareja();
            System.out.println("Pareja con id: " + id + " comienza a bajar");
            
            Thread.sleep(r.nextInt(2000,4001));
            
            System.out.println("Pareja con id: " + id + " sale");
            p.salePareja();
        } catch (InterruptedException ex) {
            System.getLogger(Pareja.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }


    }
    
}
