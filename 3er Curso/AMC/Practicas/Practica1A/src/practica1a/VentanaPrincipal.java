package practica1a;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * Ventana principal de la práctica, montada por código (sin editor visual).
 *
 *  - Oeste:  columna con los 5 botones (una opción del enunciado cada uno)
 *  - Centro: zona de dibujo (aquí irá PanelPuntos)
 *  - Sur:    texto con los resultados (las tablas de las opciones 3, 4 y 5)
 *
 * @author Airam
 * @author Laura
 */
public class VentanaPrincipal extends JFrame {

    private final JButton btnCrearTSP = new JButton("1. Crear fichero .tsp aleatorio");
    private final JButton btnCargar = new JButton("2. Cargar dataset");
    private final JButton btnComprobar = new JButton("3. Comprobar estrategias");
    private final JButton btnCompararTodas = new JButton("4. Comparar todas las estrategias");
    private final JButton btnCompararDos = new JButton("5. Comparar 2 estrategias");

    //Cuando exista PanelPuntos, cambiar este JPanel por: new PanelPuntos()
    private final JPanel panelDibujo = new JPanel();

    private final JTextArea txtResultados = new JTextArea(10, 0);

    public VentanaPrincipal() {
        super("Práctica 1 AMC - Par de puntos más cercano");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        //OESTE: GridLayout de 1 columna (0 filas = tantas como botones).
        //Se mete dentro de otro panel en su zona NORTH para que los botones
        //queden arriba con su altura normal y no se estiren a toda la ventana
        JPanel columnaBotones = new JPanel(new GridLayout(0, 1, 0, 5));
        columnaBotones.add(btnCrearTSP);
        columnaBotones.add(btnCargar);
        columnaBotones.add(btnComprobar);
        columnaBotones.add(btnCompararTodas);
        columnaBotones.add(btnCompararDos);

        JPanel oeste = new JPanel(new BorderLayout());
        oeste.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 0));
        oeste.add(columnaBotones, BorderLayout.NORTH);
        add(oeste, BorderLayout.WEST);

        //CENTRO: zona de dibujo. Sin preferredSize un panel vacío mide 0
        panelDibujo.setPreferredSize(new Dimension(600, 500));
        panelDibujo.setBackground(Color.WHITE);
        panelDibujo.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        add(panelDibujo, BorderLayout.CENTER);

        //SUR: resultados en modo texto. Monospaced para que las columnas de las tablas cuadren
        txtResultados.setEditable(false);
        txtResultados.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        add(new JScrollPane(txtResultados), BorderLayout.SOUTH);

        //Qué hace cada botón
        btnCrearTSP.addActionListener(e -> crearTSP());
        btnCargar.addActionListener(e -> cargarDataset());
        btnComprobar.addActionListener(e -> comprobarEstrategias());
        btnCompararTodas.addActionListener(e -> compararTodas());
        btnCompararDos.addActionListener(e -> compararDos());

        pack();                        //ajusta la ventana al tamaño de su contenido
        setLocationRelativeTo(null);   //centrada en la pantalla
    }

    //Opción 1: preguntar n (JOptionPane) y crear datasetN.tsp
    private void crearTSP() {
        // TODO
    }

    //Opción 2: elegir un .tsp (JFileChooser) o generar uno aleatorio y cargarlo en memoria
    private void cargarDataset() {
        // TODO
    }

    //Opción 3: aplicar las 4 estrategias al dataset cargado y mostrar la tabla
    private void comprobarEstrategias() {
        // TODO
    }

    //Opción 4: tiempos medios de las 4 estrategias para varias tallas
    private void compararTodas() {
        // TODO
    }

    //Opción 5: tiempos y distancias calculadas de 2 estrategias
    private void compararDos() {
        // TODO
    }

    public static void main(String[] args) {
        //Swing debe crearse desde su propio hilo (el de eventos)
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}
