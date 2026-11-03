/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Practica5;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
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

    public ElCanvas() {

        this.setBackground(Color.WHITE);
        this.setSize(1920, 1080);

    }

    public synchronized void llegaTarjeta(Elemento elem) {

        colaTarjeta.add(elem);
        repaint();

    }

    public synchronized void llegaEfectivo(Elemento elem) {

        colaEfectivo.add(elem);
        repaint();

    }

    public synchronized void pagaTarjeta(Elemento elem) {

        colaTarjeta.remove(elem);
        pagaTarjeta.add(elem);
        repaint();

    }

    public synchronized void pagaEfectivo(Elemento elem) {

        if ("t".equals(elem.getTipo())) {
            colaTarjeta.remove(elem);
        } else {
            colaEfectivo.remove(elem);
        }
        pagaEfectivo.add(elem);
        repaint();

    }

    public synchronized void saleTarjeta(Elemento elem) {
        pagaTarjeta.remove(elem);
        repaint();
    }

    public synchronized void saleEfectivo(Elemento elem) {
        Elemento e = new Elemento(elem.getId(), elem.getTipo());
        pagaEfectivo.remove(e);
        repaint();
    }

    @Override
    public void update(Graphics g) {

        paint(g);

    }

    @Override
    public synchronized void paint(Graphics g) {

        //Fuente del canvas
        Font fuente1 = new Font("Comic Sans MS", Font.BOLD, 20);

        //Crear imagen y graficos
        Image img = createImage(getWidth(), getHeight());
        Graphics og = img.getGraphics();
        og.setColor(getBackground());
        og.fillRect(0, 0, getWidth(), getHeight());

        //Fuente y titulo
        og.setFont(fuente1);
        og.setColor(Color.BLACK);
        og.drawString("Practica 5 concurrencia", 50, 40);
        og.drawString("Punto de pago con tarjeta", 50, 90);
        og.drawString("Punto de pago con efectivo", 50, 290);
        og.drawString("Cola de espera tarjeta", 850, 90);
        og.drawString("Cola espera efectivo", 850, 290);

        //Cola de espera de tarjeta
        og.drawRect(845, 105, colaTarjeta.size() * 70, 50);
        for (int i = 0; i < colaTarjeta.size(); i++) {
            int x = 850 + (i * 70);

            og.setColor(Color.WHITE);
            og.fillRect(x, 110, 60, 40);
            og.setColor(Color.BLACK);
            og.drawRect(x, 110, 60, 40);
            og.setColor(Color.RED);
            og.drawString("" + colaTarjeta.get(i).getId(), x + 18, 138);

        }
        
        og.drawRect(845, 305, colaEfectivo.size() * 70, 50);
        for (int i = 0; i < colaEfectivo.size(); i++) {
            int x = 850 + (i * 70);
            og.setColor(Color.WHITE);
            og.fillRect(x, 310, 60, 40);
            og.setColor(Color.BLACK);
            og.drawRect(x, 310, 60, 40);
            og.setColor(Color.GREEN);
            og.drawString("" + colaEfectivo.get(i).getId(), x + 18, 338);

        }

        og.drawRect(45, 105, 140, 50);
        for (int i = 0; i < pagaTarjeta.size(); i++) {
            int x = 50 + (i * 70);
            og.setColor(Color.WHITE);
            og.fillRect(x, 110, 60, 40);
            og.setColor(Color.BLACK);
            og.drawRect(x, 110, 60, 40);
            og.setColor(Color.RED);
            og.drawString("" + pagaTarjeta.get(i).getId(), x + 18, 138);

        }

        og.drawRect(45, 305, 140, 50);
        for (int i = 0; i < pagaEfectivo.size(); i++) {
            int x = 50 + (i * 70);
            og.setColor(Color.WHITE);
            og.fillRect(x, 310, 60, 40);
            og.setColor(Color.BLACK);
            og.drawRect(x, 310, 60, 40);
            if ("t".equals(pagaEfectivo.get(i).getTipo())) {
                og.setColor(Color.RED);
            } else {
                og.setColor(Color.GREEN);
            }
            og.drawString("" + pagaEfectivo.get(i).getId(), x + 18, 338);

        }

        g.drawImage(img, 0, 0, null);

    }
}
