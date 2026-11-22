/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica6;

import java.util.concurrent.Semaphore;

/**
 * Clase que simulará la escalera de bajada con hilos Runnable
 * @author Airam
 */
public class Bajar implements Runnable{

    private Semaphore total,bajar;
    private final int id;
    private ElCanvas cv;
    
    /**
     * Constructor parametrizado de la clase
     * @param total
     * @param bajar
     * @param id
     * @param cv 
     */
    public Bajar(Semaphore total, Semaphore bajar, int id,ElCanvas cv){
        
        this.total = total;
        this.bajar = bajar;
        this.id=id;
        this.cv=cv;
    }
    
    /**
     * Método sobrecargado que simula el comportamiento necesitado
     */
    @Override
    public void run(){
        
        System.out.println("Soy el hilo tipo Bajar con id " + id + " y voy a intentar bajar...");
        try {
            cv.llegaBajar(id); //pintar en cola de espera
            bajar.acquire();
            total.acquire(); //cojo huecos de los semaforos
            cv.Bajar(id); //pintar bajando
            Thread.sleep(2000);   
            cv.acabaBajar(id); //pintar fuera
            total.release();
            bajar.release(); //devolver huecos cogidos
        } catch (InterruptedException ex) {
            System.getLogger(Bajar.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        System.out.println("Soy el hilo tipo Bajar con id " + id + " y ya he acabado");
        
    }
    
}
