package practica2;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Ventana principal, montada por codigo como la de la practica 1.
 *
 * - Oeste: botones para cargar el automata, campo de la cadena y botones para
 * simular - Centro: dibujo del automata (PanelAutomata) - Sur: cuadro de texto
 * con las transiciones que se van haciendo
 *
 * @author Airam
 * @author Laura
 */
public class VentanaPrincipal extends JFrame {

    private final JButton btnFichero = new JButton("Cargar desde fichero");
    private final JButton btnTeclado = new JButton("Introducir a mano");
    private final JTextField txtCadena = new JTextField(12); //Campo para la cadena
    private final JButton btnPaso = new JButton("Paso a paso");
    private final JButton btnTodo = new JButton("Simular de una vez");
    private final JLabel lblResultado = new JLabel(""); //ACEPTADA/RECHAZADA

    private final PanelAutomata panelDibujo = new PanelAutomata();
    private final JTextArea txtPasos = new JTextArea(10, 0);

    //Automata cargado (null hasta que se carga uno)
    private Simulacion sim = null;
    //true mientras se esta simulando paso a paso una cadena que todavia no ha terminado
    private boolean enCurso = false;

    public VentanaPrincipal() {
        super("Práctica 2 AMC - Simulador de AFD y AFND");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));
        //OESTE: columna con los botones, igual que en la practica 1
        JPanel columna = new JPanel(new GridLayout(0, 1, 0, 5));
        columna.add(btnFichero);
        columna.add(btnTeclado);
        columna.add(new JLabel("Cadena de entrada:"));
        columna.add(txtCadena);
        columna.add(btnPaso);
        columna.add(btnTodo);
        //Letra mas grande y en negrita para el resultado
        lblResultado.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        columna.add(lblResultado);

        JPanel oeste = new JPanel(new BorderLayout());
        oeste.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 0));
        oeste.add(columna, BorderLayout.NORTH);
        add(oeste, BorderLayout.WEST);

        //CENTRO: dibujo del automata
        panelDibujo.setPreferredSize(new Dimension(650, 450));
        panelDibujo.setBackground(Color.WHITE);
        panelDibujo.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        add(panelDibujo, BorderLayout.CENTER);

        //SUR: pasos de la simulacion
        txtPasos.setEditable(false);
        txtPasos.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        add(new JScrollPane(txtPasos), BorderLayout.SOUTH);

        //Que hace cada boton
        btnFichero.addActionListener(e -> cargarFichero());
        btnTeclado.addActionListener(e -> introducirAMano());
        btnPaso.addActionListener(e -> pasoAPaso());
        btnTodo.addActionListener(e -> simularTodo());

        pack();
        setLocationRelativeTo(null);
    }

    //Abre una ventana para elegir el fichero y carga el automata
    private void cargarFichero() {
        //JFileChooser es la ventana de "Abrir archivo". "." = empieza en la carpeta del proyecto
        JFileChooser selector = new JFileChooser(".");
        //showOpenDialog devuelve APPROVE_OPTION si se ha elegido un fichero (y no se ha cancelado)
        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            //getSelectedFile().getPath() = ruta completa del fichero elegido
            String ruta = selector.getSelectedFile().getPath();
            try {
                cargar(LectorAutomata.leerFichero(ruta));
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "No se ha podido cargar: " + e.getMessage());
            }
        }
    }

    //Abre un cuadro de texto para escribir el automata con el formato del fichero
    private void introducirAMano() {
        //Se rellena con un ejemplo para que se vea el formato
        JTextArea area = new JTextArea(
                "TIPO: AFD\n"
                + "ESTADOS: q0 q1 q2 q3\n"
                + "INICIAL: q0\n"
                + "FINALES: q2 q3\n"
                + "TRANSICIONES:\n"
                + "q0 '0' q1\n"
                + "q0 '1' q2\n"
                + "q1 '1' q3\n"
                + "q2 '0' q1\n"
                + "FIN\n", 15, 30);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        //showConfirmDialog muestra el cuadro de texto con los botones Aceptar y Cancelar
        int respuesta = JOptionPane.showConfirmDialog(this, new JScrollPane(area),
                "Escribe el automata (AFND: TIPO: AFND y bloque TRANSICIONES LAMBDA:)",
                JOptionPane.OK_CANCEL_OPTION);
        if (respuesta == JOptionPane.OK_OPTION) {
            try {
                cargar(LectorAutomata.leerTexto(area.getText()));
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Automata no valido: " + e.getMessage());
            }
        }
    }

    //Guarda el automata nuevo, lo dibuja y lo muestra en el cuadro de texto
    private void cargar(Simulacion nueva) {
        sim = nueva;
        enCurso = false;
        //Se coloca en el estado inicial (sin cadena) para que el dibujo lo marque
        sim.empezar("");
        panelDibujo.setSimulacion(sim);
        lblResultado.setText(" ");
        txtPasos.setText("Automata cargado:\n" + sim.descripcion());
        txtPasos.setCaretPosition(0);
    }

    //Cada pulsacion avanza un simbolo
    private void pasoAPaso() {
        if (sim == null) {
            JOptionPane.showMessageDialog(this, "Primero carga un automata");
            return;
        }

        //Si no hay simulacion en marcha, o se ha cambiado la cadena, se empieza de nuevo
        if (!enCurso || !txtCadena.getText().equals(sim.getCadena())) {
            sim.empezar(txtCadena.getText());
            txtPasos.setText(sim.textoInicio() + "\n");
            lblResultado.setText(" ");
            enCurso = true;
        } else {
            //append anade texto al final del cuadro sin borrar lo anterior
            txtPasos.append(sim.paso() + "\n");
        }

        //Cuando ya no quedan simbolos se muestra el resultado
        if (sim.terminada()) {
            txtPasos.append(sim.textoResultado() + "\n");
            mostrarResultado();
            enCurso = false;
        }
        panelDibujo.repaint();   //vuelve a dibujar para resaltar el paso nuevo
    }

    //Simula toda la cadena de golpe
    private void simularTodo() {
        if (sim == null) {
            JOptionPane.showMessageDialog(this, "Primero carga un automata");
            return;
        }
        txtPasos.setText(sim.simularTodo(txtCadena.getText()));
        txtPasos.setCaretPosition(0);
        mostrarResultado();
        enCurso = false;
        panelDibujo.repaint();
    }

    //Escribe ACEPTADA en verde o RECHAZADA en rojo
    private void mostrarResultado() {
        if (sim.aceptada()) {
            lblResultado.setForeground(new Color(0, 140, 0));
            lblResultado.setText("ACEPTADA");
        } else {
            lblResultado.setForeground(Color.RED);
            lblResultado.setText("RECHAZADA");
        }
    }

    public static void main(String[] args) {
//Swing debe crearse desde su propio hilo (el de eventos)
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }

}
