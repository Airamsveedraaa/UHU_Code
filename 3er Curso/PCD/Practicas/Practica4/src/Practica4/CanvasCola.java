/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Practica4;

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
        this.mensaje = "";
        this.setSize(1920, 1080);
        this.setBackground(Color.CYAN);

    }

    /**
     * Metodo sobrecargado paint para pintar en nuestro frame un canvas con
     * ciertas caracteristicas concretas para resolver nuestro problema
     *
     * @param g -> graficos sobre los que se va a pintar
     */
    @Override
    public void paint(Graphics g) {

        //Fuente e imagen del canvas
        Font fuente1 = new Font("Comic Sans MS", Font.BOLD, 20);
        Image img = createImage(getWidth(), getHeight());

        //graficos y fuente del grafico
        Graphics og = img.getGraphics();
        og.setFont(fuente1);
        og.setColor(getBackground()); //color de fondo
        og.fillRect(0, 0, getWidth(), getHeight()); //pintar del mismo tamaño que frame

        //titulo
        og.setColor(Color.BLACK);
        og.drawString("Numero de elementos en la cola: " + numelementos, 50, 50);

        //celdas para pintar array
        for (int i = 0; i < capacidad; i++) {
            int x = 50 + (i * 100); //tamaño de cada celda + offset
            if (datos[i] != null) {
                //Si no es null quiere decir que hay que pintar el fondo de rojo y el numero introducido
                og.setColor(Color.RED);
                og.fillRect(x, 150, 100, 50);
                og.setColor(Color.BLACK);
                og.drawString("" + datos[i], x, 180);
            }
            //dibujar celdas vacias en caso contrario
            og.setColor(Color.BLACK);
            og.drawRect(x, 150, 100, 50);

            //HEAD Y TAIL
            og.setColor(Color.YELLOW);
            og.drawString("HEAD", 50 + head * 100 + 30, 230);
            og.setColor(Color.BLUE);
            og.drawString("TAIL", 50 + tail * 100 + 30, 130);

            //mensajes de Cola llena o vacia
            og.setColor(Color.RED);
            og.drawString(mensaje, 50, 300);

        }

        //dibujar imagen con todo lo añadido
        g.drawImage(img, 0, 0, null);

    }

    /**
     * Metodo sobrecargado update que llamara a paint para que realice una
     * ejecucion concreta y no la definida por defecto
     *
     * @param g -> graficos utilizados para repintar
     */
    @Override
    public void update(Graphics g) {

        paint(g);
    }

    /**
     * Metodo que pintara un mensaje por pantalla, en este caso los utilizados
     * para indicar que la cola esta llena o vacia
     *
     * @param mensaje -> mensaje a pintar por pantalla
     */
    public void avisa(String mensaje) {

        this.mensaje = mensaje;
        repaint();

    }

    /**
     * Metodo utilizado para pintar los diferentes datos en la pantalla
     *
     * @param buf -> array de Object[], en este caso es el que contiene los
     * numeros a pintar
     * @param head -> puntero a la posicion del primer elemento
     * @param tail -> puntero a la posicion del ultimo elemento
     * @param numele -> numero de elementos efectivos en el buffer
     */
    public void representar(Object buf[], int head, int tail, int numele) {

        this.datos = buf;
        this.head = head;
        this.tail = tail;
        this.numelementos = numele;
        this.mensaje = "";
        repaint();
    }

}
