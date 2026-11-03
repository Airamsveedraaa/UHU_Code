/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package Aplicacion;

import Config.HibernateUtil;
import Controlador.ControladorPrincipal;
import java.util.Scanner;
import org.hibernate.SessionFactory;

/**
 * Clase principal que hace uso de los Modelos de la BD y los usa contra la BD
 * junto a una sesión y transacción
 *
 * @author Airam
 */
public class Practica2 {

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        SessionFactory sessionFactory = null;
        try {
// Se inicializa Hibernate
            sessionFactory = HibernateUtil.getSessionFactory();
// Se inicia la aplicación
            new ControladorPrincipal(sessionFactory);
        } catch (ExceptionInInitializerError e) {
            System.out.println("Error al inicializar Hibernate: " + e.getCause());
        } catch (Exception e) {
            System.out.println("Error durante la ejecución de la aplicación: " + e.getMessage());
        } finally {
            if (sessionFactory != null && !sessionFactory.isClosed()) {
                sessionFactory.close();
            }
        }
    }
}
