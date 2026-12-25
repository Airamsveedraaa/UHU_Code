package Controlador;

import Modelo.Aventura;
import Modelo.AventuraDAO;
import Modelo.Guia;
import Modelo.GuiaDAO;
import Modelo.Turno;
import Modelo.TurnoDAO;
import Modelo.UtilDAO;
import Vista.GestionTablasTurnos;
import Vista.VistaCRUDTurno;
import Vista.VistaGestionTurnos;
import Vista.VistaMensajes;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.WindowConstants;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

public class ControladorTurno implements ActionListener {

    private final SessionFactory sessionFactory;
    private final TurnoDAO turnoDAO;
    private final VistaGestionTurnos vTurnos;
    private final VistaMensajes vMensaje;
    private final String idAventura;      // ← de qué aventura son los turnos
    private final VistaCRUDTurno vCRUDTurno;
    private final GuiaDAO guiaDAO;
    private final AventuraDAO aventuraDAO;
    private final String nombreAventura;

    public ControladorTurno(SessionFactory sessionFactory, String idAventura, String nombreAventura) {
        this.sessionFactory = sessionFactory;
        this.turnoDAO = new TurnoDAO();
        this.vMensaje = new VistaMensajes();
        this.idAventura = idAventura;
        this.vTurnos = new VistaGestionTurnos();
        this.nombreAventura = nombreAventura;
        this.guiaDAO = new GuiaDAO();
        this.aventuraDAO = new AventuraDAO();
        this.vCRUDTurno = new VistaCRUDTurno();

        vTurnos.setTitle("Gestión de Turnos");
        vTurnos.jLabelTitulo.setText("Turnos de " + idAventura + " - " + nombreAventura);
        GestionTablasTurnos.inicializarTablaTurnos(vTurnos);
        GestionTablasTurnos.dibujarTablaTurnos(vTurnos);
        addListeners();
        configurarDialogoCRUD();
        refrescaTablaTurnos();
        vTurnos.setVisible(true);          // ← SIEMPRE lo último
    }

    private void addListeners() {
        vTurnos.jButtonNuevoTurno.addActionListener(this);
        vTurnos.jButtonEliminarTurno.addActionListener(this);
        vTurnos.jButtonCerrar.addActionListener(this);
        vCRUDTurno.jButtonAceptar.addActionListener(this);
        vCRUDTurno.jButtonCancelar.addActionListener(this);
    }

    private void configurarDialogoCRUD() {
        vTurnos.setLocationRelativeTo(null);
        vTurnos.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vTurnos.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        vTurnos.setResizable(false);
        vCRUDTurno.setLocationRelativeTo(null);
        vCRUDTurno.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vCRUDTurno.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        vCRUDTurno.setResizable(false);

    }

    private void refrescaTablaTurnos() {

        Session sesion = null;
        Transaction tr = null;
        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            List<Turno> turnos = turnoDAO.turnosDeAventura(sesion, idAventura);
            GestionTablasTurnos.vaciarTablaTurnos();
            GestionTablasTurnos.rellenarTablaTurnos(turnos);
            tr.commit();
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vTurnos, "Error al cargar los turnos\n" + e.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }

        }
    }

    private void eliminarTurno() {
        int fila = vTurnos.jTableTurnos.getSelectedRow();
        if (fila == -1) {
            vMensaje.Mensaje(vTurnos, "¡No has seleccionado ningún turno!", "¡AVISO!", "aviso");
            return;
        }
        String idT = (String) vTurnos.jTableTurnos.getValueAt(fila, 0);
        int respuesta = vMensaje.confirmar(vTurnos, "¿Seguro que quieres eliminar el turno " + idT + "?");
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        Session sesion = null;
        Transaction tr = null;

        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            Turno t = turnoDAO.buscarTurno(sesion, idT);
            if (t == null) {
                throw new IllegalArgumentException("El turno ya no existe");
            } else if (!t.getReservas().isEmpty()) {
                throw new IllegalArgumentException("El turno tiene reservas y no se puede eliminar");
            }
            turnoDAO.eliminarTurno(sesion, t);
            tr.commit();

            refrescaTablaTurnos();
            vMensaje.Mensaje(vTurnos, "Turno " + idT + " eliminado exitosamente", "Resultado Operacion", "info");
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vTurnos, "Error en la eliminación del turno " + e.getMessage(), "ERROR", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    private void nuevoTurno() {
        Session sesion = null;
        Transaction tr = null;

        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            vCRUDTurno.jTextFieldId.setText(UtilDAO.siguienteId(sesion, "TURNO", "idTurno", "T", 4));

            vCRUDTurno.jComboBoxGuia.removeAllItems();

            for (Guia g : guiaDAO.listaGuias(sesion)) {

                vCRUDTurno.jComboBoxGuia.addItem(g.getIdGuia() + " - " + g.getNombre() + " " + g.getApellidos());

            }

            tr.commit();
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vTurnos, "Error al preparar el nuevo turno: " + e.getMessage(), "ERROR", "error");
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        vCRUDTurno.jTextFieldAventura.setText(idAventura + " - " + nombreAventura);
        vCRUDTurno.jDateChooserFechaHora.setDate(null);
        vCRUDTurno.jTextFieldCapacidad.setText("");
        vCRUDTurno.setTitle("Nuevo Turno");
        vCRUDTurno.setVisible(true);
        refrescaTablaTurnos();
    }

    private void aceptarTurno() {
        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            //Cliente g = leerFormulario();
            Turno t = leerFormulario(sesion);
            
            
            int duracion = t.getAventura().getDuracion();
            
            for (Turno otro : turnoDAO.turnosDeAventura(sesion, idAventura)){
                if(seSolapan(t.getFechaHora(), duracion, otro.getFechaHora(), duracion)){
                    throw new IllegalArgumentException("R4: se solapa con el turno " + otro.getIdTurno() + " de esta aventura (" + otro.getFechaHora() + ")");
                }
            }
            
            for(Turno otro : turnoDAO.turnosDeGuia(sesion, t.getGuia().getIdGuia())){
                if(seSolapan(t.getFechaHora(),duracion, otro.getFechaHora(), otro.getAventura().getDuracion())){
                    throw new IllegalArgumentException("R5: El guia ya tiene el turno " + otro.getIdTurno() + " de la aventura " + otro.getAventura().getIdAventura() + " (" + otro.getFechaHora() + ")");
                }
            }
            
            //insertar + commit
            turnoDAO.insertarTurno(sesion, t);
            tr.commit();
            vMensaje.Mensaje(vCRUDTurno, "Turno " + t.getIdTurno() + " insertado correctamente", "EXITO", "info");
            vCRUDTurno.dispose();
            //mensaje de éxito + vCRUDCliente.dispose();
        } catch (Exception e) {
            // rollback + mensaje de error (SIN dispose → el diálogo sigue abierto)
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vCRUDTurno, e.getMessage(), "ERROR", "error");
        } finally {
            // cerrar sesión
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    private Turno leerFormulario(Session sesion) {
        Turno t = new Turno();
        t.setIdTurno(vCRUDTurno.jTextFieldId.getText());

        // FECHA: comprobar el null ANTES de convertir
        Date fecha = vCRUDTurno.jDateChooserFechaHora.getDate();
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha y hora son obligatorias");
        }
        t.setFechaHora(fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());

        // CAPACIDAD: leerShort ya da error si no es un número
        short capacidad = leerShort(vCRUDTurno.jTextFieldCapacidad.getText(), "capacidad");
        // TÚ: si capacidad <= 0 → error
        if (capacidad <= 0) {
            throw new IllegalArgumentException("La capacidad no puede ser 0 o menor que 0");
        }
        t.setCapacidad(capacidad);

        // GUÍA: texto del combo → id → objeto
        String textoGuia = (String) vCRUDTurno.jComboBoxGuia.getSelectedItem();
        // TÚ: si textoGuia es null → error "Selecciona un guía"
        if (textoGuia == null) {
            throw new IllegalArgumentException("¡No se ha seleccionado ningun guia!");
        }
        String idGuia = textoGuia.split(" - ")[0];
        Guia g = guiaDAO.buscarGuia(sesion, idGuia);
        // TÚ: si g es null → error "El guía ya no existe"
        if (g == null) {
            throw new IllegalArgumentException("El guia ya no existe");
        }
        t.setGuia(g);

        // AVENTURA: el objeto, a partir del idAventura del atributo
        // TÚ: lo mismo con aventuraDAO.buscarAventura(sesion, idAventura) → t.setAventura(a)
        Aventura a = aventuraDAO.buscarAventura(sesion, idAventura);
        if (a == null) {
            throw new IllegalArgumentException("La aventura ya no existe");
        }
        
        t.setAventura(a);
        
        return t;
    }

    private Short leerShort(String texto, String campo) {
        try {
            return Short.parseShort(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo " + campo + " debe de ser un número entero");
        }
    }
    
    public static boolean seSolapan(LocalDateTime inicioA, int duracionA, LocalDateTime inicioB, int duracionB){
        LocalDateTime finA = inicioA.plusMinutes(duracionA);
        LocalDateTime finB = inicioB.plusMinutes(duracionB);
        
        return inicioA.isBefore(finB) &&  inicioB.isBefore(finA);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "NuevoTurno":
                nuevoTurno();
                break;
            case "AceptarTurno":
                aceptarTurno();
                break;
            case "CancelarTurno":
                vCRUDTurno.dispose();
                break;
            case "EliminarTurno":
                eliminarTurno();
                break;
            case "CerrarTurnos":
                vTurnos.dispose();
                break;
        }
    }
}
