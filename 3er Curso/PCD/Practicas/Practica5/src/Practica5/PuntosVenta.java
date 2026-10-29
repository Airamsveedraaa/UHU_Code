/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Practica5;


/**
 *
 * @author Airam
 */
public class PuntosVenta {

    private int huecosTarjeta = 2;
    private int huecosEfectivo = 2;
    private int esperaEfectivo = 0;
    private final ElCanvas cv;

    public PuntosVenta(ElCanvas cv) {

        this.cv = cv;
    }

    public synchronized String pagaTarjeta(int id) throws InterruptedException {
      
        cv.llegaTarjeta(new Elemento(id, "t"));
        while (huecosTarjeta == 0 && (huecosEfectivo == 0 || esperaEfectivo > 0)) {
            wait();
        }

        if (huecosTarjeta > 0) {
            cv.pagaTarjeta(new Elemento(id, "t"));
            huecosTarjeta--;
            return "t";
        } else {
            cv.pagaEfectivo(new Elemento(id, "t"));
            huecosEfectivo--;
            return "e";
        }
    }

    public synchronized void saleTarjeta(int id, String l) {
        //irse
        if ("t".equals(l)) {
            cv.saleTarjeta(new Elemento(id, "t"));
            huecosTarjeta++;
        } else {
            cv.saleEfectivo(new Elemento(id, "t"));
            huecosEfectivo++;
        }
        notifyAll();
    }

    public synchronized void pagaEfectivo(int id) throws InterruptedException {
        
        cv.llegaEfectivo(new Elemento(id, "e"));
        esperaEfectivo++;
        while (huecosEfectivo == 0) {
            wait();
        }
        cv.pagaEfectivo(new Elemento(id, "e"));
        esperaEfectivo--;
        huecosEfectivo--;
    }

    public synchronized void saleEfectivo(int id) {
        //irse
        cv.saleEfectivo(new Elemento(id, "e"));

        huecosEfectivo++;

        notifyAll();
    }

}
