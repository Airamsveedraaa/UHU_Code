/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Aventura;
import Modelo.AventuraDAO;
import Modelo.Cliente;
import Modelo.ClienteDAO;
import Modelo.Reserva;
import Modelo.ReservaDAO;
import Modelo.Turno;
import Modelo.TurnoDAO;
import Modelo.UtilDAO;
import Vista.GestionTablasReservas;
import Vista.VistaCRUDReserva;
import Vista.VistaGestionReservas;
import Vista.VistaMensajes;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.WindowConstants;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 * Controlador de la ventana modal de gestión de reservas (menú Utilidades).
 * Se elige una aventura y uno de sus turnos con dos desplegables encadenados, y
 * se muestran los datos del turno y sus reservas. Permite crear reservas
 * (reglas R6, R7, R8, R9 y sin duplicados), modificar su estado y valoración
 * (R8, R10 y R11) y borrarlas.
 * <p>
 * Se crea un controlador nuevo cada vez que se abre la ventana: el constructor
 * la prepara y la muestra. El mismo formulario sirve para crear y modificar:
 * el actionCommand del botón Aceptar indica en qué modo se ha abierto.
 *
 * @author Airam
 */
public class ControladorReserva implements ActionListener {

    /** Conexión con la base de datos. */
    private final SessionFactory sessionFactory;
    /** DAO de reservas. */
    private final ReservaDAO reservaDAO;
    /** DAO de aventuras, para el desplegable de aventuras. */
    private final AventuraDAO aventuraDAO;
    /** DAO de turnos, para el desplegable de turnos y los datos del turno. */
    private final TurnoDAO turnoDAO;
    /** Ventana de gestión de reservas. */
    private final VistaGestionReservas vReservas;
    /** Vista para mostrar mensajes emergentes. */
    private final VistaMensajes vMensaje;
    /** Formulario modal para crear o modificar una reserva. */
    private final VistaCRUDReserva vCRUDReserva;
    /** DAO de clientes, para el desplegable de clientes de una reserva nueva. */
    private final ClienteDAO clienteDAO;
    /** Formato de fecha y hora con el que se muestran los turnos y las reservas. */
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
     * Crea la ventana de reservas y el formulario, prepara la tabla, registra
     * los oyentes, carga las aventuras y muestra la ventana. Como es modal,
     * setVisible(true) bloquea hasta que se cierra; por eso es la última
     * instrucción.
     *
     * @param sessionFactory conexión con la base de datos
     */
    public ControladorReserva(SessionFactory sessionFactory) {
        // PASO 1: guardar la conexión y crear los DAO y las vistas que usarán los demás métodos
        this.sessionFactory = sessionFactory;
        this.reservaDAO = new ReservaDAO();
        this.aventuraDAO = new AventuraDAO();
        this.turnoDAO = new TurnoDAO();
        this.clienteDAO = new ClienteDAO();
        this.vReservas = new VistaGestionReservas();
        this.vCRUDReserva = new VistaCRUDReserva();
        this.vMensaje = new VistaMensajes();
        // PASO 2: preparar la tabla (modelo no editable y columnas) antes de que se le añadan filas
        vReservas.setTitle("Gestión de Reservas");
        GestionTablasReservas.inicializarTablaReservas(vReservas);
        GestionTablasReservas.dibujarTablaReservas(vReservas);
        // PASO 3: registrar los oyentes ANTES de cargar datos, para que los combos ya avisen al cambiar
        addListeners();
        // PASO 4: configurar las ventanas (modales, centradas...)
        configurarDialogoCRUD();
        // PASO 5: cargar las aventuras (en cadena se cargan los turnos y la tabla del primero)
        // addListeners va ANTES de cargar las aventuras: al añadir la primera, el combo la
        // selecciona solo, salta "CambioAventura" y se cargan sus turnos automáticamente
        cargarAventuras();
        // PASO 6: mostrar la ventana, lo último porque al ser modal el programa se para aquí
        vReservas.setVisible(true);
    }

    /**
     * Rellena el desplegable de aventuras con el formato "AV001 - Nombre".
     */
    private void cargarAventuras() {
        // PASO 1: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;

        try {

            // PASO 2: abrir sesión y transacción para poder consultar la BD
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            // PASO 3: vaciar el combo y añadir una línea "id - nombre" por aventura (el id servirá luego para buscarla)
            vReservas.jComboBoxAventura.removeAllItems();
            for (Aventura a : aventuraDAO.listaAventuras(sesion)) {
                vReservas.jComboBoxAventura.addItem(a.getIdAventura() + " - " + a.getNombre());
            }
            // PASO 4: confirmar la transacción
            tr.commit();

        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vReservas, "Error " + e.getMessage(), "ERROR", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    /**
     * Registra este controlador como oyente de los botones, de los dos
     * desplegables y de los botones del formulario.
     */
    private void addListeners() {
        vReservas.jButtonBorrarReserva.addActionListener(this);
        vReservas.jButtonModificarReserva.addActionListener(this);
        vReservas.jButtonNuevaReserva.addActionListener(this);
        vReservas.jButtonVolver.addActionListener(this);
        // Los JComboBox lanzan un ActionEvent al cambiar la selección con el actionCommand
        // "comboBoxChanged" (el mismo para los dos): se les da un nombre propio a cada uno
        vReservas.jComboBoxAventura.setActionCommand("CambioAventura");
        vReservas.jComboBoxAventura.addActionListener(this);
        vReservas.jComboBoxTurno.setActionCommand("CambioTurno");
        vReservas.jComboBoxTurno.addActionListener(this);
        vCRUDReserva.jButtonAceptar.addActionListener(this);
        vCRUDReserva.jButtonCancelar.addActionListener(this);
    }

    /**
     * Configura las dos ventanas: centradas, modales, se destruyen al cerrarse
     * y no se redimensionan.
     */
    private void configurarDialogoCRUD() {
        vReservas.setLocationRelativeTo(null);
        vReservas.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vReservas.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        vReservas.setResizable(false);
        vCRUDReserva.setLocationRelativeTo(null);
        vCRUDReserva.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vCRUDReserva.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        vCRUDReserva.setResizable(false);
    }

    /**
     * Al cambiar la aventura: rellena el desplegable de turnos con los de esa
     * aventura ("T0001 - 19/09/2026 09:00"). Al vaciar el desplegable se
     * dispara "CambioTurno", que limpia la tabla y los datos del turno.
     */
    private void cargarTurnos() {

        // PASO 1: leer la aventura elegida y vaciar el combo de turnos (al vaciarlo, se limpia la tabla)
        String textoAv = (String) vReservas.jComboBoxAventura.getSelectedItem();
        vReservas.jComboBoxTurno.removeAllItems();

        // PASO 2: si no hay aventura elegida (combo vacío), no hay nada que cargar
        // removeAllItems() también dispara el evento con el combo vacío (null): en ese caso no se hace nada
        if (textoAv == null) {
            return;
        }
        // PASO 3: sacar el id del texto del combo
        String idAv = textoAv.split(" - ")[0];

        // PASO 4: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            // PASO 5: pedir sus turnos al DAO y añadir cada uno al combo (el primero se selecciona solo y se muestra)
            for (Turno t : turnoDAO.turnosDeAventura(sesion, idAv)) {
                // format(FORMATO) muestra "19/09/2026 09:00" en lugar de "2026-09-19T09:00"
                vReservas.jComboBoxTurno.addItem(t.getIdTurno() + " - " + t.getFechaHora().format(FORMATO));
            }
            // PASO 6: confirmar
            tr.commit();
        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vReservas, "Error " + e.getMessage(), "ERROR", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    /**
     * Muestra los datos del turno seleccionado (guía, plazas confirmadas sobre
     * la capacidad, precio y edad mínima de la aventura) y sus reservas en la
     * tabla. Si no hay turno seleccionado, lo deja todo vacío. También sirve
     * para refrescar la ventana después de crear, modificar o borrar una
     * reserva.
     */
    private void mostrarTurnos() {

        // PASO 1: leer el turno elegido y vaciar la tabla, porque se va a rellenar de nuevo
        String textoTurno = (String) vReservas.jComboBoxTurno.getSelectedItem();
        GestionTablasReservas.vaciarTablaReservas();
        // PASO 2: sin turno, se dejan también vacíos los datos del turno y se sale
        if (textoTurno == null) {
            vReservas.jTextFieldEdadMinima.setText("");
            vReservas.jTextFieldGuia.setText("");
            vReservas.jTextFieldPlazas.setText("");
            vReservas.jTextFieldPrecio.setText("");
            return;
        }
        // PASO 3: sacar el id del turno del texto del combo
        String idTurno = textoTurno.split(" - ")[0];

        // PASO 4: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;

        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            // PASO 5: cargar el turno (con su guía y su aventura) y sus reservas
            Turno t = turnoDAO.buscarTurno(sesion, idTurno);
            List<Reserva> reservas = reservaDAO.reservasDeTurno(sesion, idTurno);

            // PASO 6: escribir los datos del turno en los campos y rellenar la tabla de reservas
            vReservas.jTextFieldGuia.setText(t.getGuia().getIdGuia() + " - " + t.getGuia().getNombre() + " " + t.getGuia().getApellidos());
            // Plazas ocupadas = solo las reservas CONFIRMADAS (las pendientes y canceladas no ocupan plaza)
            vReservas.jTextFieldPlazas.setText(contarConfirmadas(reservas) + " / " + t.getCapacidad());
            // Precio y edad mínima son de la aventura: se llega a ella por la relación @ManyToOne del turno
            vReservas.jTextFieldPrecio.setText(t.getAventura().getPrecio().toString());
            vReservas.jTextFieldEdadMinima.setText(String.valueOf(t.getAventura().getEdadMinima()));
            GestionTablasReservas.rellenarTablaReservas(reservas);

        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vReservas, "Error " + e.getMessage(), "ERROR", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    /**
     * Cuenta cuántas reservas de la lista están CONFIRMADAS. Se usa para las
     * plazas del turno y para la regla R8 (aforo).
     *
     * @param reservas reservas de un turno
     * @return número de reservas confirmadas
     */
    private int contarConfirmadas(List<Reserva> reservas) {
        // PASO 1: contador a 0 y recorrer la lista sumando solo las CONFIRMADAS
        int n = 0;
        for (Reserva r : reservas) {
            // Los String se comparan con equals (== compara si son el mismo objeto, no el texto)
            if (r.getEstado().equals("CONFIRMADA")) {
                n++;
            }
        }
        return n;
    }

    /**
     * Botón "Borrar Reserva": elimina la reserva seleccionada, previa
     * confirmación, y refresca la tabla y las plazas.
     */
    private void eliminarReserva() {
        // PASO 1: comprobar que hay una fila seleccionada; si no, avisar y salir
        int fila = vReservas.jTableReservas.getSelectedRow();
        if (fila == -1) {
            vMensaje.Mensaje(vReservas, "¡No has seleccionado ninguna reserva!", "¡AVISO!", "aviso");
            return;
        }
        // PASO 2: sacar el id de la fila y pedir confirmación (si no dice Sí, no se hace nada)
        // Columna 0 = identificador de la reserva
        String idR = (String) vReservas.jTableReservas.getValueAt(fila, 0);
        int respuesta = vMensaje.confirmar(vReservas, "¿Seguro que quieres eliminar la reserva " + idR + "?");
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

            // PASO 4: buscar la reserva EN ESTA SESIÓN (remove necesita un objeto cargado en ella)
            Reserva r = reservaDAO.buscarReserva(sesion, idR);
            if (r == null) {
                throw new IllegalArgumentException("La reserva ya no existe");
            }
            // PASO 5: borrar y confirmar
            reservaDAO.eliminarReserva(sesion, r);
            tr.commit();

            // PASO 6: refrescar la tabla y las plazas, e informar del resultado
            mostrarTurnos();
            vMensaje.Mensaje(vReservas, "Reserva " + idR + " eliminada exitosamente", "Resultado Operacion", "info");
        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vReservas, "Error en la eliminación de la reserva " + e.getMessage(), "ERROR", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    /**
     * Botón "Nueva Reserva": prepara el formulario con el código siguiente, el
     * turno, la fecha y hora actuales y el importe (precio actual de la
     * aventura, R9), todos no editables; el cliente y el estado se eligen en
     * desplegables y la valoración queda desactivada. Después lo abre en modo
     * "nueva".
     */
    private void nuevaReserva() {

        // PASO 1: hace falta un turno elegido, porque la reserva es para ese turno
        if (vReservas.jComboBoxTurno.getSelectedItem() == null) {
            vMensaje.Mensaje(vReservas, "¡No has seleccionado ningun turno!", "¡AVISO!", "aviso");
            return;
        }

        // PASO 2: sacar el id del turno del texto del combo
        String idT = vReservas.jComboBoxTurno.getSelectedItem().toString().split(" - ")[0];

        // PASO 3: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;
        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            // PASO 4: rellenar el formulario con datos de la BD: id siguiente, lista de clientes,
            // turno, fecha actual e importe (precio de la aventura del turno)
            // R13: el código es el siguiente al mayor existente ("R0015" -> "R0016")
            vCRUDReserva.jTextFieldId.setText(UtilDAO.siguienteId(sesion, "RESERVA", "idReserva", "R", 4));
            // Se vacía antes de rellenar; si no, cada vez que se abre se duplicarían los clientes
            vCRUDReserva.jComboBoxCliente.removeAllItems();
            for (Cliente c : clienteDAO.listaClientes(sesion)) {
                vCRUDReserva.jComboBoxCliente.addItem(c.getIdCliente() + " - " + c.getNombre() + " " + c.getApellidos());
            }

            vCRUDReserva.jTextFieldTurno.setText(idT);
            vCRUDReserva.jTextFieldFecha.setText(LocalDateTime.now().format(FORMATO));
            // Del texto del turno al objeto, para obtener el precio de su aventura
            Turno turno = turnoDAO.buscarTurno(sesion, idT);
            vCRUDReserva.jTextFieldImporte.setText(turno.getAventura().getPrecio().toString());
            // PASO 5: confirmar
            tr.commit();

        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
        // Si falla, return: no se abre el formulario
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vReservas, "Error " + e.getMessage(), "ERROR", "error");
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
        // PASO 6: dejar los combos como los necesita una reserva NUEVA (el formulario se comparte con modificar)
        // setSelectedIndex(0) = primera posición (PENDIENTE / "Sin valorar")
        vCRUDReserva.jComboBoxCliente.setEnabled(true);
        vCRUDReserva.jComboBoxEstado.setSelectedIndex(0);
        vCRUDReserva.jComboBoxValoracion.setSelectedIndex(0);
        vCRUDReserva.jComboBoxValoracion.setEnabled(false);
        // PASO 7: marcar el modo "nueva" en el botón Aceptar y mostrar el formulario (modal)
        // Se cambia el actionCommand de Aceptar para que el switch sepa que es una reserva nueva
        vCRUDReserva.jButtonAceptar.setActionCommand("AceptarNuevaReserva");
        vCRUDReserva.setVisible(true);

    }

    /**
     * Botón Aceptar en modo "nueva": comprueba que el turno no ha empezado
     * (R6), que el cliente no tiene ya una reserva en el turno (aunque esté
     * cancelada), que tendrá la edad mínima en la fecha del turno (R7) y, si se
     * crea CONFIRMADA, que hay plazas (R8). El importe es el precio actual de
     * la aventura (R9). Si algo falla, muestra el motivo y el formulario sigue
     * abierto.
     */
    private void aceptarNuevaReserva() {
        // PASO 1: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;
        try {
            // PASO 2: abrir sesión y transacción: las comprobaciones necesitan consultar la BD
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            // PASO 3: pasar lo del formulario a objetos (turno, cliente) y leer el estado; se guarda
            // "ahora" para usar el mismo instante en R6 y en la fecha de la reserva
            Turno t = turnoDAO.buscarTurno(sesion, vCRUDReserva.jTextFieldTurno.getText());
            String textoCli = (String) vCRUDReserva.jComboBoxCliente.getSelectedItem();
            Cliente c = clienteDAO.buscarCliente(sesion, textoCli.split(" - ")[0]);
            String estado = (String) vCRUDReserva.jComboBoxEstado.getSelectedItem();
            LocalDateTime ahora = LocalDateTime.now();

            // PASO 4: comprobar las reglas una a una; la primera que falle lanza la excepción y se
            // salta al catch sin guardar nada. Orden: R6, duplicado, R7, R8
            // Las reservas del turno hacen falta para el duplicado y para R8
            List<Reserva> reservas = reservaDAO.reservasDeTurno(sesion, t.getIdTurno());
            // R6: solo se puede reservar ANTES del inicio del turno
            // (!isBefore = después o a la misma hora)
            if (!ahora.isBefore(t.getFechaHora())) {
                throw new IllegalArgumentException("R6: el turno " + t.getIdTurno() + " ya ha empezado, no admite reservas");
            }

            // Un cliente no puede tener dos reservas en el mismo turno, aunque una esté cancelada
            // (por eso se recorren todas, sin mirar el estado)
            for (Reserva r : reservas) {
                if (r.getCliente().getIdCliente().equals(c.getIdCliente())) {
                    throw new IllegalArgumentException("El cliente " + c.getIdCliente() + " ya tiene la reserva " + r.getIdReserva() + " en ese turno");
                }
            }

            // R7: edad del cliente en la FECHA DEL TURNO (no hoy), comparada con la edad mínima
            int edad = Period.between(c.getFechaNacimiento(), t.getFechaHora().toLocalDate()).getYears();
            if (edad < t.getAventura().getEdadMinima()) {
                throw new IllegalArgumentException("R7: el cliente tendra " + edad + " años y la edad minima es " + t.getAventura().getEdadMinima());
            }

            // R8: solo si se crea CONFIRMADA (las pendientes no ocupan plaza). >= porque si ya
            // hay tantas confirmadas como capacidad, esta sería una más de las que caben
            if (estado.equals("CONFIRMADA") && contarConfirmadas(reservas) >= t.getCapacidad()) {
                throw new IllegalArgumentException("R8: el turno esta completo (" + t.getCapacidad() + " plazas confirmadas)");
            }
            // PASO 5: si se llega aquí, todo es correcto: construir la reserva
            Reserva r = new Reserva();
            r.setIdReserva(vCRUDReserva.jTextFieldId.getText());
            r.setFechaReserva(ahora);
            // R9: el importe es el precio actual de la aventura, leído de la BD (no del campo de texto)
            r.setImporte(t.getAventura().getPrecio());
            r.setEstado(estado);
            r.setCliente(c);
            r.setTurno(t);
            // La valoración no se pone: queda null (al crear una reserva no se valora)

            // PASO 6: insertar y confirmar (el INSERT se hace realmente en el commit)
            reservaDAO.insertarReserva(sesion, r);
            tr.commit();

            // PASO 7: cerrar el formulario, refrescar la ventana e informar
            vCRUDReserva.dispose();
            mostrarTurnos();
            vMensaje.Mensaje(vReservas, "Reserva " + r.getIdReserva() + " creada", "Resultado Operacion", "info");

        // SI ALGO FALLA: rollback y mensaje SIN cerrar el formulario, para que el usuario corrija
        // SIEMPRE (finally): cerrar la sesión
        } catch (Exception e) {
            // El formulario es el padre del mensaje, para que salga por delante de él
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vCRUDReserva, "Error: " + e.getMessage(), "ERROR", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    /**
     * Botón "Modificar Reserva": carga en el formulario los datos de la
     * reserva seleccionada; solo se pueden cambiar el estado y la valoración
     * (el cliente queda desactivado). Después lo abre en modo "modificar".
     */
    private void modificarReserva() {

        // PASO 1: comprobar que hay una reserva seleccionada; si no, avisar y salir
        int fila = vReservas.jTableReservas.getSelectedRow();
        if (fila == -1) {
            vMensaje.Mensaje(vReservas, "¡No has seleccionado ninguna reserva!", "¡AVISO!", "aviso");
            return;
        }

        // PASO 2: sacar su id de la columna 0
        String idR = (String) vReservas.jTableReservas.getValueAt(fila, 0);

        // PASO 3: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;
        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            // PASO 4: cargar la reserva de la BD (no de la tabla, que es solo texto)
            Reserva r = reservaDAO.buscarReserva(sesion, idR);
            if (r == null) {
                throw new IllegalArgumentException("La reserva ya no existe");
            }
            // PASO 5: volcar sus datos al formulario; estado y valoración en sus combos
            vCRUDReserva.jTextFieldId.setText(r.getIdReserva());
            vCRUDReserva.jTextFieldTurno.setText(r.getTurno().getIdTurno());
            vCRUDReserva.jTextFieldFecha.setText(r.getFechaReserva().format(FORMATO));
            // El importe es el que se cobró al crearla, no el precio actual de la aventura
            vCRUDReserva.jTextFieldImporte.setText(r.getImporte().toString());

            // El combo de cliente solo contiene su cliente (y se desactiva más abajo)
            vCRUDReserva.jComboBoxCliente.removeAllItems();
            vCRUDReserva.jComboBoxCliente.addItem(r.getCliente().getIdCliente() + " - " + r.getCliente().getNombre() + " " + r.getCliente().getApellidos());

            // setSelectedItem con un texto que sí está en el combo ("CONFIRMADA"...)
            vCRUDReserva.jComboBoxEstado.setSelectedItem(r.getEstado());

            if (r.getValoracion() == null) {
                vCRUDReserva.jComboBoxValoracion.setSelectedIndex(0);
            } else {
                // La valoración es un Short; el combo tiene textos: se convierte 5 -> "5" para que coincida
                vCRUDReserva.jComboBoxValoracion.setSelectedItem(String.valueOf(r.getValoracion()));
            }
            // PASO 6: confirmar
            tr.commit();

        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
        // Si falla, return: no se abre el formulario
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vReservas, "Error " + e.getMessage(), "ERROR", "error");
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
        // PASO 7: dejar los combos como los necesita una MODIFICACIÓN, marcar el modo en el botón
        // Aceptar y mostrar el formulario (modal)
        // Al modificar no se cambia el cliente, pero sí se puede valorar
        vCRUDReserva.jComboBoxCliente.setEnabled(false);
        vCRUDReserva.jComboBoxValoracion.setEnabled(true);
        // Se cambia el actionCommand de Aceptar para que el switch sepa que es una modificación
        vCRUDReserva.jButtonAceptar.setActionCommand("AceptarModificarReserva");
        vCRUDReserva.setVisible(true);
    }

    /**
     * Botón Aceptar en modo "modificar": comprueba que una reserva cancelada no
     * vuelve a otro estado (R11), que al confirmarla hay plazas (R8), que solo
     * se valora si está confirmada y el turno ya ha terminado (R10), y que una
     * reserva valorada sigue confirmada. Si algo falla, muestra el motivo y el
     * formulario sigue abierto.
     */
    private void aceptarModificarReserva() {

        // PASO 1: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;

        try {

            // PASO 2: abrir sesión y transacción
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            // PASO 3: cargar la reserva y leer el estado ANTIGUO (BD) y el NUEVO (formulario),
            // porque las reglas dependen de los dos; la valoración se pasa de texto a Short o null
            Reserva r = reservaDAO.buscarReserva(sesion, vCRUDReserva.jTextFieldId.getText());
            Turno t = r.getTurno();
            // Se guarda el estado antiguo ANTES de cambiar nada: las reglas comparan el antiguo con el nuevo
            String estadoAntiguo = r.getEstado();
            String estadoNuevo = (String) vCRUDReserva.jComboBoxEstado.getSelectedItem();
            // Posición 0 = "Sin valorar" -> null; si no, el texto "4" -> Short 4
            Short valoracion = null;
            if (vCRUDReserva.jComboBoxValoracion.getSelectedIndex() != 0) {
                valoracion = Short.valueOf((String) vCRUDReserva.jComboBoxValoracion.getSelectedItem());
            }

            // PASO 4: comprobar las reglas una a una (R11, R8, R10 y valorada-sigue-confirmada);
            // la primera que falle salta al catch. Van ANTES de los set, que pisarían los datos antiguos
            // R11: una reserva CANCELADA no puede volver a PENDIENTE ni a CONFIRMADA
            if (estadoAntiguo.equals("CANCELADA") && !estadoNuevo.equals("CANCELADA")) {
                throw new IllegalArgumentException("R11: El estado antiguo de la reserva " + r.getIdReserva() + " era CANCELADA");
            }

            List<Reserva> reservas = reservaDAO.reservasDeTurno(sesion, t.getIdTurno());

            // R8: solo al PASAR a confirmada. Si ya lo estaba, ya ocupa su plaza y no se comprueba
            // (si no, una reserva confirmada de un turno lleno no se podría ni valorar)
            if (!estadoAntiguo.equals("CONFIRMADA") && estadoNuevo.equals("CONFIRMADA") && contarConfirmadas(reservas) >= t.getCapacidad()) {
                throw new IllegalArgumentException("R8: Aforo maximo alcanzado");
            }

            // R10: para poner una valoración, la reserva debe quedar CONFIRMADA y el turno haber terminado
            if (valoracion != null) {

                if (!estadoNuevo.equals("CONFIRMADA")) {
                    throw new IllegalArgumentException("R10: Solo se pueden valorar reservas confirmadas");
                }
                
                // Fin del turno = inicio + duración de la aventura (en minutos)
                LocalDateTime fin = t.getFechaHora().plusMinutes(t.getAventura().getDuracion());
                if(!LocalDateTime.now().isAfter(fin)){
                    throw new IllegalArgumentException("R10: el turno no termina hasta " + fin.format(FORMATO));
                }

            }
            
            // Una reserva que YA estaba valorada (valoración antigua, aún sin cambiar) debe seguir
            // CONFIRMADA. Cubre el caso de quitar la nota y cancelar a la vez, que R10 no detecta
            if(r.getValoracion() != null && !estadoNuevo.equals("CONFIRMADA")){
                throw new IllegalArgumentException("La reserva " + r.getIdReserva() + " ya esta valorada y debe seguir CONFIRMADA");
            }

            // PASO 5: todo correcto: cambiar estado y valoración, guardar y confirmar
            r.setEstado(estadoNuevo);
            r.setValoracion(valoracion);
            reservaDAO.modificarReserva(sesion, r);
            tr.commit();

            // PASO 6: cerrar el formulario, refrescar la ventana e informar
            vCRUDReserva.dispose();
            mostrarTurnos();
            vMensaje.Mensaje(vReservas, "Reserva " + r.getIdReserva() + " modificada", "Resultado Operacion", "info");

        // SI ALGO FALLA: rollback y mensaje SIN cerrar el formulario, para que el usuario corrija
        // SIEMPRE (finally): cerrar la sesión
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vCRUDReserva, "Error " + e.getMessage(), "ERROR", "error");
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

    }

    /**
     * Atiende los botones y desplegables de las dos ventanas según su
     * actionCommand. El botón Aceptar del formulario llega como
     * "AceptarNuevaReserva" o "AceptarModificarReserva" según cómo se abrió.
     *
     * @param e evento con el actionCommand del componente
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        // Cada componente tiene su actionCommand: el switch decide qué método ejecutar
        switch (e.getActionCommand()) {
            case "NuevaReserva":
                nuevaReserva();
                break;
            case "ModificarReserva":
                modificarReserva();
                break;
            case "CancelarReserva":
                vCRUDReserva.dispose();
                break;
            case "BorrarReserva":
                eliminarReserva();
                break;
            case "AceptarNuevaReserva":
                aceptarNuevaReserva();
                break;
            case "AceptarModificarReserva":
                aceptarModificarReserva();
                break;
            case "VolverReservas":
                vReservas.dispose();
                break;
            case "CambioAventura":
                cargarTurnos();
                break;
            case "CambioTurno":
                mostrarTurnos();
                break;
            default:
                vMensaje.Mensaje(vReservas, "¡No has pulsado ningun boton!", "ERROR", "error");
                break;
        }
    }
}
