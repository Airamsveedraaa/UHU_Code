/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Aventura;
import Modelo.AventuraDAO;
import Modelo.Reserva;
import Modelo.Turno;
import Modelo.TurnoDAO;
import Modelo.UtilDAO;
import Vista.GestionTablasAventuras;
import Vista.VistaCRUDAventura;
import Vista.VistaGestionAventuras;
import Vista.VistaMensajes;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.util.ArrayList;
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
public class ControladorAventura implements ActionListener {

    private final SessionFactory sessionFactory;
    private final AventuraDAO aventuraDAO;
    private VistaGestionAventuras vAventuras;
    private VistaMensajes vMensaje;
    private VistaCRUDAventura vCRUDAventura;
    private TurnoDAO turnoDAO;
    private boolean esAlta;

    public ControladorAventura(SessionFactory sessionFactory, VistaGestionAventuras vAventuras) {
        this.sessionFactory = sessionFactory;
        this.aventuraDAO = new AventuraDAO();
        this.turnoDAO = new TurnoDAO();
        this.vAventuras = vAventuras;
        this.vMensaje = new VistaMensajes();
        this.vCRUDAventura = new VistaCRUDAventura();
        addListeners();
        configurarDialogoCRUD();

    }

    public void addListeners() {
        vAventuras.jButtonBajaAventura.addActionListener(this);
        vAventuras.jButtonGestionTurnos.addActionListener(this);
        vAventuras.jButtonModificarAventura.addActionListener(this);
        vAventuras.jButtonNuevaAventura.addActionListener(this);
        vCRUDAventura.jButtonAceptar.addActionListener(this);
        vCRUDAventura.jButtonCancelar.addActionListener(this);
        vAventuras.jButtonFiltrar.addActionListener(this);
        vAventuras.jButtonQuitarFiltro.addActionListener(this);
    }

    private void configurarDialogoCRUD() {
        vCRUDAventura.setLocationRelativeTo(null);
        vCRUDAventura.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vCRUDAventura.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        vCRUDAventura.setResizable(false);

    }

    public void inicializarVista() {
        GestionTablasAventuras.dibujarTablaAventuras(vAventuras);
        refrescaTablaAventuras();
    }

    private void refrescaTablaAventuras() {

        Session sesion = null;
        Transaction tr = null;
        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            List<Aventura> aventuras = aventuraDAO.listaAventuras(sesion);
            GestionTablasAventuras.vaciarTablaAventuras();
            GestionTablasAventuras.rellenarTablaAventuras(aventuras);
            tr.commit();
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(null, "Error en la petición de aventuras\n" + e.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }

        }
    }

    private void filtrarAventuras() {

        Session sesion = null;
        Transaction tr = null;
        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            String nombre = vAventuras.jTextFieldFiltroNombre.getText().trim();
            String tipo = (String) vAventuras.jComboBoxFiltroTipo.getSelectedItem();
            String dificultad = (String) vAventuras.jComboBoxFiltroDificultad.getSelectedItem();

            List<Aventura> aventuras = aventuraDAO.filtrarAventuras(sesion, nombre, tipo, dificultad);
            GestionTablasAventuras.vaciarTablaAventuras();
            GestionTablasAventuras.rellenarTablaAventuras(aventuras);
            tr.commit();
            if (aventuras.isEmpty()) {
                vMensaje.Mensaje(vAventuras, "No hay aventuras que cumplan el filtro", "AVISO", "aviso");
                return;
            }
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vAventuras, "Error en la petición de aventuras\n" + e.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }

        }
    }

    private void quitarFiltro() {
        vAventuras.jTextFieldFiltroNombre.setText("");
        vAventuras.jComboBoxFiltroTipo.setSelectedIndex(0);
        vAventuras.jComboBoxFiltroDificultad.setSelectedIndex(0);
        refrescaTablaAventuras();
    }

    private void nuevaAventura() {

        Session sesion = null;
        Transaction tr = null;
        String id = null;
        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            id = UtilDAO.siguienteId(sesion, "AVENTURA", "idAventura", "AV", 3);

            tr.commit();
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vAventuras, "Error al generar el ID de la Aventura " + e.getMessage(), "ERROR", "error");
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        vCRUDAventura.jTextFieldId.setText(id);
        vCRUDAventura.jTextFieldDescripcion.setText("");
        vCRUDAventura.jTextFieldDuracion.setText("");
        vCRUDAventura.jTextFieldEdadMinima.setText("");
        vCRUDAventura.jTextFieldNombre.setText("");
        vCRUDAventura.jTextFieldPrecio.setText("");
        vCRUDAventura.jComboBoxDificultad.setSelectedIndex(0);
        vCRUDAventura.jComboBoxTipo.setSelectedIndex(0);
        vCRUDAventura.setTitle("Nueva Aventura");
        esAlta = true;
        vCRUDAventura.setVisible(true);

        refrescaTablaAventuras();

    }

    private void aceptarAventura() {
        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            //Cliente g = leerFormulario();
            Aventura a = leerFormulario();
            //validaciones
            //Comprobaciones R1 y R2

            if (a.getNombre().isBlank()) {
                throw new IllegalArgumentException("El nombre es obligatorio");
            }

            if (a.getNombre().length() > 100) {
                throw new IllegalArgumentException("El nombre no puede superar 100 caracteres");
            }

            if (a.getDescripcion().isBlank()) {
                a.setDescripcion(null);
            }

            if (a.getDuracion() <= 0) {
                throw new IllegalArgumentException("La duracion debe de ser mayor a 0");
            }

            if (a.getEdadMinima() < 0) {
                throw new IllegalArgumentException("La edad minima debe de ser un numero mayor o igual que 0");
            }

            if (a.getPrecio().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("El precio de la aventura debe de ser mayor o igual que 0");
            }
            if (a.getPrecio().compareTo(new BigDecimal("999999.99")) > 0) {
                throw new IllegalArgumentException("El precio no puede superar 999999.99 €");
            }

            //insertar + commit
            if (esAlta) {
                aventuraDAO.insertarAventura(sesion, a);
            } else {
                Aventura original = aventuraDAO.buscarAventura(sesion, a.getIdAventura());
                List<Turno> turnos = new ArrayList<>(original.getTurnos());
                int nuevaDur = a.getDuracion();

                // R12 + R4: los turnos de esta aventura no pueden solaparse con la nueva duración
                for (int i = 0; i < turnos.size(); i++) {
                    for (int j = i + 1; j < turnos.size(); j++) {
                        Turno t1 = turnos.get(i);
                        Turno t2 = turnos.get(j);
                        if (ControladorTurno.seSolapan(t1.getFechaHora(), nuevaDur, t2.getFechaHora(), nuevaDur)) {
                            throw new IllegalArgumentException("R4: con una duración de " + nuevaDur
                                    + " minutos, los turnos " + t1.getIdTurno() + " (" + t1.getFechaHora()
                                    + ") y " + t2.getIdTurno() + " (" + t2.getFechaHora() + ") se solaparían");
                        }
                    }
                }

                // R12 + R5: los guías de sus turnos no pueden quedar en dos turnos a la vez
                for (Turno t : turnos) {
                    for (Turno otro : turnoDAO.turnosDeGuia(sesion, t.getGuia().getIdGuia())) {
                        if (otro.getAventura().getIdAventura().equals(a.getIdAventura())) {
                            continue;   // los turnos de esta aventura ya los comprueba R4
                        }
                        if (ControladorTurno.seSolapan(t.getFechaHora(), nuevaDur, otro.getFechaHora(), otro.getAventura().getDuracion())) {
                            throw new IllegalArgumentException("R5: con una duración de " + nuevaDur
                                    + " minutos, el guía " + t.getGuia().getIdGuia() + " tendría a la vez el turno "
                                    + t.getIdTurno() + " y el turno " + otro.getIdTurno()
                                    + " de la aventura " + otro.getAventura().getIdAventura());
                        }
                    }
                }

                // R12 + R7: los clientes con reserva deben tener la edad mínima en la fecha del turno
                for (Turno t : turnos) {
                    for (Reserva r : t.getReservas()) {
                        int edad = Period.between(r.getCliente().getFechaNacimiento(),
                                t.getFechaHora().toLocalDate()).getYears();
                        if (edad < a.getEdadMinima()) {
                            throw new IllegalArgumentException("R7: el cliente " + r.getCliente().getIdCliente()
                                    + " tendrá " + edad + " años en el turno " + t.getIdTurno()
                                    + " y la edad mínima sería " + a.getEdadMinima());
                        }
                    }
                }

                aventuraDAO.modificarAventura(sesion, a);
            }
            tr.commit();
            if (esAlta) {
                vMensaje.Mensaje(vCRUDAventura, "Aventura insertada correctamente", "EXITO", "info");
            } else {
                vMensaje.Mensaje(vCRUDAventura, "Aventura modificada correctamente", "EXITO", "info");
            }
            vCRUDAventura.dispose();
            //mensaje de éxito + vCRUDCliente.dispose();
        } catch (Exception e) {
            // rollback + mensaje de error (SIN dispose → el diálogo sigue abierto)
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vCRUDAventura, e.getMessage(), "ERROR", "error");
        } finally {
            // cerrar sesión
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    private Aventura leerFormulario() {
        Aventura a = new Aventura();
        a.setIdAventura(vCRUDAventura.jTextFieldId.getText().trim());
        a.setNombre(vCRUDAventura.jTextFieldNombre.getText().trim());
        a.setDescripcion(vCRUDAventura.jTextFieldDescripcion.getText().trim());
        a.setDuracion(leerShort(vCRUDAventura.jTextFieldDuracion.getText(), "duracion"));
        a.setEdadMinima(leerShort(vCRUDAventura.jTextFieldEdadMinima.getText(), "edad minima"));
        a.setPrecio(leerPrecio(vCRUDAventura.jTextFieldPrecio.getText()));
        a.setTipo((String) vCRUDAventura.jComboBoxTipo.getSelectedItem());
        a.setDificultad((String) vCRUDAventura.jComboBoxDificultad.getSelectedItem());

        return a;
    }

    private Short leerShort(String texto, String campo) {
        try {
            return Short.parseShort(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo " + campo + " debe de ser un número entero");
        }
    }

    private BigDecimal leerPrecio(String texto) {
        try {
            return new BigDecimal(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo precio debe de ser un número decimal");
        }
    }

    private void bajaAventura() {
        int fila = vAventuras.jTableAventuras.getSelectedRow();

        if (fila == -1) {
            vMensaje.Mensaje(vAventuras, "¡No has seleccionado ninguna aventura!", "¡AVISO!", "aviso");
            return;
        }

        String idAv = (String) vAventuras.jTableAventuras.getValueAt(fila, 0);
        int numTurnos;
        Session sesion = null;
        Transaction tr = null;

        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            Aventura a = aventuraDAO.buscarAventura(sesion, idAv);
            if (a == null) {
                throw new IllegalArgumentException("La aventura ya no existe");
            }

            for (Turno t : a.getTurnos()) {
                if (!t.getReservas().isEmpty()) {
                    throw new IllegalArgumentException("El turno " + t.getIdTurno() + " aún tiene reservas");
                }
            }
            numTurnos = a.getTurnos().size();
            tr.commit();
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vAventuras, "No se puede eliminar la aventura: " + e.getMessage(), "ERROR", "error");
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        String texto = "¿Seguro que quieres eliminar la aventura " + idAv + " ?";
        if (numTurnos > 0) {
            texto += "\nSe eliminaran tambien sus " + numTurnos + " turnos";
        }

        int respuesta = vMensaje.confirmar(vAventuras, texto);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            Aventura a = aventuraDAO.buscarAventura(sesion, idAv);
            if (a == null) {
                throw new IllegalArgumentException("La aventura ya no existe");
            }
            aventuraDAO.eliminarAventura(sesion, a);
            tr.commit();
            refrescaTablaAventuras();
            vMensaje.Mensaje(vAventuras, "La aventura con id " + idAv + " ha sido eliminada exitosamente", "Resultado operacion", "info");
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vAventuras, "Error en la eliminacion de la aventura: " + e.getMessage(), "ERROR", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    private void modificarAventura() {
        int fila = vAventuras.jTableAventuras.getSelectedRow();
        if (fila == -1) {
            vMensaje.Mensaje(vAventuras, "¡No has seleccionado ninguna aventura!", "¡AVISO!", "aviso");
            return;
        }
        String idAv = (String) vAventuras.jTableAventuras.getValueAt(fila, 0);

        Session sesion = null;
        Transaction tr = null;
        Aventura a = null;
        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            a = aventuraDAO.buscarAventura(sesion, idAv);

            tr.commit();
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vAventuras, "Error al cargar la aventura " + e.getMessage(), "ERROR", "error");
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        vCRUDAventura.jTextFieldId.setText(a.getIdAventura());
        vCRUDAventura.jTextFieldNombre.setText(a.getNombre());
        vCRUDAventura.jTextFieldDescripcion.setText(a.getDescripcion());
        vCRUDAventura.jTextFieldDuracion.setText(String.valueOf(a.getDuracion()));
        vCRUDAventura.jTextFieldEdadMinima.setText(String.valueOf(a.getEdadMinima()));
        vCRUDAventura.jTextFieldPrecio.setText(String.valueOf(a.getPrecio()));
        vCRUDAventura.jComboBoxDificultad.setSelectedItem(a.getDificultad());
        vCRUDAventura.jComboBoxTipo.setSelectedItem(a.getTipo());

        esAlta = false;
        vCRUDAventura.setTitle("Modificar Aventura");
        vCRUDAventura.setVisible(true);
        refrescaTablaAventuras();
    }

    private void gestionTurnos() {

        int fila = vAventuras.jTableAventuras.getSelectedRow();
        if (fila == -1) {
            vMensaje.Mensaje(vAventuras, "¡No has seleccionado ninguna aventura!", "¡AVISO!", "aviso");
            return;
        }

        String idAv = (String) vAventuras.jTableAventuras.getValueAt(fila, 0);
        String nombre = (String) vAventuras.jTableAventuras.getValueAt(fila, 1);

        new ControladorTurno(sessionFactory, idAv, nombre);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "NuevaAventura":
                nuevaAventura();
                break;
            case "BajaAventura":
                bajaAventura();
                break;
            case "ModificarAventura":
                modificarAventura();
                break;
            case "GestiondeTurnos":
                gestionTurnos();
                break;
            case "AceptarAventura":
                aceptarAventura();
                break;
            case "CancelarAventura":
                vCRUDAventura.dispose();
                break;
            case "FiltrarAventuras":
                filtrarAventuras();
                break;
            case "QuitarFiltro":
                quitarFiltro();
                break;
            default:
                vMensaje.Mensaje(vAventuras, "ERROR, NO SE HA PULSADO BOTON", "ERROR", "error");
                break;
        }
    }
}
