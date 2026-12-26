/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica7;

import java.util.Random;

/**
 * Clase que simulará el comportamiento de los trineos dobles mediante 
 * hilos Runnable
 * @author Airam
 */
public class Pareja implements Runnable{

    private final Pistas p;
    private final Random r = new Random();
    private final int id;
    private MiCanvas cv;
    
    /**
     * Constructor parametrizado de la clase
     * @param p
     * @param id
     * @param cv 
     */
    public Pareja(Pistas p, int id, MiCanvas cv){
        this.p = p;
        this.id = id;
        this.cv = cv;
    }
    
    /**
     * Método run sobrecargado para que simule el comportamiento del hilo 
     * que necesitamos
     */
    @Override
    public void run() {
        
        try {
            System.out.println("Pareja con id: " + id + " llega");
            p.entraPareja(id);
            System.out.println("Pareja con id: " + id + " comienza a bajar");
            
            Thread.sleep(r.nextInt(2000,4001));
            
            System.out.println("Pareja con id: " + id + " sale");
            p.salePareja(id);
        } catch (InterruptedException ex) {
            System.getLogger(Pareja.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }


    }
    
}
