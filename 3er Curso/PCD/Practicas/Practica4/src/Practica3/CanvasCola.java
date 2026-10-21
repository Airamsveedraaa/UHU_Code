/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Practica3;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Canvas;

/**
 * Clase del Canvas del programa, utilizado por la principal para pintar el
 * canvas en el frame
 *
 * @author Airam
 */
public class CanvasCola extends Canvas {

    private int head;
    private int tail;
    private int capacidad;
    private int numelementos;
    private Object[] datos;
    private String mensaje;

    /**
     * Constructor parametrizado de la clase
     *
     * @param capacidad -> numero de elementos que podremos insertar en el array
     * datos
     */
    public CanvasCola(int capacidad) {

        this.capacidad = capacidad;
        this.head = 0;
        this.tail = 0;
        this.numelementos = 0;
        this.datos = new Object[this.capacidad];
        this.mensaje = null;
        this.setSize(1920, 1080);
        this.setBackground(Color.PINK);

    }

    @Override
    public void paint(Graphics g) {
        /*
        Font fuente1 = new Font("Comic Sans MS", Font.BOLD, 20);
        Image img = createImage(getWidth(), getHeight());
        Graphics og = img.getGraphics();

        og.setFont(fuente1);
        og.setColor(getBackground());
        og.fillRect(0, 0, getWidth(), getHeight());

        og.setColor(Color.BLACK);
        og.drawString("Elementos de la cola: " + numelementos, 50, 50);

        for (int i = 0; i < capacidad; i++) {
            int x = 50 + (i * 100);
            if (datos[i] != null) {
                og.setColor(Color.RED);
                og.fillRect(x, 150, 100, 50);
                og.setColor(Color.BLACK);
                og.drawString("" + datos[i], x, 180);
            }
            og.setColor(Color.BLACK);
            og.drawRect(x, 150, 100, 50);

            og.setColor(Color.RED);
            og.drawString("HEAD", 50 + head * 100 + 30, 230);
            og.setColor(Color.BLUE);
            og.drawString("TAIL", 50 + tail * 100 + 30, 130);
            
            og.setColor(Color.YELLOW);
            og.drawString(mensaje, 50, 300);

            g.drawImage(img, 0, 0, null);

        }
         */
        
        //Fuente e imagen
        Font fuente1 = new Font("Comic Sans MS",Font.BOLD , 20);
        Image img = createImage(getWidth(), getHeight());
        
        //graficos y fuente del grafico
        Graphics og = img.getGraphics();
        og.setFont(fuente1);
        og.setColor(getBackground()); //color de fondo
        og.fillRect(0, 0, getWidth(), getHeight()); //pintar del mismo tamaño que frame
        
        //titulo
        og.setColor(Color.BLACK);
        og.drawString("Numero de elementos en la cola: " + numelementos, 50, 50);
        
        //celdas
        for (int i = 0; i < capacidad; i++) {
            int x = 50 + (i*100);
            if(datos[i] != null)
            {
                og.setColor(Color.RED);
                og.fillRect(x, 150, 100, 50);
                og.setColor(Color.BLACK);
                og.drawString("" + datos[i], x, 180);
            }
            //dibujar celdas
            og.setColor(Color.BLACK);
            og.drawRect(x, 150, 100, 50);
            
            //HEAD Y TAIL
            og.setColor(Color.YELLOW);
            og.drawString("HEAD", 50 + head * 100 + 30, 230);
            og.setColor(Color.BLUE);
            og.drawString("TAIL", 50 + tail * 100 + 30, 130);
            
            //mensaje 
            og.setColor(Color.RED);
            og.drawString(mensaje,50,300);
            
        }
        
        g.drawImage(img, 0, 0, null);
    
    }

    @Override
    public void update(Graphics g) {

        paint(g);
    }

    public void avisa(String mensaje) {

        this.mensaje = mensaje;
        repaint();

    }

    public void representar(Object buf[], int head, int tail, int numele) {

        this.datos = buf;
        this.head = head;
        this.tail = tail;
        this.numelementos = numele;
        this.mensaje = "";
        repaint();
    }

}
