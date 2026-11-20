/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica7;

/**
 *
 * @author Airam
 */
public class Pistas {

    private int huecosDobles = 2;
    private int huecosIndi = 4;
    private int esperaDoble = 0;
    private MiCanvas cv;
    
    public Pistas(MiCanvas cv){
        
        this.cv=cv;
        
    }

    public synchronized char entraIndividual(int id) throws InterruptedException {

        cv.llegaIndividual(new Elemento(id,'I'));
        while (huecosIndi == 0 && (huecosDobles == 0 || esperaDoble > 0)) {
            wait();
        }
        if (huecosIndi != 0) {
            huecosIndi--;
            cv.bajaIndividual(new Elemento(id,'I'));
            return 'I';
        } else {
            huecosDobles--;
            cv.bajaDobles(new Elemento(id,'I'));
            return 'D';
        }

    }

    public synchronized void saleIndividual(int id,char tipo) {

        if (tipo == 'I') {
            cv.saleIndividual(new Elemento(id,'I'));
            huecosIndi++;
        } else {
            cv.saleDobles(new Elemento(id,'I'));
            huecosDobles++;
        }
        notifyAll();

    }

    public synchronized void entraPareja(int id) throws InterruptedException {

        cv.llegaDobles(new Elemento(id,'D'));
        esperaDoble++;
        while (huecosDobles == 0) {
            wait();
        }
        esperaDoble--;
        huecosDobles--;
        cv.bajaDobles(new Elemento(id,'D'));

    }

    public synchronized void salePareja(int id) {

        cv.saleDobles(new Elemento(id,'D'));
        huecosDobles++;
        notifyAll();
    }
}
