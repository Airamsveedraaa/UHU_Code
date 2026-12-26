/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica7;

/**
 * Clase que orquesta los trineos individuales y dobles
 * y llama al Canvas para pintar todo
 * @author Airam
 */
public class Pistas {

    private int huecosDobles = 2;
    private int huecosIndi = 4;
    private int esperaDoble = 0;
    private MiCanvas cv;
    
    /**
     * Constructor parametrizado para coger el canvas
     * @param cv 
     */
    public Pistas(MiCanvas cv){
        
        this.cv=cv;
        
    }

    /**
     * Método que mete trineos individuales en la cola correspondiente
     * @param id
     * @return
     * @throws InterruptedException 
     */
    public synchronized char entraIndividual(int id) throws InterruptedException {

        cv.llegaIndividual(new Elemento(id,'I')); //pintar en espera
        while (huecosIndi == 0 && (huecosDobles == 0 || esperaDoble > 0)) {
            //Si no hay hueco en individual y no hay hueco doble o alguien espera para doble, espera
            wait();
        }
        if (huecosIndi != 0) {
            //preferencia de ir a individual
            huecosIndi--;
            cv.bajaIndividual(new Elemento(id,'I')); //pintar en individual
            return 'I';
        } else {
            huecosDobles--;
            cv.bajaDobles(new Elemento(id,'I')); //pintar en doble
            return 'D';
        }

    }

    /**
     * Método que saca al trineo individual
     * @param id
     * @param tipo 
     */
    public synchronized void saleIndividual(int id,char tipo) {

        if (tipo == 'I') {
            //Lo saca de la pista individual
            cv.saleIndividual(new Elemento(id,'I'));
            huecosIndi++;
        } else {
            //Lo saca de la pista doble
            cv.saleDobles(new Elemento(id,'I'));
            huecosDobles++;
        }
        notifyAll();

    }

    /**
     * Método que mete trineos dobles en la pista
     * @param id
     * @throws InterruptedException 
     */
    public synchronized void entraPareja(int id) throws InterruptedException {

        cv.llegaDobles(new Elemento(id,'D')); //lo pinta en espera
        esperaDoble++;
        while (huecosDobles == 0) {
            //si no hay huecos dobles espera
            wait();
        }
        esperaDoble--;
        huecosDobles--;
        cv.bajaDobles(new Elemento(id,'D')); //lo pinta en la pista

    }

    /**
     * Método que saca el trineo doble
     * @param id 
     */
    public synchronized void salePareja(int id) {

        cv.saleDobles(new Elemento(id,'D')); //lo saca de la pista doble
        huecosDobles++;
        notifyAll();
    }
}
