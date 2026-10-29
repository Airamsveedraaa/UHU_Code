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
    

    public synchronized String pagaTarjeta() throws InterruptedException {

        while (huecosEfectivo == 0 && huecosTarjeta == 0) {
            wait();
        }

        if (huecosTarjeta > 0) {
            huecosTarjeta--;
            return "t";
        } else {
            huecosEfectivo--;
            return "e";
        }
    }

    public synchronized void saleTarjeta(String l) {
        //irse
        if ("t".equals(l)) {
            huecosTarjeta++;
        } else {
            huecosEfectivo++;
        }
        notifyAll();
    }

    public synchronized void pagaEfectivo() throws InterruptedException {

        while (huecosEfectivo == 0) {
            wait();
        }
        huecosEfectivo--;
    }

    public synchronized void saleEfectivo() {
        //irse
        huecosEfectivo++;

        notifyAll();
    }

}
