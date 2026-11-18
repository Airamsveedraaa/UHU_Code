/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package practica7;

import java.util.ArrayList;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 *
 * @author Airam
 */
public class Practica7 {

    /**
     * @param args the command line arguments
     * @throws java.lang.InterruptedException
     */
    public static void main(String[] args) throws InterruptedException, ExecutionException {

        //Threadpool
        ExecutorService thp = Executors.newFixedThreadPool(3); //thp de 3 hilos , tamaño fijo que es el que necesitamos
        //con eso generamos la "bolsa" de 3 hilos esperando a tareas
        ArrayList<Future<Integer>> f = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            Tarea t = new Tarea(i + 1);
            f.add(thp.submit(t)); //lanzo la tarea t al thp para que la coja un hilo
            //aquui voy a recoger una referencia que apunte a donde estará el valor
            //para no tener que ir parando para recoger los valores

        }

        //"apagar" el thp para que termine la ejecucion
        thp.shutdown(); //forma 1, implica decirle al thp que no acepte mas tareas a partir de aqui
        //thp.shutdownNow(); //forma radical, intenta finalizar todo en ese momento
        //cualquier cosa pendiente se tira, lo que este haciendose se le tira una excepcion para que acabe
        //para recoger la informacion de un future se hace
        for (int i = 0; i < 5; i++) {
            int v = f.get(i).get();
            System.out.println("La informacion de la tarea " + (i+1) + " vale: " + v);
        }
        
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
