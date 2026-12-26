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
 *
 * @author Airam
 */
public class ControladorPrincipal implements ActionListener {

    private final SessionFactory sessionFactory;
    private VistaPrincipal vP;
    private CardLayout cartas;
    private VistaInicio vInicio;
    private VistaGestionAventuras vAventuras;
    private VistaGestionClientes vClientes;
    private VistaGestionGuias vGuias;

    public ControladorPrincipal(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        this.vP = new VistaPrincipal();

        addPaneles();

        addListeners();

        cartas.show(vP.getContentPane(), "Inicio");
        vP.pack();
        vP.setLocationRelativeTo(null);
        vP.setVisible(true);
    }

    private void addPaneles() {
        cartas = new CardLayout();
        vP.getContentPane().setLayout(cartas);

        vInicio = new VistaInicio();
        vAventuras = new VistaGestionAventuras();
        vClientes = new VistaGestionClientes();
        vGuias = new VistaGestionGuias();

        vP.getContentPane().add(vInicio, "Inicio");
        vP.getContentPane().add(vAventuras, "Aventuras");
        vP.getContentPane().add(vClientes, "Clientes");
        vP.getContentPane().add(vGuias, "Guias");

        //Inicializar tablas de clientes
        GestionTablasCliente.inicializarTablaClientes(vClientes);
        ControladorCliente cCli = new ControladorCliente(sessionFactory, vClientes);
        cCli.inicializarVista();
                
        //Inicializar la de guias
        GestionTablasGuia.inicializarTablaGuias(vGuias);
        ControladorGuia cG = new ControladorGuia(sessionFactory, vGuias);
        cG.inicializarVista();
        
        //Inicializar la de aventuras
        GestionTablasAventuras.inicializarTablaAventuras(vAventuras);
        ControladorAventura cA = new ControladorAventura(sessionFactory, vAventuras);
        cA.inicializarVista();
    }
    

    private void addListeners() {
        vP.jMenuItem_Inicio.addActionListener(this);
        vP.jMenuItem_Aventuras.addActionListener(this);
        vP.jMenuItem_Clientes.addActionListener(this);
        vP.jMenuItem_Guias.addActionListener(this);
        vP.jMenuItem_Salir.addActionListener(this);
        vP.jMenuItem_Reservas.addActionListener(this);
        vP.jMenuItem_Estadisticas.addActionListener(this);

        vP.addWindowListener(new WindowAdapter()
        {
            @Override
            public void windowClosing
            (WindowEvent e){
            salir();
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getActionCommand().equals("Salir")) {
            salir();
        }else if(e.getActionCommand().equals("Reservas")){
            new ControladorReserva(sessionFactory);
        }else if(e.getActionCommand().equals("Estadisticas")){
            new ControladorEstadisticas(sessionFactory);
        } 
        else {
            cartas.show(vP.getContentPane(), e.getActionCommand());
        }
    }

    private void salir() {
        HibernateUtil.close();
        vP.dispose();
        System.exit(0);
    }

}
