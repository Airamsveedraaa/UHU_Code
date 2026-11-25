/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Aventura;
import Modelo.AventuraDAO;
import Vista.GestionTablasAventuras;
import Vista.VistaGestionAventuras;
import Vista.VistaMensajes;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 *
 * @author Airam
 */
public class ControladorAventura {

    private final SessionFactory sessionFactory;
    private final AventuraDAO aventuraDAO;
    private VistaGestionAventuras vAventuras;
    private VistaMensajes vMensaje;

    public ControladorAventura(SessionFactory sessionFactory, VistaGestionAventuras vAventuras) {
        this.sessionFactory = sessionFactory;
        this.aventuraDAO = new AventuraDAO();
        this.vAventuras = vAventuras;
        this.vMensaje = new VistaMensajes();
    }

    public void inicializarVista() {
        GestionTablasAventuras.dibujarTablaAventuras(vAventuras);
        refrescaTablaAventuras();
    }

    private void refrescaTablaAventuras() {

        Session sesion = null;
        Transaction tr = null;
        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            
            List<Aventura> aventuras = aventuraDAO.listaAventuras(sesion);
            GestionTablasAventuras.vaciarTablaAventuras();
            GestionTablasAventuras.rellenarTablaAventuras(aventuras);
            tr.commit();
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(null, "Error en la petición de aventuras\n" + e.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }

        }
    }
}
