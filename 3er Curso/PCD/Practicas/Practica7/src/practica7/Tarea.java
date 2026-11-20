/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica7;

import java.util.concurrent.Callable;

/**
 *
 * @author Airam
 */

//Callable hace lo mismo que Runnable pero permite devolver informacion desde el hilo
public class Tarea implements Callable<Integer> {

    private final int id;

    public Tarea(int id) {
        this.id = id;
    }

    @Override
    public Integer call() {
        for (int i = 0; i < 3; i++) {
            System.out.println("Soy la Tarea : " + id + " corriendo en el hilo: " + Thread.currentThread().getName());
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ex) {
                System.out.println("Me dicen que aborte...");;
            }
        }
        
        return id*1000;
    }

}
