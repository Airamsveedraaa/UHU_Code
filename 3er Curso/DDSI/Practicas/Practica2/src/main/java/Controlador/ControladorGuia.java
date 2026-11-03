/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.GuiaDAO;
import org.hibernate.SessionFactory;

/**
 *
 * @author Airam
 */
public class ControladorGuia {
    
    private final SessionFactory sessionFactory;
    private final GuiaDAO guiaDAO;
    
    
    public ControladorGuia(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        this.guiaDAO = new GuiaDAO();
    }
    
}
