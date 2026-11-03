/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Cliente;
import Modelo.ClienteDAO;
import Vista.VistaCliente;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Scanner;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 *
 * @author Airam
 */
public class ControladorCliente {

    private final Scanner sc = new Scanner(System.in);
    private final SessionFactory sessionFactory;
    private final ClienteDAO clienteDAO;
    private VistaCliente vistaC = new VistaCliente();

    public ControladorCliente(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        this.clienteDAO = new ClienteDAO();
        menuCliente();

    }

    private void menuCliente() {

        String opcion = "";
        do {
            vistaC.mostrarMenuCliente();
            opcion = sc.nextLine();
            switch (opcion) {

                case "1":

                    altaCliente();

                    break;
                case "2":
                    System.out.println("Volviendo al menu principal...");
                    break;
                default:
                    System.out.println("Opcion no valida");
            }
        } while (!opcion.equals("2"));
    }

    private void altaCliente() {

        Session sesion = null;
        Transaction tr = null;

        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            Cliente c = pedirDatosCliente();
            //Comprobaciones R1 y R2
            if (!c.getFechaNacimiento().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Fecha de nacimiento no valida");
            }
            int edad = calcularEdad(c.getFechaNacimiento(), LocalDate.now());
            if ("INFANTIL".equals(c.getCategoria()) && edad > 14) {
                throw new IllegalArgumentException("Edad no valida");
            }
            if ("SENIOR".equals(c.getCategoria()) && edad < 65) {
                throw new IllegalArgumentException("Edad no valida");
            }

            //R13
            c.setIdCliente(siguienteId(sesion, "CLIENTE", "idCliente", "CL", 3));

            //email unico y existente
            if (c.getEmail() != null && clienteDAO.existeEmail(sesion, c.getEmail())) {
                throw new IllegalArgumentException("Email ya existente en la BD");
            }
            //Insertar cliente
            clienteDAO.insertarCliente(sesion, c);
            tr.commit();
            System.out.println("El cliente ha sido insertado correctamente");

        } catch (IllegalArgumentException | java.time.format.DateTimeParseException e) {

            if (tr != null && tr.isActive()) {
                tr.rollback();
            }

            System.out.println("Datos no validos " + e.getMessage());

        } catch (HibernateException e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            System.out.println("Se ha producido un error inesperado en la insercion del cliente: " + e.getMessage());
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    /**
     * Genera el siguiente identificador libre de una tabla (R13). Ej:
     * siguienteId(sesion, "CLIENTE", "idCliente", "CL", 3) -> "CL011"
     *
     * @param sesion -> sesion abierta
     * @param tabla -> tabla de la BD
     * @param columna -> columna del id
     * @param prefijo -> letras del principio del id ("CL", "R"...)
     * @param digitos -> cantidad de numeros del id
     * @return el siguiente id
     */
    public static String siguienteId(Session sesion, String tabla, String columna, String prefijo, int digitos) {
        String ultimo = sesion.createNativeQuery("SELECT MAX(" + columna + ") FROM " + tabla, String.class).getSingleResult();
        //corto el prefijo y me quedo con el numero (0 si la tabla esta vacia)
        int numero = (ultimo == null) ? 0 : Integer.parseInt(ultimo.substring(prefijo.length()));
        //con digitos = 3 el formato queda "%03d"
        return prefijo + String.format("%0" + digitos + "d", numero + 1);
    }

    /**
     * Calcula los años cumplidos entre una fecha de nacimiento y otra fecha
     *
     * @param nacimiento -> fecha de nacimiento
     * @param aFecha -> fecha en la que se calcula la edad
     * @return edad en años cumplidos
     */
    public static int calcularEdad(LocalDate nacimiento, LocalDate aFecha) {
        return Period.between(nacimiento, aFecha).getYears();
    }

    public Cliente pedirDatosCliente() {

        Cliente c = new Cliente();

        //Pedir datos del cliente
        String email = null;
        System.out.println("Nombre del cliente a insertar: ");
        c.setNombre(sc.nextLine());
        System.out.println("Apellidos del cliente a insertar: ");
        c.setApellidos(sc.nextLine());
        System.out.println("Telefono del cliente a insertar: ");
        c.setTelefono(sc.nextLine());
        System.out.println("Email del cliente a insertar: ");
        email = sc.nextLine();
        if (email.equals("")) {
            email = null;
        }
        c.setEmail(email);
        System.out.println("Idioma preferido del cliente a insertar: ");
        c.setIdiomaPreferido(sc.nextLine().toUpperCase());
        sc.nextLine();
        System.out.println("Categoria de edad del cliente a insertar :");
        c.setCategoria(sc.nextLine().toUpperCase());
        System.out.println("Fecha de nacimiento del cliente a insertar (dd/MM/yyyy) :");
        c.setFechaNacimiento(LocalDate.parse(sc.nextLine(), DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT)));

        return c;
    }
}
