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
 *
 * @author Airam
 */
public class ControladorReserva implements ActionListener {

    private final SessionFactory sessionFactory;
    private final ReservaDAO reservaDAO;
    private final AventuraDAO aventuraDAO;
    private final TurnoDAO turnoDAO;
    private final VistaGestionReservas vReservas;
    private final VistaMensajes vMensaje;
    private final VistaCRUDReserva vCRUDReserva;
    private final ClienteDAO clienteDAO;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public ControladorReserva(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        this.reservaDAO = new ReservaDAO();
        this.aventuraDAO = new AventuraDAO();
        this.turnoDAO = new TurnoDAO();
        this.clienteDAO = new ClienteDAO();
        this.vReservas = new VistaGestionReservas();
        this.vCRUDReserva = new VistaCRUDReserva();
        this.vMensaje = new VistaMensajes();
        vReservas.setTitle("Gestión de Reservas");
        GestionTablasReservas.inicializarTablaReservas(vReservas);
        GestionTablasReservas.dibujarTablaReservas(vReservas);
        addListeners();
        configurarDialogoCRUD();
        cargarAventuras();
        vReservas.setVisible(true);
    }

    private void cargarAventuras() {
        Session sesion = null;
        Transaction tr = null;

        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            vReservas.jComboBoxAventura.removeAllItems();
            for (Aventura a : aventuraDAO.listaAventuras(sesion)) {
                vReservas.jComboBoxAventura.addItem(a.getIdAventura() + " - " + a.getNombre());
            }
            tr.commit();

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

    private void addListeners() {
        vReservas.jButtonBorrarReserva.addActionListener(this);
        vReservas.jButtonModificarReserva.addActionListener(this);
        vReservas.jButtonNuevaReserva.addActionListener(this);
        vReservas.jButtonVolver.addActionListener(this);
        vReservas.jComboBoxAventura.setActionCommand("CambioAventura");
        vReservas.jComboBoxAventura.addActionListener(this);
        vReservas.jComboBoxTurno.setActionCommand("CambioTurno");
        vReservas.jComboBoxTurno.addActionListener(this);
        vCRUDReserva.jButtonAceptar.addActionListener(this);
        vCRUDReserva.jButtonCancelar.addActionListener(this);
    }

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

    private void cargarTurnos() {

        String textoAv = (String) vReservas.jComboBoxAventura.getSelectedItem();
        vReservas.jComboBoxTurno.removeAllItems();

        if (textoAv == null) {
            return;
        }
        String idAv = textoAv.split(" - ")[0];

        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            for (Turno t : turnoDAO.turnosDeAventura(sesion, idAv)) {
                vReservas.jComboBoxTurno.addItem(t.getIdTurno() + " - " + t.getFechaHora().format(FORMATO));
            }
            tr.commit();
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

    private void mostrarTurnos() {

        String textoTurno = (String) vReservas.jComboBoxTurno.getSelectedItem();
        GestionTablasReservas.vaciarTablaReservas();
        if (textoTurno == null) {
            vReservas.jTextFieldEdadMinima.setText("");
            vReservas.jTextFieldGuia.setText("");
            vReservas.jTextFieldPlazas.setText("");
            vReservas.jTextFieldPrecio.setText("");
            return;
        }
        String idTurno = textoTurno.split(" - ")[0];

        Session sesion = null;
        Transaction tr = null;

        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            Turno t = turnoDAO.buscarTurno(sesion, idTurno);
            List<Reserva> reservas = reservaDAO.reservasDeTurno(sesion, idTurno);

            vReservas.jTextFieldGuia.setText(t.getGuia().getIdGuia() + " - " + t.getGuia().getNombre() + " " + t.getGuia().getApellidos());
            vReservas.jTextFieldPlazas.setText(contarConfirmadas(reservas) + " / " + t.getCapacidad());
            vReservas.jTextFieldPrecio.setText(t.getAventura().getPrecio().toString());
            vReservas.jTextFieldEdadMinima.setText(String.valueOf(t.getAventura().getEdadMinima()));
            GestionTablasReservas.rellenarTablaReservas(reservas);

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

    private int contarConfirmadas(List<Reserva> reservas) {
        int n = 0;
        for (Reserva r : reservas) {
            if (r.getEstado().equals("CONFIRMADA")) {
                n++;
            }
        }
        return n;
    }

    private void eliminarReserva() {
        int fila = vReservas.jTableReservas.getSelectedRow();
        if (fila == -1) {
            vMensaje.Mensaje(vReservas, "¡No has seleccionado ninguna reserva!", "¡AVISO!", "aviso");
            return;
        }
        String idR = (String) vReservas.jTableReservas.getValueAt(fila, 0);
        int respuesta = vMensaje.confirmar(vReservas, "¿Seguro que quieres eliminar la reserva " + idR + "?");
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        Session sesion = null;
        Transaction tr = null;

        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            Reserva r = reservaDAO.buscarReserva(sesion, idR);
            if (r == null) {
                throw new IllegalArgumentException("La reserva ya no existe");
            }
            reservaDAO.eliminarReserva(sesion, r);
            tr.commit();

            mostrarTurnos();
            vMensaje.Mensaje(vReservas, "Reserva " + idR + " eliminada exitosamente", "Resultado Operacion", "info");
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

    private void nuevaReserva() {

        if (vReservas.jComboBoxTurno.getSelectedItem() == null) {
            vMensaje.Mensaje(vReservas, "¡No has seleccionado ningun turno!", "¡AVISO!", "aviso");
            return;
        }

        String idT = vReservas.jComboBoxTurno.getSelectedItem().toString().split(" - ")[0];

        Session sesion = null;
        Transaction tr = null;
        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            vCRUDReserva.jTextFieldId.setText(UtilDAO.siguienteId(sesion, "RESERVA", "idReserva", "R", 4));
            vCRUDReserva.jComboBoxCliente.removeAllItems();
            for (Cliente c : clienteDAO.listaClientes(sesion)) {
                vCRUDReserva.jComboBoxCliente.addItem(c.getIdCliente() + " - " + c.getNombre() + " " + c.getApellidos());
            }

            vCRUDReserva.jTextFieldTurno.setText(idT);
            vCRUDReserva.jTextFieldFecha.setText(LocalDateTime.now().format(FORMATO));
            Turno turno = turnoDAO.buscarTurno(sesion, idT);
            vCRUDReserva.jTextFieldImporte.setText(turno.getAventura().getPrecio().toString());
            tr.commit();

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
        vCRUDReserva.jComboBoxCliente.setEnabled(true);
        vCRUDReserva.jComboBoxEstado.setSelectedIndex(0);
        vCRUDReserva.jComboBoxValoracion.setSelectedIndex(0);
        vCRUDReserva.jComboBoxValoracion.setEnabled(false);
        vCRUDReserva.jButtonAceptar.setActionCommand("AceptarNuevaReserva");
        vCRUDReserva.setVisible(true);

    }

    private void aceptarNuevaReserva() {
        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            // 1) Del formulario a objetos (texto → DAO → objeto)
            Turno t = turnoDAO.buscarTurno(sesion, vCRUDReserva.jTextFieldTurno.getText());
            String textoCli = (String) vCRUDReserva.jComboBoxCliente.getSelectedItem();
            Cliente c = clienteDAO.buscarCliente(sesion, textoCli.split(" - ")[0]);/* TÚ: clienteDAO.buscarCliente con el split de textoCli */;
            String estado = (String) vCRUDReserva.jComboBoxEstado.getSelectedItem();
            LocalDateTime ahora = LocalDateTime.now();

            // 2) Aquí irán las reglas (parte B). De momento, nada.
            List<Reserva> reservas = reservaDAO.reservasDeTurno(sesion, t.getIdTurno());
            if (!ahora.isBefore(t.getFechaHora())) {
                throw new IllegalArgumentException("R6: el turno " + t.getIdTurno() + " ya ha empezado, no admite reservas");
            }

            for (Reserva r : reservas) {
                if (r.getCliente().getIdCliente().equals(c.getIdCliente())) {
                    throw new IllegalArgumentException("El cliente " + c.getIdCliente() + " ya tiene la reserva " + r.getIdReserva() + " en ese turno");
                }
            }

            int edad = Period.between(c.getFechaNacimiento(), t.getFechaHora().toLocalDate()).getYears();
            if (edad < t.getAventura().getEdadMinima()) {
                throw new IllegalArgumentException("R7: el cliente tendra " + edad + " años y la edad minima es " + t.getAventura().getEdadMinima());
            }

            if (estado.equals("CONFIRMADA") && contarConfirmadas(reservas) >= t.getCapacidad()) {
                throw new IllegalArgumentException("R8: el turno esta completo (" + t.getCapacidad() + " plazas confirmadas)");
            }
            // 3) Construir la reserva
            Reserva r = new Reserva();
            r.setIdReserva(vCRUDReserva.jTextFieldId.getText());
            r.setFechaReserva(ahora);
            r.setImporte(t.getAventura().getPrecio());
            r.setEstado(estado);
            r.setCliente(c);
            r.setTurno(t);
            // TÚ: setEstado, setCliente, setTurno

            reservaDAO.insertarReserva(sesion, r);
            tr.commit();

            vCRUDReserva.dispose();
            mostrarTurnos();
            vMensaje.Mensaje(vReservas, "Reserva " + r.getIdReserva() + " creada", "Resultado Operacion", "info");

        } catch (Exception e) {
            // TÚ: rollback de siempre
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vCRUDReserva, "Error: " + e.getMessage(), "ERROR", "error");
        } finally {
            // TÚ: cerrar sesión de siempre
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    private void modificarReserva() {

        int fila = vReservas.jTableReservas.getSelectedRow();
        if (fila == -1) {
            vMensaje.Mensaje(vReservas, "¡No has seleccionado ninguna reserva!", "¡AVISO!", "aviso");
            return;
        }

        String idR = (String) vReservas.jTableReservas.getValueAt(fila, 0);

        Session sesion = null;
        Transaction tr = null;
        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            Reserva r = reservaDAO.buscarReserva(sesion, idR);
            if (r == null) {
                throw new IllegalArgumentException("La reserva ya no existe");
            }
            vCRUDReserva.jTextFieldId.setText(r.getIdReserva());
            vCRUDReserva.jTextFieldTurno.setText(r.getTurno().getIdTurno());
            vCRUDReserva.jTextFieldFecha.setText(r.getFechaReserva().format(FORMATO));
            vCRUDReserva.jTextFieldImporte.setText(r.getImporte().toString());

            vCRUDReserva.jComboBoxCliente.removeAllItems();
            vCRUDReserva.jComboBoxCliente.addItem(r.getCliente().getIdCliente() + " - " + r.getCliente().getNombre() + " " + r.getCliente().getApellidos());

            vCRUDReserva.jComboBoxEstado.setSelectedItem(r.getEstado());

            if (r.getValoracion() == null) {
                vCRUDReserva.jComboBoxValoracion.setSelectedIndex(0);
            } else {
                vCRUDReserva.jComboBoxValoracion.setSelectedItem(String.valueOf(r.getValoracion()));
            }
            tr.commit();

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
        vCRUDReserva.jComboBoxCliente.setEnabled(false);     // no se cambia el cliente
        vCRUDReserva.jComboBoxValoracion.setEnabled(true);   // ahora SÍ se puede valorar
        vCRUDReserva.jButtonAceptar.setActionCommand("AceptarModificarReserva");
        vCRUDReserva.setVisible(true);
    }

    private void aceptarModificarReserva() {

        Session sesion = null;
        Transaction tr = null;

        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            Reserva r = reservaDAO.buscarReserva(sesion, vCRUDReserva.jTextFieldId.getText());
            Turno t = r.getTurno();
            String estadoAntiguo = r.getEstado();
            String estadoNuevo = (String) vCRUDReserva.jComboBoxEstado.getSelectedItem();
            Short valoracion = null;
            if (vCRUDReserva.jComboBoxValoracion.getSelectedIndex() != 0) {
                valoracion = Short.valueOf((String) vCRUDReserva.jComboBoxValoracion.getSelectedItem());
            }

            //Reglas
            if (estadoAntiguo.equals("CANCELADA") && !estadoNuevo.equals("CANCELADA")) {
                throw new IllegalArgumentException("R11: El estado antiguo de la reserva " + r.getIdReserva() + " era CANCELADA");
            }

            List<Reserva> reservas = reservaDAO.reservasDeTurno(sesion, t.getIdTurno());

            if (!estadoAntiguo.equals("CONFIRMADA") && estadoNuevo.equals("CONFIRMADA") && contarConfirmadas(reservas) >= t.getCapacidad()) {
                throw new IllegalArgumentException("R8: Aforo maximo alcanzado");
            }

            if (valoracion != null) {

                if (!estadoNuevo.equals("CONFIRMADA")) {
                    throw new IllegalArgumentException("R10: Solo se pueden valorar reservas confirmadas");
                }
                
                LocalDateTime fin = t.getFechaHora().plusMinutes(t.getAventura().getDuracion());
                if(!LocalDateTime.now().isAfter(fin)){
                    throw new IllegalArgumentException("R10: el turno no termina hasta " + fin.format(FORMATO));
                }

            }
            
            if(r.getValoracion() != null && !estadoNuevo.equals("CONFIRMADA")){
                throw new IllegalArgumentException("La reserva " + r.getIdReserva() + " ya esta valorada y debe seguir CONFIRMADA");
            }

            r.setEstado(estadoNuevo);
            r.setValoracion(valoracion);
            reservaDAO.modificarReserva(sesion, r);
            tr.commit();

            vCRUDReserva.dispose();
            mostrarTurnos();
            vMensaje.Mensaje(vReservas, "Reserva " + r.getIdReserva() + " modificada", "Resultado Operacion", "info");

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

    @Override
    public void actionPerformed(ActionEvent e) {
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
