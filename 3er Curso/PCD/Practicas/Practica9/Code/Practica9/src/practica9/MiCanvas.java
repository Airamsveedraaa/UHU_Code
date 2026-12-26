/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica9;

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
    
    ArrayList<Elemento> colaNormal = new ArrayList<>();
    ArrayList<Elemento> colaEspecial = new ArrayList<>();
    ArrayList<ArrayList<Elemento>> tornos = new ArrayList<>();
    
    public MiCanvas() {
        this.setBackground(Color.CYAN);
        for (int i = 0; i < 3; i++) {
            tornos.add(new ArrayList<>());
            
        }
    }
    
    public synchronized void llegaNormal(Elemento elemento) {
        
        colaNormal.add(elemento);
        repaint();
        
    }
    
    public synchronized void entraNormal(Elemento elemento, int cual) {
        
        colaNormal.remove(elemento);
        tornos.get(cual).add(elemento);
        repaint();
        
    }
    
    public synchronized void saleNormal(Elemento elemento, int cual) {
        
        tornos.get(cual).remove(elemento);
        repaint();
    }
    
    public synchronized void llegaEspecial(Elemento elemento) {
        
        colaEspecial.add(elemento);
        repaint();
        
    }
    
    public synchronized void entraEspecial(Elemento elemento, int lateral) {
        
        colaEspecial.remove(elemento);
        tornos.get(lateral).add(elemento);
        tornos.get(1).add(elemento);
        repaint();
    }
    
    public synchronized void saleEspecial(Elemento elemento, int lateral) {
        
        tornos.get(1).remove(elemento);
        tornos.get(lateral).remove(elemento);
        repaint();
        
    }
    
    @Override
    public void update(Graphics og) {
        paint(og);
    }
    
    @Override
    public synchronized void paint(Graphics g) {
        
        Font f = new Font("Comic Sans MS", Font.BOLD, 20);
        Image img = createImage(getWidth(), getHeight());
        
        Graphics og = img.getGraphics();
        
        og.setFont(f);
        og.setColor(getBackground());
        og.fillRect(0, 0, getWidth(), getHeight());
        og.setColor(Color.BLACK);
        og.drawString("Practica 9 Concurrencia", 50, 50);
        og.drawString("Cola Normal", 550, 50);
        og.drawString("Cola Especial", 550, 150);
        og.drawString("Torno 1", 50, 300);
        og.drawString("Torno 2", 50, 450);
        og.drawString("Torno 3", 50, 650);
        
        for (int i = 0; i < colaNormal.size(); i++) {
            
            int x = 550 + 60 * i;
            og.setColor(Color.BLUE);
            og.drawString("" + colaNormal.get(i).getId(), x, 100);
        }
        
        for (int i = 0; i < colaEspecial.size(); i++) {
            
            int x = 550 + 60 * i;
            og.setColor(Color.RED);
            og.drawString("" + colaEspecial.get(i).getId(), x, 200);
        }
        
        for (int i = 0; i < tornos.get(0).size(); i++) {
            
            int x = 50 + 60 * i;
            if (tornos.get(0).get(i).getTipo() == 'N') {
                og.setColor(Color.BLUE);
            } else {
                og.setColor(Color.RED);
            }
            if(tornos.get(0).get(i).getId() == -1)
                og.setColor(Color.GREEN);
            og.drawString("" + tornos.get(0).get(i).getId(), x, 350);
        }
        for (int i = 0; i < tornos.get(1).size(); i++) {
            
            int x = 50 + 60 * i;
            if (tornos.get(1).get(i).getTipo() == 'N') {
                og.setColor(Color.BLUE);
            } else {
                og.setColor(Color.RED);
            }
            if(tornos.get(1).get(i).getId() == -1)
                og.setColor(Color.GREEN);
            og.drawString("" + tornos.get(1).get(i).getId(), x, 500);
        }
        for (int i = 0; i < tornos.get(2).size(); i++) {
            
            int x = 50 + 60 * i;
            if (tornos.get(2).get(i).getTipo() == 'N') {
                og.setColor(Color.BLUE);
            } else {
                og.setColor(Color.RED);
            }
            if(tornos.get(2).get(i).getId() == -1)
                og.setColor(Color.GREEN);
            og.drawString("" + tornos.get(2).get(i).getId(), x, 700);
        }
        
        g.drawImage(img, 0, 0, null);
        
    }
    
}
