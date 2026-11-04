/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica6;

import java.util.concurrent.Semaphore;

/**
 *
 * @author Airam
 */
public class Bajar implements Runnable{

    private Semaphore total,bajar;
    private final int id;
    private ElCanvas cv;
    
    public Bajar(Semaphore total, Semaphore bajar, int id,ElCanvas cv){
        
        this.total = total;
        this.bajar = bajar;
        this.id=id;
        this.cv=cv;
    }
    
    @Override
    public void run(){
        
        System.out.println("Soy el hilo tipo Bajar con id " + id + " y voy a intentar bajar...");
        try {
            cv.llegaBajar(id);
            bajar.acquire();
            total.acquire();
            cv.Bajar(id);
            Thread.sleep(2000);   
            cv.acabaBajar(id);
            total.release();
            bajar.release();
        } catch (InterruptedException ex) {
            System.getLogger(Bajar.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        System.out.println("Soy el hilo tipo Bajar con id " + id + " y ya he acabado");
        
    }
    
}
