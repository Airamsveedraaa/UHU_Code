/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica9;

import java.util.Random;

/**
 *
 * @author Airam
 */
public class Especial implements Runnable{

    private Random r = new Random(System.currentTimeMillis());
    private final int id;
    private Torno t;
    
    public Especial(int id, Torno t){
        this.id = id;
        this.t = t;
    }
    
    @Override
    public void run(){
        
        try {
            System.out.println("Soy el hilo ESPECIAL con id " + id + " y voy a pasar");
            int lateral = t.entraEspecial(id);
            Thread.sleep(r.nextInt(4000,6001));
            t.saleEspecial(id,lateral);
            System.out.println("Soy el hilo ESPECIAL con id " + id + " y me voy");
        } catch (InterruptedException ex) {
            System.getLogger(Especial.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        
    }
    
}
