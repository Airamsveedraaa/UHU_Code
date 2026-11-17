/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Turno;
import Modelo.TurnoDAO;
import Vista.VistaTurno;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 *
 * @author Airam
 */
public class ControladorTurno {

    private final SessionFactory sessionFactory;
    private final TurnoDAO turnoDAO;
    private final VistaTurno vistaT = new VistaTurno();
    Scanner sc = new Scanner(System.in);

    public ControladorTurno(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        this.turnoDAO = new TurnoDAO();
        menuTurno();
    }

    public void menuTurno() {

        String opcion = "";

        do {
            vistaT.mostrarMenuTurno();
            opcion = sc.nextLine();

            switch (opcion) {
                case "1":
                    List<Turno> turnos = getTurnosPorCapacidad();
                    vistaT.mostratTurnosPorCapacidad(turnos);
                    break;
                case "2":
                    System.out.println("Volviendo...");
                    break;
                default: 
                    System.out.println("Opcion invalida");
                    break;
            }

        } while (!opcion.equals("2"));
    }

    private List<Turno> getTurnosPorCapacidad() {
        Session sesion = null;
        Transaction tr = null;

        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();            
            List<Turno> turnos = turnoDAO.getTurnosPorCapacidad(sesion);
            tr.commit();
            return turnos;

        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            System.out.println("Error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        return new ArrayList<Turno>();
    }
}
