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
     * @param args the command line arguments
     * @throws java.lang.InterruptedException
     */
    public static void main(String[] args) throws InterruptedException, ExecutionException {

        //Threadpool
        ExecutorService individual = Executors.newFixedThreadPool(7); 
        ExecutorService pareja = Executors.newFixedThreadPool(5);
        Random r = new Random(System.currentTimeMillis());
        Pistas p = new Pistas();
        ArrayList<Future<Integer>> tiempoIndi = new ArrayList<>();

        for (int i = 0; i < 50; i++) {
            if(r.nextInt(1,101) <= 60){
                Individual indi = new Individual(p,i+1);
                tiempoIndi.add(individual.submit(indi));
            } 
            else{
                Pareja par = new Pareja(p,i+1);
                pareja.submit(par);
            }
            Thread.sleep(500);

        }

        //"apagar" el thp para que termine la ejecucion
        individual.shutdown(); 
        pareja.shutdown();

        int tiempoTotal=0;
        for (int i = 0; i < tiempoIndi.size(); i++) {
            tiempoTotal+= tiempoIndi.get(i).get();
        }
        
        System.out.println("Tiempo total de espera de los Individuales: " + (tiempoTotal/1000.0) + "s");
        
        System.out.println("Fin de la main");

    }

    /**
     * Threadpool limita la concurrencia a la cantidad de hilos que necesite
     * limita el num d hilos que atienden las tareas. Es un almacen de hilos con
     * una cola de tareas, coge el hilo1 y atiende la tarea1 y asi
     * sucesivamente. Cuando se vacie el threadpool de hilos disponibles, las
     * tareas se quedarán esperando por hilos disponibles. Cuando el hilo acaba
     * la tarea se manda de nuevo al "almacen" de hilos. un thp ademas hace que
     * los hilos devuelvan informacion
     */
}
