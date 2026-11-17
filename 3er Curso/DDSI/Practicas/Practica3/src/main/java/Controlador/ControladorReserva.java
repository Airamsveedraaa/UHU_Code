/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.ReservaDAO;
import org.hibernate.SessionFactory;

/**
 *
 * @author Airam
 */
public class ControladorReserva {
    
    private final SessionFactory sessionFactory;
    private final ReservaDAO reservaDAO;
    
    
    public ControladorReserva(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        this.reservaDAO = new ReservaDAO();
    }
}
