/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Cliente;
import Modelo.ClienteDAO;
import Modelo.UtilDAO;
import Vista.GestionTablasCliente;
import Vista.VistaCRUDCliente;
import Vista.VistaGestionClientes;
import Vista.VistaMensajes;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.WindowConstants;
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
    private VistaCRUDCliente vCRUDCliente;
    private VistaMensajes vMensaje;
    private boolean esAlta;

    public ControladorCliente(SessionFactory sessionFactory, VistaGestionClientes vClientes) {
        this.sessionFactory = sessionFactory;
        this.clienteDAO = new ClienteDAO();
        this.vClientes = vClientes;
        this.vCRUDCliente = new VistaCRUDCliente();
        this.vMensaje = new VistaMensajes();
        addListeners();
        configurarDialogoCRUD();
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
        vCRUDCliente.jButtonCancelar.addActionListener(this);
        vCRUDCliente.jButtonAceptar.addActionListener(this);

    }

    private void configurarDialogoCRUD() {
        vCRUDCliente.setLocationRelativeTo(null);
        vCRUDCliente.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vCRUDCliente.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        vCRUDCliente.setResizable(false);

    }

    private void nuevoCliente() {

        Session sesion = null;
        Transaction tr = null;
        String id = null;
        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            id = UtilDAO.siguienteId(sesion, "CLIENTE", "idCliente", "CL", 3);

            tr.commit();
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vClientes, "Error al generar el ID del cliente " + e.getMessage(), "ERROR", "error");
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        vCRUDCliente.jTextFieldId.setText(id);
        vCRUDCliente.jTextFieldEmail.setText("");
        vCRUDCliente.jTextFieldApellidos.setText("");
        vCRUDCliente.jDateChooserNacimiento.setDate(null);
        vCRUDCliente.jTextFieldNombre.setText("");
        vCRUDCliente.jTextFieldTelefono.setText("");
        vCRUDCliente.jComboBoxCategoria.setSelectedIndex(0);
        vCRUDCliente.jComboBoxIdioma.setSelectedIndex(0);
        vCRUDCliente.setTitle("Nuevo Cliente");
        esAlta = true;
        vCRUDCliente.setVisible(true);

        refrescaTablaClientes();

    }

    private void aceptarCliente() {
        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            //Cliente c = leerFormulario();
            Cliente c = leerFormulario();
            //validaciones
            //Comprobaciones R1 y R2

            if (c.getNombre().isBlank()) {
                throw new IllegalArgumentException("El nombre es obligatorio");
            }
            if (c.getApellidos().isBlank()) {
                throw new IllegalArgumentException("Los apellidos son obligatorios");
            }
            if (c.getNombre().length() > 50) {
                throw new IllegalArgumentException("El nombre no puede superar 50 caracteres");
            }
            if (c.getApellidos().length() > 100) {
                throw new IllegalArgumentException("Los apelidos no pueden superar 100 caracteres");
            }
            if (c.getTelefono().length() > 15) {
                throw new IllegalArgumentException("El telefono no puede superar 15 caracteres");
            }

            if (c.getEmail().length() > 100) {
                throw new IllegalArgumentException("El email no puede superar 100 caracteres");
            }

            if (c.getEmail().isBlank()) {
                c.setEmail(null);
            }
            if (c.getTelefono().isBlank()) {
                c.setTelefono(null);
            }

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

            //email unico y existente
            if (esAlta) {
                if (c.getEmail() != null && clienteDAO.existeEmail(sesion, c.getEmail())) {
                    throw new IllegalArgumentException("Email ya existente en la BD");
                } 
            }else {
                    Cliente c2 = clienteDAO.buscarCliente(sesion, c.getIdCliente());
                    if (c.getEmail() != null && !c.getEmail().equals(c2.getEmail()) && clienteDAO.existeEmail(sesion, c.getEmail())) {
                        throw new IllegalArgumentException("Email ya existente en la BD");

                    }
                }

            //insertar + commit
            if (esAlta) {
                clienteDAO.insertarCliente(sesion, c);
            } else {
                clienteDAO.modificarCliente(sesion, c);
            }
            tr.commit();
            if (esAlta) {
                vMensaje.Mensaje(vCRUDCliente, "Cliente insertado correctamente", "EXITO", "info");
            } else {
                vMensaje.Mensaje(vCRUDCliente, "Cliente modificado correctamente", "EXITO", "info");
            }
            vCRUDCliente.dispose();
            //mensaje de éxito + vCRUDCliente.dispose();
        } catch (Exception e) {
            // rollback + mensaje de error (SIN dispose → el diálogo sigue abierto)
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vCRUDCliente, e.getMessage(), "ERROR", "error");
        } finally {
            // cerrar sesión
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    private Cliente leerFormulario() {
        Cliente c = new Cliente();
        c.setIdCliente(vCRUDCliente.jTextFieldId.getText().trim());
        c.setNombre(vCRUDCliente.jTextFieldNombre.getText().trim());
        c.setApellidos(vCRUDCliente.jTextFieldApellidos.getText().trim());
        c.setTelefono(vCRUDCliente.jTextFieldTelefono.getText().trim());
        c.setEmail(vCRUDCliente.jTextFieldEmail.getText().trim());
        c.setIdiomaPreferido((String) vCRUDCliente.jComboBoxIdioma.getSelectedItem());
        c.setCategoria((String) vCRUDCliente.jComboBoxCategoria.getSelectedItem());

        java.util.Date d = vCRUDCliente.jDateChooserNacimiento.getDate();
        if (d == null) {
            throw new IllegalArgumentException("Falta la fecha de nacimiento");
        }
        c.setFechaNacimiento(d.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate());

        return c;
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        switch (e.getActionCommand()) {
            case "NuevoCliente":
                nuevoCliente();
                break;
            case "BajaCliente":
                bajaCliente();
                break;
            case "ModificarCliente":
                modificarCliente();
                break;
            case "AceptarCliente":
                aceptarCliente();
                break;
            case "CancelarCliente":
                vCRUDCliente.dispose();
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

    private void modificarCliente() {
        int fila = vClientes.jTableClientes.getSelectedRow();
        if (fila == -1) {
            vMensaje.Mensaje(vClientes, "¡No has seleccionado ningún cliente!", "¡AVISO!", "aviso");
            return;
        }
        String idCli = (String) vClientes.jTableClientes.getValueAt(fila, 0);
        int respuesta = vMensaje.confirmar(vClientes, "¿Seguro que quieres modificar el cliente " + idCli + "?");
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        Session sesion = null;
        Transaction tr = null;
        Cliente c = null;
        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            c = clienteDAO.buscarCliente(sesion, idCli);

            tr.commit();
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vClientes, "Error al cargar el cliente " + e.getMessage(), "ERROR", "error");
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        vCRUDCliente.jTextFieldId.setText(c.getIdCliente());
        vCRUDCliente.jTextFieldNombre.setText(c.getNombre());
        vCRUDCliente.jTextFieldApellidos.setText(c.getApellidos());
        vCRUDCliente.jTextFieldTelefono.setText(c.getTelefono());
        vCRUDCliente.jTextFieldEmail.setText(c.getEmail());
        vCRUDCliente.jComboBoxIdioma.setSelectedItem(c.getIdiomaPreferido());
        vCRUDCliente.jComboBoxCategoria.setSelectedItem(c.getCategoria());

        vCRUDCliente.jDateChooserNacimiento.setDate(java.util.Date.from(c.getFechaNacimiento().atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()));

        esAlta = false;
        vCRUDCliente.setTitle("Modificar Cliente");
        vCRUDCliente.setVisible(true);
        refrescaTablaClientes();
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
    public static int calcularEdad(LocalDate nacimiento, LocalDate aFecha) {
        return Period.between(nacimiento, aFecha).getYears();
    }

    /*public Cliente pedirDatosCliente() {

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
