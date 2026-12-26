package practica1a;

import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;
import javax.swing.JPanel;

/**
 * Zona de la ventana donde se dibujan los puntos y la linea entre los 2 mas cercanos
 *
 * @author Airam
 * @author Laura
 */
public class PanelPuntos extends JPanel {

    private ArrayList<Punto> puntos = new ArrayList<>();
    private ParPuntos solucion = null;

    //Guarda lo que hay que dibujar (solucion puede ser null) y vuelve a dibujar el panel
    public void setDatos(ArrayList<Punto> puntos, ParPuntos solucion) {
        this.puntos = puntos;
        this.solucion = solucion;
        repaint();
    }

    //Java llama a este metodo cada vez que tiene que dibujar el panel
    @Override
    protected void paintComponent(Graphics g) {
        //Borra lo que hubiera dibujado antes
        super.paintComponent(g);

        if (puntos.isEmpty()) {
            return;
        }

        //Coordenadas minima y maxima, para repartir los puntos por todo el panel
        double minX = puntos.get(0).getX();
        double maxX = minX;
        double minY = puntos.get(0).getY();
        double maxY = minY;
        for (Punto p : puntos) {
            if (p.getX() < minX) {
                minX = p.getX();
            }
            if (p.getX() > maxX) {
                maxX = p.getX();
            }
            if (p.getY() < minY) {
                minY = p.getY();
            }
            if (p.getY() > maxY) {
                maxY = p.getY();
            }
        }
        //En el peor caso todas las x son iguales: se amplia el rango para no dividir entre 0
        if (maxX == minX) {
            minX = minX - 1;
            maxX = maxX + 1;
        }
        if (maxY == minY) {
            minY = minY - 1;
            maxY = maxY + 1;
        }

        //Cada punto es un circulo azul de 4 pixeles. fillOval(x, y, ancho, alto)
        g.setColor(Color.BLUE);
        for (Punto p : puntos) {
            g.fillOval(pixelX(p.getX(), minX, maxX) - 2, pixelY(p.getY(), minY, maxY) - 2, 4, 4);
        }

        //Solucion: linea roja entre los 2 puntos y un circulo alrededor de cada uno
        if (solucion != null) {
            int x1 = pixelX(solucion.getP1().getX(), minX, maxX);
            int y1 = pixelY(solucion.getP1().getY(), minY, maxY);
            int x2 = pixelX(solucion.getP2().getX(), minX, maxX);
            int y2 = pixelY(solucion.getP2().getY(), minY, maxY);

            g.setColor(Color.RED);
            g.drawLine(x1, y1, x2, y2);
            g.drawOval(x1 - 6, y1 - 6, 12, 12);
            g.drawOval(x2 - 6, y2 - 6, 12, 12);
        }
    }

    //Pasa una x del plano a pixel: 20 de margen a cada lado y el resto del ancho del panel (getWidth)
    private int pixelX(double x, double min, double max) {
        return 20 + (int) ((x - min) / (max - min) * (getWidth() - 40));
    }

    //Igual con la y pero al reves, porque en pantalla la y crece hacia abajo
    private int pixelY(double y, double min, double max) {
        return getHeight() - 20 - (int) ((y - min) / (max - min) * (getHeight() - 40));
    }
}
