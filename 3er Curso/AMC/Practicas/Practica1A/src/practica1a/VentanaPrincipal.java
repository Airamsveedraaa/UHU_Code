package practica1a;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * Ventana principal de la práctica, montada por código (sin editor visual).
 *
 *  - Oeste: columna con los 5 botones (una opción del enunciado cada uno)
 *  - Centro: zona de dibujo (aquí irá PanelPuntos)
 *  - Sur: texto con los resultados (las tablas de las opciones 3, 4 y 5)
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

    //Zona de dibujo de los puntos y de la solucion
    private final PanelPuntos panelDibujo = new PanelPuntos();

    private final JTextArea txtResultados = new JTextArea(10, 0);

    //el dataset se guarda aqui para que lo use la opcion 3
    //Dataset cargado en memoria con la opcion 2
    private ArrayList<Punto> datos = new ArrayList<>();
    private String nombreDataset = "";

    public VentanaPrincipal() {
        super("Práctica 1 AMC - Par de puntos más cercano");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        //panel=contenedor de componentes y le pone GridLayout(filas, columnas, huecoHorizontal,huecoVertical)
            //hueco: entre cada boton y el siguiente
        //OESTE: GridLayout de 1 columna (0 filas = tantas como botones).
        //Se mete dentro de otro panel en su zona NORTH para que los botones
        //queden arriba con su altura normal y no se estiren a toda la ventana
        JPanel columnaBotones = new JPanel(new GridLayout(0, 1, 0, 5));
        
        //meter botones en la columna
        columnaBotones.add(btnCrearTSP);
        columnaBotones.add(btnCargar);
        columnaBotones.add(btnComprobar);
        columnaBotones.add(btnCompararTodas);
        columnaBotones.add(btnCompararDos);

        JPanel oeste = new JPanel(new BorderLayout());
        oeste.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 0)); //para q los botones no queden pegados a borde
        oeste.add(columnaBotones, BorderLayout.NORTH);
        add(oeste, BorderLayout.WEST); //mete el panel oeste en la zona izq de la ventana

        //CENTRO: zona de dibujo. Sin preferredSize un panel vacío mide 0
        panelDibujo.setPreferredSize(new Dimension(600, 500));
        panelDibujo.setBackground(Color.WHITE);
        panelDibujo.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        add(panelDibujo, BorderLayout.CENTER); //lo mete en la ventana

        //SUR: resultados en modo texto. Monospaced para que las columnas de las tablas cuadren
        txtResultados.setEditable(false); //cuadro de texto (tablas) es solo de lectura
        txtResultados.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        add(new JScrollPane(txtResultados), BorderLayout.SOUTH); //añadir barras de desplazamiento

        //Qué hace cada botón
        btnCrearTSP.addActionListener(e -> crearTSP());
        btnCargar.addActionListener(e -> cargarDataset());
        btnComprobar.addActionListener(e -> comprobarEstrategias());
        btnCompararTodas.addActionListener(e -> compararTodas());
        btnCompararDos.addActionListener(e -> compararDos());

        pack(); //ajusta la ventana al tamaño de su contenido
        setLocationRelativeTo(null); //centrada en la pantalla
    }

    //Opción 1: preguntar n (JOptionPane) y crear datasetN.tsp
    //Cada boton llama a su metodo (addActionListener en el constructor) y hace lo mismo que su case de MenuTexto
    private void crearTSP() {
        try {
            //showInputDialog abre una ventanita para escribir y devuelve el texto (null si se cancela)
            int n = Integer.parseInt(JOptionPane.showInputDialog(this, "Numero de puntos:"));
            boolean peor = preguntarPeorCaso();
            FicheroTSP.crearAleatorio(n, peor, "");
            //setText escribe en el cuadro de texto de abajo
            txtResultados.setText("Creado dataset" + n + ".tsp");
        } catch (Exception e) {
            //Entra si se cancela, si no se escribe un numero o si falla al guardar
            JOptionPane.showMessageDialog(this, "No se ha creado el fichero");
        }
    }

    //Opción 2: elegir un .tsp (JFileChooser) o generar uno aleatorio y cargarlo en memoria
    private void cargarDataset() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre del fichero .tsp (vacio para generar uno aleatorio):");
        if (nombre == null) {
            return;
        }
        nombre = nombre.trim();
        try {
            if (nombre.isEmpty()) {
                int n = Integer.parseInt(JOptionPane.showInputDialog(this, "Numero de puntos:"));
                boolean peor = preguntarPeorCaso();
                //crearAleatorio guarda datasetN.tsp y devuelve los puntos
                datos = FicheroTSP.crearAleatorio(n, peor, "");
                nombreDataset = "dataset" + n + ".tsp";
            } else {
                datos = FicheroTSP.leer(nombre);
                nombreDataset = nombre;
            }
            txtResultados.setText("Cargado " + nombreDataset + " con " + datos.size() + " puntos");
            //Dibuja los puntos, todavia sin solucion
            panelDibujo.setDatos(datos, null);
        } catch (Exception e) {
            //showMessageDialog muestra un mensaje con un boton Aceptar
            JOptionPane.showMessageDialog(this, "No se ha podido cargar: " + e.getMessage());
        }
    }

    //Opción 3: aplicar las 4 estrategias al dataset cargado y mostrar la tabla
    private void comprobarEstrategias() {
        if (datos.size() < 2) {
            JOptionPane.showMessageDialog(this, "Primero carga un dataset (opcion 2)");
            return;
        }
        //La misma tabla que en consola, pero escrita en el cuadro de texto en vez de con println
        txtResultados.setText(Estrategias.comprobar(datos, nombreDataset));
        //Coloca el cursor al principio para que el cuadro se quede arriba y se vea la primera linea
        txtResultados.setCaretPosition(0);
        //El exhaustivo no ordena la lista, asi que se puede usar con datos directamente para dibujar la solucion
        panelDibujo.setDatos(datos, Algoritmos.exhaustivo(datos));
    }

    //Opción 4: tiempos medios de las 4 estrategias para varias tallas
    private void compararTodas() {
        boolean peor = preguntarPeorCaso();
        double[][] tiempos = Estrategias.medirTiempos(peor);
        txtResultados.setText(Estrategias.tablaTiempos(tiempos, peor));
        txtResultados.setCaretPosition(0);

        //Se aprovechan los mismos tiempos de la tabla para dibujar la grafica con PanelGrafica
        //Ventana nueva con la grafica de los tiempos
        JFrame ventanaGrafica = new JFrame("Tiempos de las estrategias");
        ventanaGrafica.add(new PanelGrafica(tiempos));
        ventanaGrafica.setSize(700, 500);
        ventanaGrafica.setVisible(true);
    }

    //Opción 5: tiempos y distancias calculadas de 2 estrategias
    private void compararDos() {
        //Las 4 estrategias numeradas, para elegir escribiendo el numero
        String lista = "1. Exhaustivo\n2. ExhaustivoPoda\n3. DivideVenceras\n4. DyVMejorado\n";
        try {
            //Se resta 1 porque se escribe de 1 a 4 y las posiciones van de 0 a 3
            int e1 = Integer.parseInt(JOptionPane.showInputDialog(this, lista + "Primera estrategia:")) - 1;
            int e2 = Integer.parseInt(JOptionPane.showInputDialog(this, lista + "Segunda estrategia:")) - 1;
            if (e1 < 0 || e1 > 3 || e2 < 0 || e2 > 3 || e1 == e2) {
                JOptionPane.showMessageDialog(this, "Tienen que ser dos estrategias distintas del 1 al 4");
                return;
            }
            boolean peor = preguntarPeorCaso();
            txtResultados.setText(Estrategias.compararDos(e1, e2, peor));
            txtResultados.setCaretPosition(0);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Tienes que escribir un numero del 1 al 4");
        }
    }

    //true si se contesta s: peor caso, todos los puntos con la misma x
    private boolean preguntarPeorCaso() {
        String respuesta = JOptionPane.showInputDialog(this, "¿Peor caso, todos los puntos con la misma x? (s/n)");
        //Si se cancela, respuesta es null y se toma el caso medio
        return respuesta != null && respuesta.trim().equalsIgnoreCase("s");
    }

    public static void main(String[] args) {
        //Swing debe crearse desde su propio hilo (el de eventos)
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}
