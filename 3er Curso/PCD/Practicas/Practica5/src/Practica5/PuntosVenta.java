/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Practica5;

import java.awt.Canvas;

/**
 *
 * @author Airam
 */
public class PuntosVenta {

    private int huecosTarjeta = 2;
    private int huecosEfectivo = 2;
    private int esperaEfectivo = 0;
    private final ElCanvas cv;

    public PuntosVenta(ElCanvas cv){
        
        this.cv = cv;
    }
    
    
    public synchronized String pagaTarjeta() throws InterruptedException {

        while (huecosTarjeta == 0 && (huecosEfectivo == 0 || esperaEfectivo > 0)) {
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
        
        esperaEfectivo++;
        while (huecosEfectivo == 0) {
            wait();
        }
        esperaEfectivo--;
        huecosEfectivo--;
    }

    public synchronized void saleEfectivo() {
        //irse
        huecosEfectivo++;

        notifyAll();
    }

}
