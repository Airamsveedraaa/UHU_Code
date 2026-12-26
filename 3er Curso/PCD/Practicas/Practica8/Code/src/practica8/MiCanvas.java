/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica8;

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
public class MiCanvas extends Canvas {

    private ArrayList<Elemento> colaBotasE = new ArrayList<>();
    private ArrayList<Elemento> colaBotasT = new ArrayList<>();
    private ArrayList<Elemento> colaBotas = new ArrayList<>();
    private ArrayList<Elemento> colaTraje = new ArrayList<>();
    private ArrayList<Elemento> colaEsquis = new ArrayList<>();
    private ArrayList<Elemento> colaTablas = new ArrayList<>();

    public MiCanvas() {
        this.setBackground(Color.CYAN);
    }

    void llegaBotasE(Elemento e) {

        colaBotasE.add(e);
        repaint();

    }

    void entraBotasE(Elemento e) {

        colaBotasE.remove(e);
        colaBotas.add(e);
        repaint();

    }

    void llegaBotasT(Elemento e) {

        colaBotasT.add(e);
        repaint();

    }

    void entraBotasT(Elemento e) {

        colaBotasT.remove(e);
        colaBotas.add(e);
        repaint();
    }

    void saleBotasT(Elemento e) {

        colaBotas.remove(e);
        repaint();
    }

    void saleBotasE(Elemento e) {

        colaBotas.remove(e);
        repaint();
    }

    void entraTraje(Elemento e) {

        colaTraje.add(e);
        repaint();
    }

    void saleTraje(Elemento e) {

        colaTraje.remove(e);
        repaint();
    }

    void entraTabla(Elemento e) {
        colaTablas.add(e);
        repaint();
    }

    void saleTabla(Elemento e) {
        colaTablas.remove(e);
        repaint();
    }

    void entraEsquis(Elemento e) {
        colaEsquis.add(e);
        repaint();
    }

    void saleEsquis(Elemento e) {
        colaEsquis.remove(e);
        repaint();
    }

    @Override
    public void update(Graphics g) {
        paint(g);
    }

    @Override
    public synchronized void paint(Graphics g) {

        Font f = new Font("Comic Sans MS", Font.BOLD, 20);
        Image img = createImage(getWidth(), getHeight());

        Graphics og = img.getGraphics();
        og.setColor(getBackground());
        og.setFont(f);
        og.fillRect(0, 0, getWidth(), getHeight());

        og.setColor(Color.BLACK);
        og.drawString("Practica 8 Concurrencia", 50, 50);
        og.drawString("Cola clientes de ESQUIS", 600, 50);
        og.drawString("Cola clientes de TABLAS", 600, 150);
        og.drawString("Zona de BOTAS", 50, 150);
        og.drawString("Zona de TRAJES", 50, 300);
        og.drawString("Zona de ESQUIS", 50, 450);
        og.drawString("Zona de TABLAS", 450, 450);

        for (int i = 0; i < colaBotas.size(); i++) {
            int x = 50 + i * 80;
            if (colaBotas.get(i).getTipo() == 'E') {
                og.setColor(Color.RED);
            } else {
                og.setColor(Color.BLUE);
            }
            og.drawString("" + colaBotas.get(i).getId(), x, 200);
        }
        for (int i = 0; i < colaTraje.size(); i++) {
            int x = 50 + i * 80;
            if (colaTraje.get(i).getTipo() == 'E') {
                og.setColor(Color.RED);
            } else {
                og.setColor(Color.BLUE);
            }
            og.drawString("" + colaTraje.get(i).getId(), x, 400);
        }
        for (int i = 0; i < colaEsquis.size(); i++) {
            int x = 50 + i * 80;
            og.setColor(Color.RED);
            og.drawString("" + colaEsquis.get(i).getId(), x, 550);
        }
        for (int i = 0; i < colaTablas.size(); i++) {
            int x = 450 + i * 80;
                og.setColor(Color.BLUE);
            og.drawString("" + colaTablas.get(i).getId(), x, 550);
        }
        for (int i = 0; i < colaBotasE.size(); i++) {
            int x = 600 + i * 80;
            og.setColor(Color.RED);
            og.drawString("" + colaBotasE.get(i).getId(), x, 100);
        }
        for (int i = 0; i < colaBotasT.size(); i++) {
            int x = 600 + i * 80;
            og.setColor(Color.BLUE);
            og.drawString("" + colaBotasT.get(i).getId(), x, 200);
        }
        

        g.drawImage(img, 0, 0, null);

    }

}
