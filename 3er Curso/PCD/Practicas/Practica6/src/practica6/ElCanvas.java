/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica6;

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

    private ArrayList<Integer> colaSubir = new ArrayList<>();
    private ArrayList<Integer> colaBajar = new ArrayList<>();
    private ArrayList<Integer> Subir = new ArrayList<>();
    private ArrayList<Integer> Bajar = new ArrayList<>();

    public ElCanvas() {
        this.setBackground(Color.CYAN);
        this.setSize(1920, 1080);
    }

    public synchronized void llegaSubir(int id) {

        colaSubir.add(id);
        repaint();
    }

    public synchronized void llegaBajar(int id) {
        colaBajar.add(id);
        repaint();
    }

    public synchronized void Subir(int id) {

        colaSubir.remove(Integer.valueOf(id));
        Subir.add(id);
        repaint();

    }

    public synchronized void acabaSubir(int id) {

        Subir.remove(Integer.valueOf(id));
        repaint();

    }

    public synchronized void Bajar(int id) {

        colaBajar.remove(Integer.valueOf(id));
        Bajar.add(id);
        repaint();

    }

    public synchronized void acabaBajar(int id) {

        Bajar.remove(Integer.valueOf(id));
        repaint();
    }

    @Override
    public void update(Graphics g) {
        paint(g);
    }

    @Override
    public synchronized void paint(Graphics g) {

        //fuente
        Font fuente = new Font("Comic Sans MS", Font.BOLD, 20);

        //imagen y graficos
        Image img = createImage(getWidth(), getHeight());
        Graphics og = img.getGraphics();

        og.setColor(getBackground());
        og.fillRect(0, 0, getWidth(), getHeight());

        og.setFont(fuente);
        og.setColor(Color.BLACK);
        og.drawString("Practica 6 concurrencia", 50, 50);

        og.drawString("Espera Bajar", 450, 50);
        og.drawString("Bajar", 750, 50);
        og.drawString("Subir", 1050, 50);
        og.drawString("Espera Subir", 1350, 50);

        //pintar arrays
        for (int i = 0; i < colaSubir.size(); i++) {

            int y = 80 + i * 60;
            og.setColor(Color.WHITE);
            og.fillRect(1350, y, 50, 50);
            og.setColor(Color.RED);
            og.drawString("" + colaSubir.get(i), 1360, y + 33);

        }

        for (int i = 0; i < colaBajar.size(); i++) {

            int y = 80 + i * 60;
            og.setColor(Color.WHITE);
            og.fillRect(450, y, 50, 50);
            og.setColor(Color.BLUE);
            og.drawString("" + colaBajar.get(i), 460, y + 33);

        }

        for (int i = 0; i < Subir.size(); i++) {

            int y = 950 - i * 60;
            og.setColor(Color.WHITE);
            og.fillRect(1050, y, 50, 50);
            og.setColor(Color.RED);
            og.drawString("" + Subir.get(i), 1060, y + 33);

        }

        for (int i = 0; i < Bajar.size(); i++) {

            int y = 80 + i * 60;
            og.setColor(Color.WHITE);
            og.fillRect(750, y, 50, 50);
            og.setColor(Color.BLUE);
            og.drawString("" + Bajar.get(i), 760, y + 33);

        }

        g.drawImage(img, 0, 0, null);
    }

}
