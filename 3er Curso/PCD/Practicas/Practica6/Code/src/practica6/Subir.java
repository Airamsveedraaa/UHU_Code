/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica6;

import java.util.concurrent.Semaphore;

/**
 * Clase que simulará la escalera de bajada con Threads
 * @author Airam
 */
public class Subir extends Thread{
    
    private Semaphore total,subir;
    private final int id;
    private ElCanvas cv;
    
    /**
     * Constructor parametrizado de la clase
     * @param total
     * @param subir
     * @param id
     * @param cv 
     */
    public Subir(Semaphore total,Semaphore subir,int id,ElCanvas cv){
        
        this.total=total;
        this.subir=subir;
        this.id=id;
        this.cv=cv;
    }
    
    /**
     * Método run sobrecargado para implementar comportamiento de los hilos
     */
    @Override
    public void run(){
        
        System.out.println("Soy el hilo tipo Subir con id " + id + " y voy a intentar subir...");
        try {
            cv.llegaSubir(id); //pintar en cola de subir
            subir.acquire();
            total.acquire(); //coger huecos
            cv.Subir(id); //pintar subiendo
            Thread.sleep(2000);            
            cv.acabaSubir(id); //quitar del canvas
            total.release();
            subir.release(); //liberar huecos
        } catch (InterruptedException ex) {
            System.getLogger(Subir.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        System.out.println("Soy el hilo tipo Subir con id " + id + " y ya he acabado");
        
    }
    
}
