/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Practica5;

import java.awt.Canvas;
import java.util.ArrayList;

/**
 *
 * @author Airam
 */
public class ElCanvas extends Canvas {

    //Arrays de colas de espera y de pago
    private ArrayList<Elemento> colaTarjeta = new ArrayList<>();
    private ArrayList<Elemento> colaEfectivo = new ArrayList<>();
    private ArrayList<Elemento> pagaTarjeta = new ArrayList<>();
    private ArrayList<Elemento> pagaEfectivo = new ArrayList<>();

    private Elemento e;

    public synchronized void llegaTarjeta(Elemento elem) {

        Elemento e = new Elemento(elem.getId(), elem.getTipo());
        colaTarjeta.add(e);
        repaint();

    }

    public synchronized void llegaEfectivo(Elemento elem) {

        Elemento e = new Elemento(elem.getId(), elem.getTipo());
        colaEfectivo.add(e);
        repaint();

    }

    public synchronized void pagaTarjeta(Elemento elem) {

        Elemento e = new Elemento(elem.getId(), elem.getTipo());
        colaTarjeta.remove(e);
        pagaTarjeta.add(e);
        repaint();

    }

    public synchronized void pagaEfectivo(Elemento elem) {

        Elemento e = new Elemento(elem.getId(), elem.getTipo());

        if ("t".equals(e.getTipo())) {
            colaTarjeta.remove(e);
        } else {
            colaEfectivo.remove(e);
        }
        pagaEfectivo.add(e);
        repaint();

    }

    public synchronized void saleTarjeta(Elemento elem) {
        Elemento e = new Elemento(elem.getId(), elem.getTipo());
        pagaTarjeta.remove(e);
        repaint();
    }

    public synchronized void saleEfectivo(Elemento elem) {
        Elemento e = new Elemento(elem.getId(), elem.getTipo());
        pagaEfectivo.remove(e);
        repaint();
    }

}
