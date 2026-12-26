/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica8;

import java.util.ArrayList;
import java.util.Random;

/**
 *
 * @author Airam
 */
public class Generador {

    public static void main(String[] args) throws InterruptedException {
        Random r = new Random(System.currentTimeMillis());

        ArrayList<Thread> hilos = new ArrayList<>();
        
        MiFrame f = new MiFrame();
        MiCanvas cv = new MiCanvas();
        f.add(cv);
        
        f.setTitle("Practica 8 Concurrencia");
        f.setSize(920,780);
        f.setVisible(true);
        
        Equipamiento e = new Equipamiento(cv);

        System.out.println("Empiezan a llegar clientes...");
        for (int i = 0; i < 20; i++) {

            if (r.nextInt(1, 101) <= 60) {
                Thread es = new Esquis(i + 1, e);
                hilos.add(es);
                hilos.get(i).start();
            } else {
                Thread tab = new Thread(new Tabla(i + 1, e));
                hilos.add(tab);
                hilos.get(i).start();
            }
            Thread.sleep(r.nextInt(1000, 2001));

        }

        for (int i = 0; i < 20; i++) {
            hilos.get(i).join();

        }
        
        System.out.println("Todos los clientes han salido...");
    }

}
