/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Guia;
import Modelo.GuiaDAO;
import Vista.GestionTablasGuia;
import Vista.VistaGestionGuias;
import Vista.VistaMensajes;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 *
 * @author Airam
 */
public class ControladorGuia {

    private final SessionFactory sessionFactory;
    private final GuiaDAO guiaDAO;
    private VistaGestionGuias vGuias;
    private VistaMensajes vMensaje;

    public ControladorGuia(SessionFactory sessionFactory, VistaGestionGuias vGuias) {
        this.sessionFactory = sessionFactory;
        this.guiaDAO = new GuiaDAO();
        this.vGuias = vGuias;
        this.vMensaje = new VistaMensajes();
    }

    public void inicializarVista() {
        GestionTablasGuia.dibujarTablaGuias(vGuias);
        refrescaTablaGuias();
    }

    private void refrescaTablaGuias() {

        Session sesion = null;
        Transaction tr = null;
        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            
            List<Guia> guias = guiaDAO.listaGuias(sesion);
            GestionTablasGuia.vaciarTablaGuias();
            GestionTablasGuia.rellenarTablaGuias(guias);
            tr.commit();
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(null, "Error en la petición de guias\n" + e.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }

        }
    }

    /*private void modificarTlf() {

        Session sesion = null;
        Transaction tr = null;

        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            String email, tlf = "";
            System.out.println("Email del guia a buscar: ");
            email = sc.nextLine();
            System.out.println("Nuevo telefono: ");
            tlf = sc.nextLine();

            if (!guiaDAO.existeEmail(sesion, email)) {
                throw new IllegalArgumentException("Email no existente en la BD");
            }

            Guia g = guiaDAO.buscarPorEmail(sesion, email);
            guiaDAO.actualizarTlf(g, tlf);

            tr.commit();
            System.out.println("Telefono modificado correctamente");

        } catch (IllegalArgumentException e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            System.out.println("Datos no validos " + e.getMessage());

        } catch (HibernateException e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            System.out.println("Error inesperado: " + e.getMessage());

        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }*/

}
