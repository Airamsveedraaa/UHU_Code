/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Practica3;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;

/**
 *
 * @author Airam
 */
public class ElCanvas extends Canvas{
    
    public ElCanvas(int ancho, int alto){
        this.setSize(ancho,alto);
        this.setBackground(Color.PINK);
    }
    
    @Override
    public void paint(Graphics g){
        
        Font fuente1 = new Font("Segoe Script",Font.BOLD | Font.ITALIC,20);
        Font fuente2 = new Font("Tahoma", Font.ITALIC, 20);
        g.setFont(fuente1);
        g.setColor(Color.BLACK);
        g.drawString("El contador 0 vale ", 200, 100);
        g.setFont(fuente2);
        g.setColor(Color.BLUE);
        g.drawString("El contador 1 vale ", 200, 200);
        
    }
    
}
