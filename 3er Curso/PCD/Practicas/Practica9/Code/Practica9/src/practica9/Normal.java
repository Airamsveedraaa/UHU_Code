/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica9;

import java.rmi.RemoteException;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Airam
 */
public class Normal extends Thread{
    
    private Random r = new Random(System.currentTimeMillis());
    private final int id;
    private Torno t;
    
    public Normal(int id, Torno t){
        this.id = id;
        this.t = t;
    }
    
    @Override
    public void run(){
        
        try {
            System.out.println("Soy el hilo NORMAL con id " + id + " y voy a pasar");
            int torno = 0;
            try {
                torno = t.entraNormal(id);
            } catch (RemoteException ex) {
                Logger.getLogger(Normal.class.getName()).log(Level.SEVERE, null, ex);
            }
            Thread.sleep(r.nextInt(3000,5001));
            try {
                t.saleNormal(id,torno);
            } catch (RemoteException ex) {
                Logger.getLogger(Normal.class.getName()).log(Level.SEVERE, null, ex);
            }
            System.out.println("Soy el hilo NORMAL con id " + id + " y me voy");
        } catch (InterruptedException ex) {
            System.getLogger(Normal.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        
    }
    
}
