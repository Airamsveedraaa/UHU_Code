/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Config.HibernateUtil;
import Vista.VistaConexion;
import Vista.VistaMensajes;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import org.hibernate.SessionFactory;

/**
 * Controlador de la ventana de acceso. Recoge el usuario y la contraseña,
 * intenta conectar con la base de datos y, si lo consigue, abre la ventana
 * principal. Si falla, muestra la causa y deja la ventana abierta para volver a
 * intentarlo.
 *
 * @author Airam
 */
public class ControladorConexion implements ActionListener{

    /** Ventana de acceso (usuario y contraseña). */
    private VistaConexion vC;
    /** Vista para mostrar mensajes emergentes. */
    private VistaMensajes vM;
    
    /**
     * Crea la ventana de acceso, registra este controlador como oyente de sus
     * botones y la muestra centrada en la pantalla.
     */
    public ControladorConexion() {
        
        // PASO 1: crear la ventana de acceso y la de mensajes
        this.vC = new VistaConexion();
        this.vM = new VistaMensajes();
        // PASO 2: registrar los oyentes de los botones
        // Sin addActionListener, los botones no avisarían a este controlador al pulsarse
        vC.jButtonEntrar.addActionListener(this);
        vC.jButtonCancelar.addActionListener(this);
        
        // PASO 3: centrar, poner Entrar como botón por defecto y mostrar
        // null = centrada en la pantalla
        vC.setLocationRelativeTo(null);
        // Botón por defecto: pulsar Intro equivale a pulsar Entrar
        vC.getRootPane().setDefaultButton(vC.jButtonEntrar);
        vC.setVisible(true);
    }

    /**
     * Atiende los botones de la ventana de acceso según su actionCommand:
     * "EntrarAplicacion" intenta conectar y "SalirDialogoConexion" cierra la
     * aplicación.
     *
     * @param e evento con el actionCommand del botón pulsado
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getActionCommand().equals("EntrarAplicacion"))
        {
            conectar();
        }
        else if(e.getActionCommand().equals("SalirDialogoConexion")){
            vC.dispose();
            System.exit(0);
        }
    }
    
    /**
     * Intenta conectar con las credenciales escritas. Si lo consigue, abre la
     * ventana principal y cierra la de acceso; si no, muestra el motivo y deja
     * la ventana abierta para reintentar.
     */
    private void conectar(){
        // PASO 1: leer usuario y contraseña de la ventana
        String usuario = vC.campo_rellenar_nom_usuario.getText();
        // getPassword() devuelve char[] (más seguro que String); se convierte para pasarlo a Hibernate
        String pass = new String(vC.campo_rellenar_passwd.getPassword());
        
        try{
            // PASO 2: intentar conectar; si las credenciales fallan salta la excepción al catch
            // Si las credenciales son incorrectas o no hay conexión, lanza excepción -> catch
            SessionFactory sf = HibernateUtil.buildSessionFactory(usuario, pass);
            // PASO 3: conectado: avisar, abrir la ventana principal y cerrar la de acceso
            vM.Mensaje(vC, "Conexión realizada correctamente", "Conexión","info" );
            // Se abre la ventana principal pasándole la SessionFactory, que usarán todos los controladores
            new ControladorPrincipal(sf);
            vC.dispose();
        }catch(Exception ex){
            // No se cierra la ventana: el usuario puede corregir las credenciales y reintentar
            vM.Mensaje(vC, ex.getMessage(), "Error de Conexion", "error");
        }
    }

}
