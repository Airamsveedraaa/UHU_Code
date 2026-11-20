/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica7;

import java.util.Random;
import java.util.concurrent.Callable;

/**
 *
 * @author Airam
 */
public class Individual implements Callable<Integer> {

    private final Pistas p;
    private final Random r = new Random();
    private final int id;
    private MiCanvas cv;

    public Individual(Pistas p, int id, MiCanvas cv) {
        this.p = p;
        this.id = id;
        this.cv = cv; 
    }

    @Override
    public Integer call() {
        int dormido = 0;
        try {

            System.out.println("Individual con id: " + id + " llega");
            char tipo = p.entraIndividual(id);
            System.out.println("Individual con id: " + id + " comienza a bajar");
            dormido = r.nextInt(3000, 5001);

            Thread.sleep(dormido);

            System.out.println("Individual con id: " + id + " sale");
            p.saleIndividual(id,tipo);

        } catch (InterruptedException ex) {
            System.getLogger(Individual.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        System.out.println("El individual " + id + " ha esperado: " + (dormido/1000.0) + "s");
        return dormido;

    }

}
