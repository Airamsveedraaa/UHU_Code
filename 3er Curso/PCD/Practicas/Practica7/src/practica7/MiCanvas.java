/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica7;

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

    ArrayList<Elemento> colaIndividual = new ArrayList<>();
    ArrayList<Elemento> colaDobles = new ArrayList<>();
    ArrayList<Elemento> bajaIndividual = new ArrayList<>();
    ArrayList<Elemento> bajaDobles = new ArrayList<>();

    public MiCanvas() {

        this.setBackground(Color.CYAN);
        this.setSize(getWidth(), getHeight());

    }

    public synchronized void llegaIndividual(Elemento e) {

        colaIndividual.add(e);
        repaint();

    }

    public synchronized void bajaIndividual(Elemento e) {
        colaIndividual.remove(e);
        bajaIndividual.add(e);
        repaint();
    }

    public synchronized void saleIndividual(Elemento e) {

        bajaIndividual.remove(e);
        repaint();

    }

    public synchronized void llegaDobles(Elemento e) {

        colaDobles.add(e);
        repaint();

    }

    public synchronized void bajaDobles(Elemento e) {

        if (e.getTipo() == 'D') {
            colaDobles.remove(e);
        } else {
            colaIndividual.remove(e);
        }
        bajaDobles.add(e);
        repaint();

    }

    public synchronized void saleDobles(Elemento e) {

        bajaDobles.remove(e);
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
        og.fillRect(0, 0, getWidth(), getHeight());
        og.setFont(f);
        og.setColor(Color.BLACK);
        og.drawString("Practica 7 Concurrencia", 50, 50);

        //pintar colas
        og.drawString("Bajada Individuales", 50, 150);
        og.drawString("Bajada Dobles", 50, 300);
        og.drawString("Cola Individual", 600, 150);
        og.drawString("Cola Dobles", 600, 300);

        for (int i = 0; i < colaIndividual.size(); i++) {

            int x = 600 + i * 60;
            og.setColor(Color.RED);
            og.drawString("" + colaIndividual.get(i).getId(), x, 170);
        }

        for (int i = 0; i < colaDobles.size(); i++) {

            int x = 600 + i * 60;
            og.setColor(Color.BLUE);
            og.drawString("" + colaDobles.get(i).getId(), x, 320);
        }

        for (int i = 0; i < bajaIndividual.size(); i++) {

            int x = 50 + i * 60;
            og.setColor(Color.RED);
            og.drawString("" + bajaIndividual.get(i).getId(), x, 170);
        }

        for (int i = 0; i < bajaDobles.size(); i++) {

            int x = 50 + i * 60;
            if (bajaDobles.get(i).getTipo() == 'I') {
                og.setColor(Color.RED);
            } else {
                og.setColor(Color.BLUE);
            }
            og.drawString("" + bajaDobles.get(i).getId(), x, 320);
        }

        g.drawImage(img, 0, 0, null);
    }

}
