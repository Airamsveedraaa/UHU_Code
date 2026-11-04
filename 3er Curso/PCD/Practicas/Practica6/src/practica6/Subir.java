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
public class Subir extends Thread{
    
    private Semaphore total,subir;
    private final int id;
    private ElCanvas cv;
    
    public Subir(Semaphore total,Semaphore subir,int id,ElCanvas cv){
        
        this.total=total;
        this.subir=subir;
        this.id=id;
        this.cv=cv;
    }
    
    @Override
    public void run(){
        
        System.out.println("Soy el hilo tipo Subir con id " + id + " y voy a intentar subir...");
        try {
            cv.llegaSubir(id);
            subir.acquire();
            total.acquire();
            cv.Subir(id);
            Thread.sleep(2000);            
            cv.acabaSubir(id);
            total.release();
            subir.release();
        } catch (InterruptedException ex) {
            System.getLogger(Subir.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        System.out.println("Soy el hilo tipo Subir con id " + id + " y ya he acabado");
        
    }
    
}
