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
 * Controlador del panel de gestión de clientes. Muestra la tabla de clientes y
 * gestiona el alta, la modificación y la baja mediante un formulario modal,
 * comprobando los campos obligatorios, el email único y las reglas R1
 * (fecha de nacimiento anterior a hoy) y R2 (categoría coherente con la edad).
 * <p>
 * El mismo formulario sirve para alta y modificación: el atributo esAlta
 * indica en qué modo se ha abierto.
 *
 * @author Airam
 */
public class ControladorCliente implements ActionListener {

    /** Conexión con la base de datos. */
    private final SessionFactory sessionFactory;
    /** DAO de clientes. */
    private final ClienteDAO clienteDAO;
    /** Panel con la tabla de clientes (lo crea el ControladorPrincipal). */
    private VistaGestionClientes vClientes;
    /** Formulario modal de alta y modificación. */
    private VistaCRUDCliente vCRUDCliente;
    /** Vista para mostrar mensajes emergentes. */
    private VistaMensajes vMensaje;
    /** true si el formulario se abrió con "Nuevo" (insertar); false si con "Modificar" (actualizar). */
    private boolean esAlta;

    /**
     * Crea el controlador del panel de clientes, crea el formulario y registra
     * los oyentes de los botones.
     *
     * @param sessionFactory conexión con la base de datos
     * @param vClientes panel de gestión de clientes
     */
    public ControladorCliente(SessionFactory sessionFactory, VistaGestionClientes vClientes) {
        // PASO 1: guardar la conexión y el panel (los crea el ControladorPrincipal) y crear
        // el DAO, el formulario y la vista de mensajes
        this.sessionFactory = sessionFactory;
        this.clienteDAO = new ClienteDAO();
        this.vClientes = vClientes;
        this.vCRUDCliente = new VistaCRUDCliente();
        this.vMensaje = new VistaMensajes();
        // PASO 2: registrar los oyentes y configurar el formulario. La tabla se rellena
        // después, cuando el ControladorPrincipal llama a inicializarVista()
        addListeners();
        configurarDialogoCRUD();
    }

    /**
     * Pone las columnas de la tabla y la rellena con los clientes. La llama el
     * ControladorPrincipal al crear el panel.
     */
    public void inicializarVista() {
        // PASO 1: poner columnas y anchos; PASO 2: cargar los datos
        GestionTablasCliente.dibujarTablaClientes(vClientes);
        refrescaTablaClientes();
    }

    /**
     * Vuelve a leer todos los clientes y rellena la tabla. Se llama después de
     * cada alta, modificación o baja.
     */
    private void refrescaTablaClientes() {

        // PASO 1: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;
        try {

            // PASO 2: abrir sesión y transacción
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            // PASO 3: pedir la lista al DAO, vaciar la tabla y rellenarla
            List<Cliente> clientes = clienteDAO.listaClientes(sesion);
            GestionTablasCliente.vaciarTablaClientes();
            GestionTablasCliente.rellenarTablaClientes(clientes);
            // PASO 4: confirmar
            tr.commit();
        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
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

    /**
     * Registra este controlador como oyente de los botones del panel y del
     * formulario.
     */
    private void addListeners() {
        vClientes.jButtonNuevo.addActionListener(this);
        vClientes.jButtonBaja.addActionListener(this);
        vClientes.jButtonModificar.addActionListener(this);
        vCRUDCliente.jButtonCancelar.addActionListener(this);
        vCRUDCliente.jButtonAceptar.addActionListener(this);

    }

    /**
     * Configura el formulario: centrado, modal, se destruye al cerrarse y no se
     * redimensiona.
     */
    private void configurarDialogoCRUD() {
        vCRUDCliente.setLocationRelativeTo(null);
        vCRUDCliente.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vCRUDCliente.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        vCRUDCliente.setResizable(false);

    }

    /**
     * Botón "Nuevo": obtiene el código siguiente, deja el formulario vacío y lo
     * abre en modo alta.
     */
    private void nuevoCliente() {

        // PASO 1: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;
        String id = null;
        try {

            // PASO 2: abrir sesión y pedir el id siguiente a la BD (R13)
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            // R13: el código es el siguiente al mayor existente ("CL010" -> "CL011")
            id = UtilDAO.siguienteId(sesion, "CLIENTE", "idCliente", "CL", 3);

            // PASO 3: confirmar
            tr.commit();
        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
        // Si falla, return: no se abre el formulario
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

        // PASO 4: poner el id y dejar el resto del formulario en blanco
        vCRUDCliente.jTextFieldId.setText(id);
        vCRUDCliente.jTextFieldEmail.setText("");
        vCRUDCliente.jTextFieldApellidos.setText("");
        vCRUDCliente.jDateChooserNacimiento.setDate(null);
        vCRUDCliente.jTextFieldNombre.setText("");
        vCRUDCliente.jTextFieldTelefono.setText("");
        vCRUDCliente.jComboBoxCategoria.setSelectedIndex(0);
        vCRUDCliente.jComboBoxIdioma.setSelectedIndex(0);
        vCRUDCliente.setTitle("Nuevo Cliente");
        // PASO 5: marcar el modo ALTA, para que aceptar sepa que debe insertar
        esAlta = true;
        // PASO 6: mostrar el formulario (modal: espera aquí) y al volver refrescar la tabla
        vCRUDCliente.setVisible(true);

        refrescaTablaClientes();

    }

    /**
     * Botón Aceptar del formulario: lee y valida los datos y, según esAlta,
     * inserta o modifica el cliente. Si algo falla, muestra el motivo y el
     * formulario sigue abierto para corregirlo.
     */
    private void aceptarCliente() {
        // PASO 1: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;
        try {
            // PASO 2: abrir sesión y transacción: algunas comprobaciones consultan la BD (email)
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            // PASO 3: pasar lo escrito en el formulario a un objeto Cliente
            // Se crea el Cliente con lo escrito (falla si no hay fecha de nacimiento)
            Cliente c = leerFormulario();

            // PASO 4: validar campos obligatorios y longitudes; la primera comprobación que falle
            // lanza la excepción y se salta al catch sin guardar nada
            // Campos obligatorios y longitudes máximas de la tabla CLIENTE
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

            // Email y teléfono son opcionales: si están vacíos se guardan como NULL
            if (c.getEmail().isBlank()) {
                c.setEmail(null);
            }
            if (c.getTelefono().isBlank()) {
                c.setTelefono(null);
            }

            // PASO 5: reglas de negocio: R1 (fecha), R2 (categoría según la edad) y email único
            // R1: la fecha de nacimiento debe ser anterior a hoy (no se admite la de hoy)
            if (!c.getFechaNacimiento().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("R1: la fecha de nacimiento debe de ser anterior a hoy (no se admite la fecha de hoy ni futura)");
            }
            // R2: la categoría debe ser coherente con la edad actual
            // (INFANTIL solo hasta los 14 años; SENIOR a partir de los 65)
            int edad = calcularEdad(c.getFechaNacimiento(), LocalDate.now());
            if ("INFANTIL".equals(c.getCategoria()) && edad > 14) {
                throw new IllegalArgumentException("R2: la categoría INFANTIL solo es válida hasta los 14 años (el cliente tiene " + edad + ")");
            }
            if ("SENIOR".equals(c.getCategoria()) && edad < 65) {
                throw new IllegalArgumentException("R2: la categoría SENIOR solo es válida a partir de los 65 años (el cliente tiene " + edad + ")");
            }

            // Email único: no puede coincidir con el de otro cliente
            if (esAlta) {
                if (c.getEmail() != null && clienteDAO.existeEmail(sesion, c.getEmail())) {
                    throw new IllegalArgumentException("Email ya existente en la BD");
                } 
            }else {
                    // Al modificar, si el email no ha cambiado no es "repetido": es el suyo.
                    // Solo se comprueba si es distinto del que tenía guardado.
                    Cliente c2 = clienteDAO.buscarCliente(sesion, c.getIdCliente());
                    if (c.getEmail() != null && !c.getEmail().equals(c2.getEmail()) && clienteDAO.existeEmail(sesion, c.getEmail())) {
                        throw new IllegalArgumentException("Email ya existente en la BD");

                    }
                }

            // PASO 6: según el modo, insertar (persist) o modificar (merge), y confirmar
            if (esAlta) {
                clienteDAO.insertarCliente(sesion, c);
            } else {
                clienteDAO.modificarCliente(sesion, c);
            }
            tr.commit();
            // PASO 7: informar y cerrar el formulario
            if (esAlta) {
                vMensaje.Mensaje(vCRUDCliente, "Cliente insertado correctamente", "EXITO", "info");
            } else {
                vMensaje.Mensaje(vCRUDCliente, "Cliente modificado correctamente", "EXITO", "info");
            }
            vCRUDCliente.dispose();
        // SI ALGO FALLA: rollback y mensaje SIN cerrar el formulario, para que el usuario corrija
        // SIEMPRE (finally): cerrar la sesión
        } catch (Exception e) {
            // El formulario es el padre del mensaje, para que salga por delante de él
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vCRUDCliente, e.getMessage(), "ERROR", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    /**
     * Crea un Cliente con los datos escritos en el formulario (sin espacios en
     * los extremos). Solo comprueba la fecha de nacimiento; el resto de
     * validaciones las hace aceptarCliente().
     *
     * @return el cliente con los datos del formulario
     * @throws IllegalArgumentException si no se ha elegido la fecha de
     * nacimiento
     */
    private Cliente leerFormulario() {
        // PASO 1: crear el Cliente vacío y copiar los campos de texto (trim quita espacios)
        Cliente c = new Cliente();
        c.setIdCliente(vCRUDCliente.jTextFieldId.getText().trim());
        c.setNombre(vCRUDCliente.jTextFieldNombre.getText().trim());
        c.setApellidos(vCRUDCliente.jTextFieldApellidos.getText().trim());
        c.setTelefono(vCRUDCliente.jTextFieldTelefono.getText().trim());
        c.setEmail(vCRUDCliente.jTextFieldEmail.getText().trim());
        c.setIdiomaPreferido((String) vCRUDCliente.jComboBoxIdioma.getSelectedItem());
        c.setCategoria((String) vCRUDCliente.jComboBoxCategoria.getSelectedItem());

        // PASO 2: la fecha es obligatoria: se comprueba y se guarda
        // Fecha: se comprueba el null ANTES de convertir (si no, NullPointerException)
        java.util.Date d = vCRUDCliente.jDateChooserNacimiento.getDate();
        if (d == null) {
            throw new IllegalArgumentException("Falta la fecha de nacimiento");
        }
        // java.util.Date (JDateChooser) -> LocalDate (entidad)
        c.setFechaNacimiento(d.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate());

        return c;
    }

    /**
     * Atiende los botones del panel y del formulario según su actionCommand.
     *
     * @param e evento con el actionCommand del botón pulsado
     */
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

    /**
     * Botón "Baja": elimina el cliente seleccionado, previa confirmación. No se
     * permite si el cliente tiene reservas.
     */
    private void bajaCliente() {
        // PASO 1: comprobar que hay un cliente seleccionado; si no, avisar y salir
        int fila = vClientes.jTableClientes.getSelectedRow();
        if (fila == -1) {
            vMensaje.Mensaje(vClientes, "¡No has seleccionado ningún cliente!", "¡AVISO!", "aviso");
            return;
        }
        // PASO 2: sacar el id de la fila y pedir confirmación (si no dice Sí, no se hace nada)
        // Columna 0 = identificador del cliente
        String idCli = (String) vClientes.jTableClientes.getValueAt(fila, 0);
        int respuesta = vMensaje.confirmar(vClientes, "¿Seguro que quieres dar de baja el cliente " + idCli + "?");
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        // PASO 3: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;

        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            // PASO 4: buscar el cliente EN ESTA SESIÓN y comprobar que se puede borrar (que no tenga reservas)
            Cliente c = clienteDAO.buscarCliente(sesion, idCli);
            if (c == null) {
                throw new IllegalArgumentException("El cliente ya no existe");
            // getReservas() es @OneToMany (carga perezosa): solo funciona con la sesión abierta.
            // Cuenta cualquier reserva, también las canceladas.
            } else if (!c.getReservas().isEmpty()) {
                throw new IllegalArgumentException("El cliente aún tiene reservas y no se puede eliminar");
            }
            // PASO 5: borrar y confirmar
            clienteDAO.eliminarCliente(sesion, c);
            tr.commit();

            // PASO 6: refrescar la tabla e informar
            refrescaTablaClientes();
            vMensaje.Mensaje(vClientes, "Cliente " + idCli + " eliminado exitosamente", "Resultado Operacion", "info");
        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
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

    /**
     * Botón "Modificar": carga los datos del cliente seleccionado en el
     * formulario (con el código no editable) y lo abre en modo modificación.
     */
    private void modificarCliente() {
        // PASO 1: comprobar que hay un cliente seleccionado; si no, avisar y salir
        int fila = vClientes.jTableClientes.getSelectedRow();
        if (fila == -1) {
            vMensaje.Mensaje(vClientes, "¡No has seleccionado ningún cliente!", "¡AVISO!", "aviso");
            return;
        }
        // PASO 2: sacar su id de la columna 0
        String idCli = (String) vClientes.jTableClientes.getValueAt(fila, 0);

        // PASO 3: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;
        Cliente c = null;
        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            // PASO 4: cargar el cliente de la BD (la tabla solo tiene texto) y confirmar
            c = clienteDAO.buscarCliente(sesion, idCli);

            tr.commit();
        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
        // Si falla, return: no se abre el formulario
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

        // PASO 5: volcar sus datos al formulario (el id no es editable)
        vCRUDCliente.jTextFieldId.setText(c.getIdCliente());
        vCRUDCliente.jTextFieldNombre.setText(c.getNombre());
        vCRUDCliente.jTextFieldApellidos.setText(c.getApellidos());
        vCRUDCliente.jTextFieldTelefono.setText(c.getTelefono());
        vCRUDCliente.jTextFieldEmail.setText(c.getEmail());
        // setSelectedItem con un texto que sí está en el combo ("ES", "GENERAL"...)
        vCRUDCliente.jComboBoxIdioma.setSelectedItem(c.getIdiomaPreferido());
        vCRUDCliente.jComboBoxCategoria.setSelectedItem(c.getCategoria());

        // LocalDate (entidad) -> java.util.Date (JDateChooser): inicio del día en la zona del sistema
        vCRUDCliente.jDateChooserNacimiento.setDate(java.util.Date.from(c.getFechaNacimiento().atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()));

        // PASO 6: marcar el modo MODIFICACIÓN, para que aceptar sepa que debe actualizar
        esAlta = false;
        vCRUDCliente.setTitle("Modificar Cliente");
        // PASO 7: mostrar el formulario (modal: espera aquí) y al volver refrescar la tabla
        vCRUDCliente.setVisible(true);
        refrescaTablaClientes();
    }

    /**
     * Calcula los años cumplidos entre una fecha de nacimiento y otra fecha.
     *
     * @param nacimiento fecha de nacimiento
     * @param aFecha fecha en la que se calcula la edad
     * @return edad en años cumplidos en esa fecha
     */
    public static int calcularEdad(LocalDate nacimiento, LocalDate aFecha) {
        // Period.between da el periodo (años, meses y días); getYears() se queda con los años
        return Period.between(nacimiento, aFecha).getYears();
    }

}
