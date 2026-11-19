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
 *
 * @author Airam
 */
public class ControladorConexion implements ActionListener{

    private VistaConexion vC;
    private VistaMensajes vM;
    
    public ControladorConexion() {
        
        this.vC = new VistaConexion();
        this.vM = new VistaMensajes();
        vC.jButtonEntrar.addActionListener(this);
        vC.jButtonCancelar.addActionListener(this);
        
        vC.setLocationRelativeTo(null);
        vC.getRootPane().setDefaultButton(vC.jButtonEntrar);
        vC.setVisible(true);
    }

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
    
    private void conectar(){
        String usuario = vC.campo_rellenar_nom_usuario.getText();
        String pass = new String(vC.campo_rellenar_passwd.getPassword());
        
        try{
            SessionFactory sf = HibernateUtil.buildSessionFactory(usuario, pass);
            vM.Mensaje(vC, "Conexión realizada correctamente", "Conexión","info" );
            new ControladorPrincipal(sf);
            vC.dispose();
        }catch(Exception ex){
            vM.Mensaje(vC, ex.getMessage(), "Error de Conexion", "error");
        }
    }

}
