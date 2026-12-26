/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package practica7;

import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 *
 * @author Airam
 */
public class Generador {

    /**
     * Clase Principal que orquestará la creació de threadpools así como 
     * la recolección de valores Future y la finalización de los threadpools.
     * @param args the command line arguments
     * @throws java.lang.InterruptedException
     */
    public static void main(String[] args) throws InterruptedException, ExecutionException {

        //Threadpools y Futures
        ExecutorService individual = Executors.newFixedThreadPool(7); 
        ExecutorService pareja = Executors.newFixedThreadPool(5);
        Random r = new Random(System.currentTimeMillis());
        ArrayList<Future<Integer>> tiempoIndi = new ArrayList<>();
        ArrayList<Future<?>> Dobles = new ArrayList<>();
        
        //Frame y Canvas
        MiFrame f = new MiFrame();
        MiCanvas cv = new MiCanvas();
        Pistas p = new Pistas(cv);

        
        f.add(cv);
        f.setTitle("Practica 7 Concurrencia");
        f.setSize(920,780);
        f.setVisible(true);

        //Añadir tareas a los threadpools
        for (int i = 0; i < 50; i++) {
            if(r.nextInt(1,101) <= 60){
                Individual indi = new Individual(p,i+1,cv);
                tiempoIndi.add(individual.submit(indi));
            } 
            else{
                Pareja par = new Pareja(p,i+1,cv);
                Dobles.add(pareja.submit(par));
            }
            Thread.sleep(500);

        }

        //"apagar" los threadpools para que termine la ejecucion
        individual.shutdown(); 
        pareja.shutdown();

        //recoger los futures de individual
        int tiempoTotal=0;
        for (int i = 0; i < tiempoIndi.size(); i++) {
            tiempoTotal+= tiempoIndi.get(i).get();
        }
        
        //usar Futures.get() para que main finalice después de las tareas
        for (int i = 0; i < Dobles.size(); i++) {
            Dobles.get(i).get();
            
        }
        
        System.out.println("Tiempo total de espera de los Individuales: " + (tiempoTotal/1000.0) + "s");
        
        System.out.println("Fin de la main");

    }

}
