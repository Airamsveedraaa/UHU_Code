/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Cliente;
import Modelo.ClienteDAO;
import Vista.GestionTablasCliente;
import Vista.VistaGestionClientes;
import Vista.VistaMensajes;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.JOptionPane;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 *
 * @author Airam
 */
public class ControladorCliente implements ActionListener {

    private final SessionFactory sessionFactory;
    private final ClienteDAO clienteDAO;
    private VistaGestionClientes vClientes;
    private VistaMensajes vMensaje;

    public ControladorCliente(SessionFactory sessionFactory, VistaGestionClientes vClientes) {
        this.sessionFactory = sessionFactory;
        this.clienteDAO = new ClienteDAO();
        this.vClientes = vClientes;
        this.vMensaje = new VistaMensajes();
        addListeners();
    }

    public void inicializarVista() {
        GestionTablasCliente.dibujarTablaClientes(vClientes);
        refrescaTablaClientes();
    }

    private void refrescaTablaClientes() {

        Session sesion = null;
        Transaction tr = null;
        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            List<Cliente> clientes = clienteDAO.listaClientes(sesion);
            GestionTablasCliente.vaciarTablaClientes();
            GestionTablasCliente.rellenarTablaClientes(clientes);
            tr.commit();
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(null, "Error en la petición de clientes\n" + e.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }

        }
    }

    private void addListeners() {
        vClientes.jButtonNuevo.addActionListener(this);
        vClientes.jButtonBaja.addActionListener(this);
        vClientes.jButtonModificar.addActionListener(this);

    }

    @Override
    public void actionPerformed(ActionEvent e) {

        switch (e.getActionCommand()) {
            case "NuevoCliente":
                vMensaje.Mensaje(vClientes, "Has pulsado Nuevo", "Prueba", "info");
                break;
            case "BajaCliente":
                bajaCliente();
                break;
            case "ModificarCliente":
                vMensaje.Mensaje(vClientes, "Has pulsado Modificar", "Prueba", "info");
                break;
            default:
                vMensaje.Mensaje(vClientes, "ERROR, NO SE HA PULSADO BOTON", "ERROR", "error");
                break;
        }

    }

    private void bajaCliente() {
        int fila = vClientes.jTableClientes.getSelectedRow();
        if (fila == -1) {
            vMensaje.Mensaje(vClientes, "¡No has seleccionado ningún cliente!", "¡AVISO!", "aviso");
            return;
        }
        String idCli = (String) vClientes.jTableClientes.getValueAt(fila, 0);
        int respuesta = vMensaje.confirmar(vClientes, "¿Seguro que quieres dar de baja el cliente " + idCli + "?");
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        Session sesion = null;
        Transaction tr = null;

        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            Cliente c = clienteDAO.buscarCliente(sesion, idCli);
            if (c == null) {
                throw new IllegalArgumentException("El cliente ya no existe");
            } else if (!c.getReservas().isEmpty()) {
                throw new IllegalArgumentException("El cliente aún tiene reservas activas");
            }
            clienteDAO.eliminarCliente(sesion, c);
            tr.commit();

            refrescaTablaClientes();
            vMensaje.Mensaje(vClientes, "Cliente " + idCli + " eliminado exitosamente", "Resultado Operacion", "info");
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vClientes, "Error en la eliminación del cliente " + e.getMessage(), "ERROR", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    /*private void altaCliente() {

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
            c.setIdCliente(clienteDAO.siguienteId(sesion, "CLIENTE", "idCliente", "CL", 3));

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
    }*/
    /**
     * Calcula los años cumplidos entre una fecha de nacimiento y otra fecha
     *
     * @param nacimiento -> fecha de nacimiento
     * @param aFecha -> fecha en la que se calcula la edad
     * @return edad en años cumplidos
     */
    /* public static int calcularEdad(LocalDate nacimiento, LocalDate aFecha) {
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
        System.out.println("Categoria de edad del cliente a insertar :");
        c.setCategoria(sc.nextLine().toUpperCase());
        System.out.println("Fecha de nacimiento del cliente a insertar (dd/MM/yyyy) :");
        c.setFechaNacimiento(LocalDate.parse(sc.nextLine(), DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT)));

        return c;
    }*/
}
