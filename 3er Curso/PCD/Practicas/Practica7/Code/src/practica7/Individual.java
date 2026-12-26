/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica7;

import java.util.Random;
import java.util.concurrent.Callable;

/**
 *Clase que simulará el comportamiento de los trineos individuales
 * por medio de hilos Callable<Integer>
 * @author Airam
 */
public class Individual implements Callable<Integer> {

    private final Pistas p;
    private final Random r = new Random();
    private final int id;
    private MiCanvas cv;

    /**
     * Constrructor parametrizado de la clase
     * @param p
     * @param id
     * @param cv 
     */
    public Individual(Pistas p, int id, MiCanvas cv) {
        this.p = p;
        this.id = id;
        this.cv = cv; 
    }

    /**
     * Método call sobrecargado para que devuelva un Integer y simule 
     * el comportamiento de los hilos
     * @return tiempo que pasa el hilo "bajando" por la pista
     */
    @Override
    public Integer call() {
        int dormido = 0;
        try {

            System.out.println("Individual con id: " + id + " llega");
            char tipo = p.entraIndividual(id); //cojo el tipo de pista a la que entra 
            System.out.println("Individual con id: " + id + " comienza a bajar");
            dormido = r.nextInt(3000, 5001);

            Thread.sleep(dormido); //duermo el tiempo calculado

            System.out.println("Individual con id: " + id + " sale");
            p.saleIndividual(id,tipo); //salgo de la pista recogida antes

        } catch (InterruptedException ex) {
            System.getLogger(Individual.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        System.out.println("El individual " + id + " ha esperado: " + (dormido/1000.0) + "s");
        return dormido;

    }

}
