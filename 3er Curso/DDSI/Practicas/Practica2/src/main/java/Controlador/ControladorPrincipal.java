/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Vista.VistaPrincipal;
import java.util.Scanner;
import org.hibernate.SessionFactory;

/**
 *
 * @author Airam
 */
public class ControladorPrincipal {

    private final SessionFactory sessionFactory;
    private final VistaPrincipal vista = new VistaPrincipal();
    private final Scanner sc = new Scanner(System.in);

    public ControladorPrincipal(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        menu();
    }

    private void menu() { // Suponemos que el programa se gestiona con este menú
       
        String opcion = "";
        do {
            vista.mostrarMenu();
            opcion = sc.nextLine();

            switch (opcion) {
                case "1":
                    new ControladorCliente(sessionFactory);
                    break;
                case "2":
                    new ControladorGuia(sessionFactory);
                    break;
                case "3":
                    new ControladorTurno(sessionFactory);
                    break;

                case "4":
                    System.out.println("Saliendo...");
                    break;
                default:
                    System.out.println("Opcion no valida");
                    break;
            }
        } while (!opcion.equals("4"));

    }

}
