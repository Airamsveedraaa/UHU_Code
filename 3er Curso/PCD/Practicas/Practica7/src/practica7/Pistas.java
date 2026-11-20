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

    public synchronized char entraIndividual() throws InterruptedException {

        while (huecosIndi == 0 && (huecosDobles == 0 || esperaDoble > 0)) {
            wait();
        }
        if (huecosIndi != 0) {
            huecosIndi--;
            return 'I';
        } else {
            huecosDobles--;
            return 'D';
        }

    }

    public synchronized void saleIndividual(char tipo) {

        if (tipo == 'I') {
            huecosIndi++;
        } else {
            huecosDobles++;
        }
        notifyAll();

    }

    public synchronized void entraPareja() throws InterruptedException {

        esperaDoble++;
        while (huecosDobles == 0) {
            wait();
        }
        esperaDoble--;
        huecosDobles--;

    }

    public synchronized void salePareja() {

        huecosDobles++;
        notifyAll();
    }
}
