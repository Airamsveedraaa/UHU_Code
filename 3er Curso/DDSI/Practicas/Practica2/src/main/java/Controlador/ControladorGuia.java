/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Guia;
import Modelo.GuiaDAO;
import Vista.VistaGuia;
import java.util.List;
import java.util.Scanner;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

/**
 *
 * @author Airam
 */
public class ControladorGuia {

    private final SessionFactory sessionFactory;
    private final GuiaDAO guiaDAO;
    private final VistaGuia vistaG = new VistaGuia();
    Scanner sc = new Scanner(System.in);

    public ControladorGuia(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        this.guiaDAO = new GuiaDAO();
        menuGuia();
    }

    private void menuGuia() {

        String opcion = "";
        do {
            vistaG.mostrarMenuGuia();
            opcion = sc.nextLine();
            switch (opcion) {

                case "1":

                    modificarTlf();

                    break;
                case "2":
                    System.out.println("Volviendo al menu principal...");
                    break;
                default:
                    System.out.println("Opcion no valida");
            }
        } while (!opcion.equals("2"));
    }

    private void modificarTlf() {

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
    }

}
