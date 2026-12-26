/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica6;

import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.Semaphore;

/**
 * Clase que orquestará la creación de semáforos e hilos
 * así como la finalización e inicio de la práctica
 * @author Airam
 */
public class Generador {
    
    
        public static void main(String[] args) throws InterruptedException {        
            //Semaforos
            Semaphore total = new Semaphore(7);
            Semaphore bajar = new Semaphore(4);
            Semaphore subir = new Semaphore(4);
            
            //Frame y canvas
            ElFrame f = new ElFrame();
            ElCanvas cv = new ElCanvas();
            
            f.setSize(1280, 720);
            f.setTitle("Practica 6 concurrencia");
            f.add(cv);
            f.setVisible(true);
            
            //Array de hilos
            ArrayList<Thread> hilos = new ArrayList<>();
            
            Random r  = new Random(System.currentTimeMillis());
            
            //Lanzar hilos
            System.out.println("Lanzando hilos...");
            for (int i = 0; i < 50; i++) {
                
                int num = r.nextInt(1,3);
                
                if(num==1){
                    Thread Subir = new Subir(total,subir,i+1,cv);
                    hilos.add(Subir);
                    hilos.get(i).start();
                }   
                else{
                    Thread Bajar = new Thread(new Bajar(total,bajar,i+1,cv));
                    hilos.add(Bajar);
                    hilos.get(i).start();
                }
                Thread.sleep(r.nextInt(1000,2001));
            }
            
            //Esperar a que acaben
            for (int i = 0; i < 50; i++) {
                hilos.get(i).join();
                
            }
            
            System.out.println("Todos han acabado...");
    }
}
