/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package practica9;

import java.awt.Color;
import java.net.MalformedURLException;
import java.rmi.Naming;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.util.ArrayList;
import java.util.Random;

/**
 *
 * @author Airam
 */
public class Generador {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws InterruptedException, RemoteException, MalformedURLException {
        // TODO code application logic here
        ArrayList<Thread> hilos = new ArrayList<>();
        Random r = new Random(System.currentTimeMillis());
        
        MiFrame f = new MiFrame();
        MiCanvas cv = new MiCanvas();
        
        f.add(cv);
        f.setSize(920,780);
        f.setBackground(Color.CYAN);
        f.setTitle("Practica 9 Concurrencia");
        f.setVisible(true);
        
        Torno t = new Torno(cv);
        LocateRegistry.createRegistry(2026);
        Naming.rebind("rmi://localhost:2026/Tornos",  t);
        
        System.out.println("Hilos llegando...");
        for (int i = 0; i < 20; i++) {
            if(r.nextInt(1,101) <= 75){
                Thread n = new Normal(i+1,t);
                hilos.add(n);
                hilos.get(i).start();
            }
            else{
                Thread e = new Thread(new Especial(i+1,t));
                hilos.add(e);
                hilos.get(i).start();
            }
            Thread.sleep(r.nextInt(1000,2001));
            
        }
        
        for (int i = 0; i < 20; i++) {
            hilos.get(i).join();
            
        }
        System.out.println("Todos han pasado...");
    }
    
    /**
     * RMI, acceso remoto a los recursos para aplicaciones distribuidas
     * 
     */
    
}
