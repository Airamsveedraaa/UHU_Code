package practica1a;

import java.awt.Color;
import java.awt.Graphics;
import javax.swing.JPanel;

/**
 * Grafica de lineas con el tiempo medio de las 4 estrategias segun la talla (opcion 4)
 *
 * @author Airam
 * @author Laura
 */
public class PanelGrafica extends JPanel {

    //Margen alrededor de la grafica para que quepan los numeros de los ejes
    private static final int MARGEN = 60;

    //tiempos[talla][estrategia], los que devuelve Estrategias.medirTiempos
    private double[][] tiempos;

    //Un color por estrategia, en el mismo orden que Estrategias.NOMBRES
    private Color[] colores = {Color.RED, Color.BLUE, Color.GREEN, Color.ORANGE};

    public PanelGrafica(double[][] tiempos) {
        this.tiempos = tiempos;
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        //Tiempo mas alto, para que la grafica ocupe toda la altura
        double maxTiempo = 0;
        for (int t = 0; t < tiempos.length; t++) {
            for (int e = 0; e < 4; e++) {
                if (tiempos[t][e] > maxTiempo) {
                    maxTiempo = tiempos[t][e];
                }
            }
        }

        //Ejes: drawLine(x1, y1, x2, y2) dibuja linea desde (x1,y1) a (x2,y2)
        g.setColor(Color.BLACK);
        g.drawLine(MARGEN, MARGEN, MARGEN, getHeight() - MARGEN); //Eje vertical (tiempo)
        g.drawLine(MARGEN, getHeight() - MARGEN, getWidth() - MARGEN, getHeight() - MARGEN);//Eje horizontal (talla)

        //Textos de los ejes: drawString(texto, x, y)
        g.drawString("Tiempo (mseg)", 10, MARGEN - 20);
        g.drawString("Talla", getWidth() - MARGEN - 30, getHeight() - MARGEN + 40);
        g.drawString("0", MARGEN - 15, getHeight() - MARGEN + 5);
        g.drawString(String.format("%.2f", maxTiempo), 5, MARGEN + 5);
        for (int t = 0; t < tiempos.length; t++) {
            g.drawString("" + Estrategias.TALLAS[t], pixelX(t) - 12, getHeight() - MARGEN + 20);
        }

        //Una linea por estrategia: se une el punto de cada talla con el de la siguiente
        for (int e = 0; e < 4; e++) {
            g.setColor(colores[e]);
            for (int t = 1; t < tiempos.length; t++) {
                g.drawLine(pixelX(t - 1), pixelY(tiempos[t - 1][e], maxTiempo),
                        pixelX(t), pixelY(tiempos[t][e], maxTiempo));
            }
            //Leyenda arriba a la derecha, cada nombre con el color de su linea
            g.drawString(Estrategias.NOMBRES[e], getWidth() - MARGEN - 100, MARGEN + 15 * e);
        }
    }

    //Pixel horizontal de la talla numero t (la talla mas grande llega al final del eje)
    private int pixelX(int t) {
        int tallaMax = Estrategias.TALLAS[Estrategias.TALLAS.length - 1];
        return MARGEN + Estrategias.TALLAS[t] * (getWidth() - 2 * MARGEN) / tallaMax;
    }

    //Pixel vertical de un tiempo. Al reves porque en pantalla la y crece hacia abajo
    private int pixelY(double tiempo, double maxTiempo) {
        return getHeight() - MARGEN - (int) (tiempo / maxTiempo * (getHeight() - 2 * MARGEN));
    }
}
