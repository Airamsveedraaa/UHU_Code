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
 * Canvas para pintar todo el estado del problema gráficamente
 * @author Airam
 */
public class ElCanvas extends Canvas {

    private ArrayList<Integer> colaSubir = new ArrayList<>();
    private ArrayList<Integer> colaBajar = new ArrayList<>();
    private ArrayList<Integer> Subir = new ArrayList<>();
    private ArrayList<Integer> Bajar = new ArrayList<>();

    /**
     * Constructor sin parametros de la clase
     */
    public ElCanvas() {
        this.setBackground(Color.CYAN);
        this.setSize(1280, 720);
    }

    /**
     * Método que pinta un hilo en la cola de subida
     * @param id 
     */
    public synchronized void llegaSubir(int id) {

        colaSubir.add(id);
        repaint();
    }

    /**
     * Método que pinta un hilo en la cola de bajada
     * @param id 
     */
    public synchronized void llegaBajar(int id) {
        colaBajar.add(id);
        repaint();
    }

    /**
     * Método que pinta los hilos subiendo
     * @param id 
     */
    public synchronized void Subir(int id) {

        colaSubir.remove(Integer.valueOf(id));
        Subir.add(id);
        repaint();

    }

    /**
     * Método que quita a los hilos de subida
     * @param id 
     */
    public synchronized void acabaSubir(int id) {

        Subir.remove(Integer.valueOf(id));
        repaint();

    }

    /**
     * Método que pinta a los hilos bajando
     * @param id 
     */
    public synchronized void Bajar(int id) {

        colaBajar.remove(Integer.valueOf(id));
        Bajar.add(id);
        repaint();

    }

    /**
     * Método que saca a los hilos que bajan
     * @param id 
     */
    public synchronized void acabaBajar(int id) {

        Bajar.remove(Integer.valueOf(id));
        repaint();
    }

    /**
     * Método update sobrecargado para que pinte únicamente
     * @param g 
     */
    @Override
    public void update(Graphics g) {
        paint(g);
    }

    /**
     * Método paint sobrecargado para pintar lo necesario
     * @param g 
     */
    @Override
    public synchronized void paint(Graphics g) {

        //fuente
        Font fuente = new Font("Comic Sans MS", Font.BOLD, 20);

        //imagen y graficos
        Image img = createImage(getWidth(), getHeight());
        Graphics og = img.getGraphics();

        //Fondo
        og.setColor(getBackground());
        og.fillRect(0, 0, getWidth(), getHeight());

        //Poner fuente y titulo
        og.setFont(fuente);
        og.setColor(Color.BLACK);
        og.drawString("Practica 6 concurrencia", 20, 30);

        //pintar titulos de las colaas
        og.drawString("Espera Bajar", 250, 60);
        og.drawString("Bajar", 500, 60);
        og.drawString("Subir", 750, 60);
        og.drawString("Espera Subir", 1000, 60);

        //pintar colas
        for (int i = 0; i < colaSubir.size(); i++) {

            int y = 80 + i * 60; //Offset entre hilos
            og.setColor(Color.WHITE);
            og.fillRect(1000, y, 50, 50);
            og.setColor(Color.RED);
            og.drawString("" + colaSubir.get(i), 1010, y + 33);

        }

        for (int i = 0; i < colaBajar.size(); i++) {

            int y = 80 + i * 60;
            og.setColor(Color.WHITE);
            og.fillRect(250, y, 50, 50);
            og.setColor(Color.BLUE);
            og.drawString("" + colaBajar.get(i), 260, y + 33);

        }

        for (int i = 0; i < Subir.size(); i++) {

            int y = 600 - (Subir.size() -1 - i) * 60;
            og.setColor(Color.WHITE);
            og.fillRect(750, y, 50, 50);
            og.setColor(Color.RED);
            og.drawString("" + Subir.get(i), 760, y + 33);

        }

        for (int i = 0; i < Bajar.size(); i++) {

            int y = 80 + (Bajar.size() -1 - i) * 60;
            og.setColor(Color.WHITE);
            og.fillRect(500, y, 50, 50);
            og.setColor(Color.BLUE);
            og.drawString("" + Bajar.get(i), 510, y + 33);

        }

        //Pintar imagen en los gráficos originales
        g.drawImage(img, 0, 0, null);
    }

}
