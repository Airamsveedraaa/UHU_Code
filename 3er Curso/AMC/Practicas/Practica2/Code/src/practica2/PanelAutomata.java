package practica2;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import javax.swing.JPanel;

/**
 * Zona de la ventana donde se dibuja el automata:
 *  - cada estado es un circulo (doble si es final) y los estados se colocan en un circulo grande
 *  - el estado inicial tiene una flecha que entra desde la izquierda
 *  - cada flecha lleva los simbolos de sus transiciones (λ para las lambda)
 *  - en amarillo los estados en los que esta ahora el automata
 *  - en rojo y mas gruesas las flechas usadas en el ultimo paso
 *
 * @author Airam
 * @author Laura
 */
public class PanelAutomata extends JPanel {

    private static final int RADIO = 22;   //radio del circulo de cada estado, en pixeles

    private Simulacion sim = null;

    //Guarda el automata a dibujar y vuelve a dibujar el panel
    public void setSimulacion(Simulacion sim) {
        this.sim = sim;
        repaint();
    }

    //Java llama a este metodo cada vez que tiene que dibujar el panel
    @Override
    protected void paintComponent(Graphics g) {
        //Borra lo que hubiera dibujado antes
        super.paintComponent(g);

        if (sim == null) {
            g.drawString("Carga un automata para verlo aqui", 20, 30);
            return;
        }

        //Graphics2D permite lineas mas gruesas (setStroke) y bordes suavizados (antialiasing)
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        ArrayList<String> estados = sim.getEstados();
        int n = estados.size();
        int inicial = sim.getInicial();

        //--- 1. Posicion de cada estado: repartidos en un circulo grande ---
        int[] x = new int[n];
        int[] y = new int[n];
        int centroX = getWidth() / 2;
        int centroY = getHeight() / 2;
        //Math.min = el menor de los dos. Se deja margen para las etiquetas y la flecha inicial
        int radioGrande = Math.min(getWidth(), getHeight()) / 2 - 70;
        for (int i = 0; i < n; i++) {
            //Angulo de cada estado (en radianes, una vuelta = 2*PI).
            //Se suma PI para que el estado inicial quede a la izquierda
            double angulo = Math.PI + 2 * Math.PI * (i - inicial) / n;
            //cos y sin dan la posicion en el circulo
            x[i] = centroX + (int) (radioGrande * Math.cos(angulo));
            y[i] = centroY + (int) (radioGrande * Math.sin(angulo));
        }
        if (n == 1) {
            x[0] = centroX;
            y[0] = centroY;
        }

        //--- 2. Flechas de las transiciones ---
        String[][] etiquetas = sim.getEtiquetas();
        for (int o = 0; o < n; o++) {
            for (int d = 0; d < n; d++) {
                if (etiquetas[o][d] == null) {
                    continue;   //no hay transicion de o a d
                }
                //Las usadas en el ultimo paso en rojo y mas gruesas
                if (sim.usada(o, d)) {
                    g2.setColor(Color.RED);
                    g2.setStroke(new BasicStroke(3));
                } else {
                    g2.setColor(Color.BLACK);
                    g2.setStroke(new BasicStroke(1));
                }

                if (o == d) {
                    //El bucle se dibuja hacia fuera del circulo grande, para que no choque con las flechas.
                    //En el estado inicial va hacia arriba, porque por la izquierda entra la flecha inicial
                    double haciaFuera = Math.atan2(y[o] - centroY, x[o] - centroX);
                    if (o == inicial || n == 1) {
                        haciaFuera = -Math.PI / 2;
                    }
                    dibujarBucle(g2, x[o], y[o], haciaFuera, etiquetas[o][d]);
                } else {
                    //Si tambien hay flecha de vuelta (d -> o), se separan para que no se pisen
                    boolean hayVuelta = etiquetas[d][o] != null;
                    dibujarFlecha(g2, x[o], y[o], x[d], y[d], etiquetas[o][d], hayVuelta);
                }
            }
        }

        //--- 3. Flecha del estado inicial, entrando desde la izquierda ---
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(1));
        g2.drawLine(x[inicial] - RADIO - 35, y[inicial], x[inicial] - RADIO, y[inicial]);
        dibujarPunta(g2, x[inicial] - RADIO, y[inicial], 0);

        //--- 4. Estados (se dibujan al final para que queden encima de las flechas) ---
        ArrayList<Integer> actual = sim.getActual();
        for (int i = 0; i < n; i++) {
            //Relleno: amarillo si el automata esta ahora en este estado, blanco si no
            if (actual.contains(i)) {
                g2.setColor(new Color(255, 215, 90));
            } else {
                g2.setColor(Color.WHITE);
            }
            //fillOval(x, y, ancho, alto): x e y son la esquina de arriba a la izquierda
            g2.fillOval(x[i] - RADIO, y[i] - RADIO, 2 * RADIO, 2 * RADIO);

            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(2));
            g2.drawOval(x[i] - RADIO, y[i] - RADIO, 2 * RADIO, 2 * RADIO);
            //Estado final: un segundo circulo por dentro
            if (sim.esFinal(i)) {
                g2.drawOval(x[i] - RADIO + 4, y[i] - RADIO + 4, 2 * RADIO - 8, 2 * RADIO - 8);
            }

            //Nombre centrado: stringWidth da lo que ocupa el texto en pixeles
            String nombre = estados.get(i);
            int ancho = g2.getFontMetrics().stringWidth(nombre);
            g2.drawString(nombre, x[i] - ancho / 2, y[i] + 5);
        }
    }

    //Flecha recta de un estado a otro, con su etiqueta en medio
    private void dibujarFlecha(Graphics2D g2, int x1, int y1, int x2, int y2, String etiqueta, boolean separar) {
        //atan2 da el angulo de la linea que va del estado 1 al 2
        double angulo = Math.atan2(y2 - y1, x2 - x1);

        //Desplazamiento perpendicular (de lado) para separar la ida y la vuelta
        int ladoX = 0;
        int ladoY = 0;
        if (separar) {
            ladoX = (int) (-Math.sin(angulo) * 7);
            ladoY = (int) (Math.cos(angulo) * 7);
        }

        //La linea empieza y acaba en el borde de los circulos, no en el centro
        int inicioX = x1 + (int) (Math.cos(angulo) * RADIO) + ladoX;
        int inicioY = y1 + (int) (Math.sin(angulo) * RADIO) + ladoY;
        int finX = x2 - (int) (Math.cos(angulo) * RADIO) + ladoX;
        int finY = y2 - (int) (Math.sin(angulo) * RADIO) + ladoY;

        g2.drawLine(inicioX, inicioY, finX, finY);
        dibujarPunta(g2, finX, finY, angulo);

        //Etiqueta en el centro de la flecha, un poco hacia un lado para que no tape la linea
        int textoX = (inicioX + finX) / 2 + (int) (-Math.sin(angulo) * 12);
        int textoY = (inicioY + finY) / 2 + (int) (Math.cos(angulo) * 12);
        int ancho = g2.getFontMetrics().stringWidth(etiqueta);
        g2.drawString(etiqueta, textoX - ancho / 2, textoY + 5);
    }

    //Transicion de un estado a si mismo: un circulo pequeno pegado al estado en la direccion "angulo"
    private void dibujarBucle(Graphics2D g2, int x, int y, double angulo, String etiqueta) {
        //Centro del circulo pequeno, un poco fuera del estado
        int bucleX = x + (int) (Math.cos(angulo) * (RADIO + 8));
        int bucleY = y + (int) (Math.sin(angulo) * (RADIO + 8));
        g2.drawOval(bucleX - 13, bucleY - 13, 26, 26);

        //Punta de flecha donde el bucle vuelve a tocar el estado, apuntando hacia el centro del estado
        int puntaX = x + (int) (Math.cos(angulo + 0.55) * RADIO);
        int puntaY = y + (int) (Math.sin(angulo + 0.55) * RADIO);
        dibujarPunta(g2, puntaX, puntaY, Math.atan2(y - puntaY, x - puntaX));

        //Etiqueta al otro lado del bucle
        int textoX = x + (int) (Math.cos(angulo) * (RADIO + 32));
        int textoY = y + (int) (Math.sin(angulo) * (RADIO + 32));
        int ancho = g2.getFontMetrics().stringWidth(etiqueta);
        g2.drawString(etiqueta, textoX - ancho / 2, textoY + 5);
    }

    //Punta de flecha: dos lineas cortas que salen hacia atras desde la punta
    private void dibujarPunta(Graphics2D g2, int x, int y, double angulo) {
        int largo = 10;
        double abertura = 0.45;   //angulo entre la linea y cada lado de la punta
        g2.drawLine(x, y, x - (int) (largo * Math.cos(angulo - abertura)), y - (int) (largo * Math.sin(angulo - abertura)));
        g2.drawLine(x, y, x - (int) (largo * Math.cos(angulo + abertura)), y - (int) (largo * Math.sin(angulo + abertura)));
    }
}