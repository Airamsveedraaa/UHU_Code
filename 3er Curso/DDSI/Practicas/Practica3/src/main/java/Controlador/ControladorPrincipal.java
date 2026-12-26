/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Config.HibernateUtil;
import Vista.GestionTablasAventuras;
import Vista.GestionTablasCliente;
import Vista.GestionTablasGuia;
import Vista.VistaGestionAventuras;
import Vista.VistaGestionClientes;
import Vista.VistaGestionGuias;
import Vista.VistaInicio;
import Vista.VistaPrincipal;
import java.awt.CardLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import org.hibernate.SessionFactory;

/**
 * Controlador de la ventana principal. Monta los paneles (Inicio, Aventuras,
 * Clientes y Guías) sobre un CardLayout, crea sus controladores, atiende la
 * barra de menús y cierra la conexión al salir.
 * <p>
 * Las ventanas de Reservas y Estadísticas son modales y tienen su propio
 * controlador, que se crea nuevo cada vez que se abren desde el menú
 * Utilidades.
 *
 * @author Airam
 */
public class ControladorPrincipal implements ActionListener {

    /** Conexión con la base de datos; se pasa a todos los controladores. */
    private final SessionFactory sessionFactory;
    /** Ventana principal con la barra de menús. */
    private VistaPrincipal vP;
    /** Layout que muestra un único panel cada vez (como una baraja de cartas). */
    private CardLayout cartas;
    /** Panel de inicio. */
    private VistaInicio vInicio;
    /** Panel de gestión de aventuras. */
    private VistaGestionAventuras vAventuras;
    /** Panel de gestión de clientes. */
    private VistaGestionClientes vClientes;
    /** Panel de gestión de guías. */
    private VistaGestionGuias vGuias;

    /**
     * Crea la ventana principal, añade los paneles, registra los oyentes y la
     * muestra centrada con el panel de inicio.
     *
     * @param sessionFactory conexión abierta en la ventana de acceso
     */
    public ControladorPrincipal(SessionFactory sessionFactory) {
        // PASO 1: guardar la conexión (la necesitan todos los controladores) y crear la ventana
        this.sessionFactory = sessionFactory;
        this.vP = new VistaPrincipal();

        // PASO 2: montar los paneles en el CardLayout y crear sus controladores
        addPaneles();

        // PASO 3: registrar los oyentes del menú y del cierre de la ventana
        addListeners();

        // PASO 4: empezar mostrando el panel de inicio, ajustar tamaño, centrar y mostrar
        // show(contenedor, nombre): muestra la "carta" que se añadió con ese nombre
        cartas.show(vP.getContentPane(), "Inicio");
        // pack() ajusta el tamaño de la ventana a sus componentes; después se centra y se muestra
        vP.pack();
        vP.setLocationRelativeTo(null);
        vP.setVisible(true);
    }

    /**
     * Pone el CardLayout en la ventana, añade los cuatro paneles con su nombre
     * y crea el controlador de cada panel de gestión.
     */
    private void addPaneles() {
        // PASO 1: poner un CardLayout como layout de la ventana
        cartas = new CardLayout();
        vP.getContentPane().setLayout(cartas);

        // PASO 2: crear los cuatro paneles
        vInicio = new VistaInicio();
        vAventuras = new VistaGestionAventuras();
        vClientes = new VistaGestionClientes();
        vGuias = new VistaGestionGuias();

        // PASO 3: añadir cada panel como una "carta" con su nombre
        // El nombre de cada carta coincide con el actionCommand de su opción de menú,
        // así actionPerformed puede hacer cartas.show(..., e.getActionCommand())
        vP.getContentPane().add(vInicio, "Inicio");
        vP.getContentPane().add(vAventuras, "Aventuras");
        vP.getContentPane().add(vClientes, "Clientes");
        vP.getContentPane().add(vGuias, "Guias");

        // PASO 4: para cada panel de gestión, preparar su tabla, crear su controlador
        // (que registra los botones) y cargar sus datos
        // Clientes: se prepara la tabla, se crea su controlador y se cargan los datos
        GestionTablasCliente.inicializarTablaClientes(vClientes);
        ControladorCliente cCli = new ControladorCliente(sessionFactory, vClientes);
        cCli.inicializarVista();
                
        // Guías: igual que clientes
        GestionTablasGuia.inicializarTablaGuias(vGuias);
        ControladorGuia cG = new ControladorGuia(sessionFactory, vGuias);
        cG.inicializarVista();
        
        // Aventuras: igual que clientes
        GestionTablasAventuras.inicializarTablaAventuras(vAventuras);
        ControladorAventura cA = new ControladorAventura(sessionFactory, vAventuras);
        cA.inicializarVista();
    }
    

    /**
     * Registra este controlador como oyente de todas las opciones de menú y
     * del cierre de la ventana.
     */
    private void addListeners() {
        vP.jMenuItem_Inicio.addActionListener(this);
        vP.jMenuItem_Aventuras.addActionListener(this);
        vP.jMenuItem_Clientes.addActionListener(this);
        vP.jMenuItem_Guias.addActionListener(this);
        vP.jMenuItem_Salir.addActionListener(this);
        vP.jMenuItem_Reservas.setActionCommand("Reservas");
        vP.jMenuItem_Reservas.addActionListener(this);
        vP.jMenuItem_Estadisticas.addActionListener(this);

        // WindowAdapter: clase con todos los métodos de WindowListener vacíos; solo se
        // sobrescribe windowClosing (la X de la ventana). La ventana tiene
        // DO_NOTHING_ON_CLOSE, así que es este método quien cierra la conexión y sale.
        vP.addWindowListener(new WindowAdapter()
        {
            @Override
            public void windowClosing
            (WindowEvent e){
            salir();
            }
        });
    }

    /**
     * Atiende las opciones de menú según su actionCommand: "Salir" cierra la
     * aplicación, "Reservas" y "Estadisticas" abren su ventana modal, y el
     * resto (Inicio, Aventuras, Clientes, Guias) muestran su panel.
     *
     * @param e evento con el actionCommand de la opción elegida
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getActionCommand().equals("Salir")) {
            salir();
        }else if(e.getActionCommand().equals("Reservas")){
            // El constructor monta y muestra la ventana modal; no hace falta guardar el objeto
            new ControladorReserva(sessionFactory);
        }else if(e.getActionCommand().equals("Estadisticas")){
            new ControladorEstadisticas(sessionFactory);
        } 
        else {
            // El actionCommand coincide con el nombre de la carta del panel
            cartas.show(vP.getContentPane(), e.getActionCommand());
        }
    }

    /**
     * Cierra la conexión con la base de datos, la ventana y la aplicación.
     */
    private void salir() {
        // PASO 1: cerrar la conexión con la BD; PASO 2: cerrar la ventana; PASO 3: terminar el programa
        HibernateUtil.close();
        vP.dispose();
        System.exit(0);
    }

}
