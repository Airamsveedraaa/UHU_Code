/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.TurnoDAO;
import org.hibernate.SessionFactory;

/**
 *
 * @author Airam
 */
public class ControladorTurno {

    private final SessionFactory sessionFactory;
    private final TurnoDAO turnoDAO;
    
    
    public ControladorTurno(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        this.turnoDAO = new TurnoDAO();
    }
    
}
