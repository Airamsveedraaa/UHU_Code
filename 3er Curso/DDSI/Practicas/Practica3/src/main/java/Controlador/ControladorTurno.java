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

/**
 * Controlador de la ventana modal de gestión de turnos de una aventura (botón
 * "Gestión de Turnos" del panel de aventuras). Muestra sus turnos y permite
 * dar de alta turnos nuevos (comprobando la capacidad y las reglas R4 y R5) y
 * darlos de baja si no tienen reservas.
 * <p>
 * Se crea un controlador nuevo cada vez que se abre la ventana, para la
 * aventura seleccionada: el constructor la prepara y la muestra.
 *
 * @author Airam
 */
public class ControladorTurno implements ActionListener {

    /** Conexión con la base de datos. */
    private final SessionFactory sessionFactory;
    /** DAO de turnos. */
    private final TurnoDAO turnoDAO;
    /** Ventana con la tabla de turnos. */
    private final VistaGestionTurnos vTurnos;
    /** Vista para mostrar mensajes emergentes. */
    private final VistaMensajes vMensaje;
    /** Identificador de la aventura cuyos turnos se gestionan (lo necesitan varios métodos). */
    private final String idAventura;
    /** Formulario modal para dar de alta un turno. */
    private final VistaCRUDTurno vCRUDTurno;
    /** DAO de guías, para el desplegable de guías y para buscar el guía elegido. */
    private final GuiaDAO guiaDAO;
    /** DAO de aventuras, para obtener el objeto Aventura del turno nuevo. */
    private final AventuraDAO aventuraDAO;
    /** Nombre de la aventura, para el título de la ventana y el formulario. */
    private final String nombreAventura;

    /**
     * Prepara la ventana de turnos de la aventura indicada y la muestra. Como
     * la ventana es modal, setVisible(true) bloquea hasta que se cierra; por
     * eso es la última instrucción.
     *
     * @param sessionFactory conexión con la base de datos
     * @param idAventura identificador de la aventura (por ejemplo "AV001")
     * @param nombreAventura nombre de la aventura
     */
    public ControladorTurno(SessionFactory sessionFactory, String idAventura, String nombreAventura) {
        // PASO 1: guardar los datos recibidos (conexión y aventura) en atributos, porque los
        // necesitan los demás métodos, y crear los DAO y las ventanas
        this.sessionFactory = sessionFactory;
        this.turnoDAO = new TurnoDAO();
        this.vMensaje = new VistaMensajes();
        this.idAventura = idAventura;
        this.vTurnos = new VistaGestionTurnos();
        this.nombreAventura = nombreAventura;
        this.guiaDAO = new GuiaDAO();
        this.aventuraDAO = new AventuraDAO();
        this.vCRUDTurno = new VistaCRUDTurno();

        // PASO 2: título y etiqueta con la aventura, y preparar la tabla (modelo y columnas)
        vTurnos.setTitle("Gestión de Turnos");
        vTurnos.jLabelTitulo.setText("Turnos de " + idAventura + " - " + nombreAventura);
        GestionTablasTurnos.inicializarTablaTurnos(vTurnos);
        GestionTablasTurnos.dibujarTablaTurnos(vTurnos);
        // PASO 3: registrar los oyentes y configurar las ventanas
        addListeners();
        configurarDialogoCRUD();
        // PASO 4: cargar los turnos en la tabla
        refrescaTablaTurnos();
        // Siempre lo último: al ser modal, el programa se queda aquí hasta cerrar la ventana
        vTurnos.setVisible(true);
    }

    /**
     * Registra este controlador como oyente de los botones de la ventana de
     * turnos y del formulario.
     */
    private void addListeners() {
        vTurnos.jButtonNuevoTurno.addActionListener(this);
        vTurnos.jButtonEliminarTurno.addActionListener(this);
        vTurnos.jButtonCerrar.addActionListener(this);
        vCRUDTurno.jButtonAceptar.addActionListener(this);
        vCRUDTurno.jButtonCancelar.addActionListener(this);
    }

    /**
     * Configura las dos ventanas: centradas, modales, se destruyen al cerrarse
     * y no se redimensionan.
     */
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

    /**
     * Vuelve a leer los turnos de la aventura y rellena la tabla.
     */
    private void refrescaTablaTurnos() {

        // PASO 1: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;
        try {

            // PASO 2: abrir sesión y transacción
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            // PASO 3: pedir los turnos al DAO, vaciar la tabla y rellenarla
            List<Turno> turnos = turnoDAO.turnosDeAventura(sesion, idAventura);
            GestionTablasTurnos.vaciarTablaTurnos();
            GestionTablasTurnos.rellenarTablaTurnos(turnos);
            // PASO 4: confirmar
            tr.commit();
        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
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

    /**
     * Da de baja el turno seleccionado, previa confirmación. No se permite si
     * el turno tiene reservas.
     */
    private void eliminarTurno() {
        // PASO 1: comprobar que hay un turno seleccionado; si no, avisar y salir
        // getSelectedRow() devuelve -1 si no hay ninguna fila seleccionada
        int fila = vTurnos.jTableTurnos.getSelectedRow();
        if (fila == -1) {
            vMensaje.Mensaje(vTurnos, "¡No has seleccionado ningún turno!", "¡AVISO!", "aviso");
            return;
        }
        // PASO 2: sacar el id de la fila y pedir confirmación (si no dice Sí, no se hace nada)
        // Columna 0 = identificador del turno
        String idT = (String) vTurnos.jTableTurnos.getValueAt(fila, 0);
        int respuesta = vMensaje.confirmar(vTurnos, "¿Seguro que quieres eliminar el turno " + idT + "?");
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

            // PASO 4: buscar el turno EN ESTA SESIÓN y comprobar que se puede borrar (sin reservas)
            // Se vuelve a buscar en la BD con esta sesión: remove() necesita un objeto cargado en ella
            Turno t = turnoDAO.buscarTurno(sesion, idT);
            if (t == null) {
                throw new IllegalArgumentException("El turno ya no existe");
            // getReservas() es @OneToMany (carga perezosa): solo funciona con la sesión abierta
            } else if (!t.getReservas().isEmpty()) {
                throw new IllegalArgumentException("El turno tiene reservas y no se puede eliminar");
            }
            // PASO 5: borrar y confirmar
            turnoDAO.eliminarTurno(sesion, t);
            tr.commit();

            // PASO 6: refrescar la tabla e informar
            refrescaTablaTurnos();
            vMensaje.Mensaje(vTurnos, "Turno " + idT + " eliminado exitosamente", "Resultado Operacion", "info");
        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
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

    /**
     * Prepara y abre el formulario de alta: código siguiente (no editable),
     * aventura, desplegable con todos los guías y campos vacíos.
     */
    private void nuevoTurno() {
        // PASO 1: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;

        try {
            // PASO 2: abrir sesión y transacción, porque el id y los guías salen de la BD
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            // PASO 3: id siguiente y desplegable con todos los guías
            // R13: el código es el siguiente al mayor existente ("T0060" -> "T0061")
            vCRUDTurno.jTextFieldId.setText(UtilDAO.siguienteId(sesion, "TURNO", "idTurno", "T", 4));

            // Se vacía antes de rellenar; si no, cada vez que se abre se duplicarían los guías
            vCRUDTurno.jComboBoxGuia.removeAllItems();

            for (Guia g : guiaDAO.listaGuias(sesion)) {

                vCRUDTurno.jComboBoxGuia.addItem(g.getIdGuia() + " - " + g.getNombre() + " " + g.getApellidos());

            }

            // PASO 4: confirmar
            tr.commit();
        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
        // Si falla, return: no se abre el formulario
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vTurnos, "Error al preparar el nuevo turno: " + e.getMessage(), "ERROR", "error");
            // Si hubo error no se abre el formulario (el finally se ejecuta igualmente)
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        // PASO 5: poner la aventura (no editable) y dejar vacíos fecha y capacidad
        vCRUDTurno.jTextFieldAventura.setText(idAventura + " - " + nombreAventura);
        vCRUDTurno.jDateChooserFechaHora.setDate(null);
        vCRUDTurno.jTextFieldCapacidad.setText("");
        vCRUDTurno.setTitle("Nuevo Turno");
        // PASO 6: mostrar el formulario (modal: espera aquí) y al volver refrescar la tabla
        // El formulario es modal: se queda aquí hasta que se acepta o se cancela, y después se refresca
        vCRUDTurno.setVisible(true);
        refrescaTablaTurnos();
    }

    /**
     * Botón Aceptar del formulario: lee y valida los datos, comprueba R4 y R5
     * e inserta el turno. Si algo falla, muestra el motivo y el formulario
     * sigue abierto para corregirlo.
     */
    private void aceptarTurno() {
        // PASO 1: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;
        try {
            // PASO 2: abrir sesión y transacción: leer el formulario y las reglas consultan la BD
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            // PASO 3: leer y validar el formulario (fecha, capacidad, guía) y obtener el Turno
            Turno t = leerFormulario(sesion);
            
            
            // PASO 4: comprobar las reglas de solapamiento: R4 (misma aventura) y R5 (mismo guía).
            // La primera que falle salta al catch sin guardar nada
            // Todos los turnos de una aventura duran lo mismo: la duración de la aventura (en minutos)
            int duracion = t.getAventura().getDuracion();
            
            // R4: el turno nuevo no puede solaparse con otro turno de la misma aventura
            for (Turno otro : turnoDAO.turnosDeAventura(sesion, idAventura)){
                if(seSolapan(t.getFechaHora(), duracion, otro.getFechaHora(), duracion)){
                    throw new IllegalArgumentException("R4: se solapa con el turno " + otro.getIdTurno() + " de esta aventura (" + otro.getFechaHora() + ")");
                }
            }
            
            // R5: el guía no puede tener otro turno solapado, aunque sea de otra aventura;
            // por eso se usa la duración de la aventura del otro turno
            for(Turno otro : turnoDAO.turnosDeGuia(sesion, t.getGuia().getIdGuia())){
                if(seSolapan(t.getFechaHora(),duracion, otro.getFechaHora(), otro.getAventura().getDuracion())){
                    throw new IllegalArgumentException("R5: El guia ya tiene el turno " + otro.getIdTurno() + " de la aventura " + otro.getAventura().getIdAventura() + " (" + otro.getFechaHora() + ")");
                }
            }
            
            // PASO 5: todo correcto: insertar y confirmar
            turnoDAO.insertarTurno(sesion, t);
            tr.commit();
            // PASO 6: informar y cerrar el formulario
            vMensaje.Mensaje(vCRUDTurno, "Turno " + t.getIdTurno() + " insertado correctamente", "EXITO", "info");
            // Se cierra el formulario; nuevoTurno() refresca la tabla al volver del setVisible
            vCRUDTurno.dispose();
        // SI ALGO FALLA: rollback y mensaje SIN cerrar el formulario, para que el usuario corrija
        // SIEMPRE (finally): cerrar la sesión
        } catch (Exception e) {
            // El formulario es el padre del mensaje, para que salga por delante de él
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vCRUDTurno, e.getMessage(), "ERROR", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    /**
     * Crea un Turno con los datos del formulario, validándolos mientras los
     * lee: fecha obligatoria, capacidad entera mayor que 0 y guía elegido. La
     * aventura se obtiene del atributo idAventura.
     *
     * @param sesion sesión abierta, necesaria para buscar el guía y la aventura
     * @return el turno con todos sus datos, listo para comprobar R4/R5 e
     * insertar
     * @throws IllegalArgumentException si algún dato no es válido, con el
     * mensaje que se mostrará al usuario
     */
    private Turno leerFormulario(Session sesion) {
        // PASO 1: crear el Turno vacío y poner el id (no editable)
        Turno t = new Turno();
        t.setIdTurno(vCRUDTurno.jTextFieldId.getText());

        // PASO 2: fecha y hora (obligatoria)
        // FECHA: se comprueba el null ANTES de convertir (si no, NullPointerException)
        Date fecha = vCRUDTurno.jDateChooserFechaHora.getDate();
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha y hora son obligatorias");
        }
        // JDateChooser devuelve java.util.Date; la entidad usa LocalDateTime:
        // Date -> Instant -> fecha/hora en la zona del sistema -> LocalDateTime
        t.setFechaHora(fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());

        // PASO 3: capacidad (número entero mayor que 0)
        // CAPACIDAD: leerShort ya da error si está vacía o no es un número entero
        short capacidad = leerShort(vCRUDTurno.jTextFieldCapacidad.getText(), "capacidad");
        if (capacidad <= 0) {
            throw new IllegalArgumentException("La capacidad no puede ser 0 o menor que 0");
        }
        t.setCapacidad(capacidad);

        // PASO 4: guía elegido en el combo -> objeto Guia
        // GUÍA: texto del combo ("G005 - Nombre") -> id -> objeto Guia con el DAO
        String textoGuia = (String) vCRUDTurno.jComboBoxGuia.getSelectedItem();
        if (textoGuia == null) {
            throw new IllegalArgumentException("¡No se ha seleccionado ningun guia!");
        }
        String idGuia = textoGuia.split(" - ")[0];
        Guia g = guiaDAO.buscarGuia(sesion, idGuia);
        if (g == null) {
            throw new IllegalArgumentException("El guia ya no existe");
        }
        t.setGuia(g);

        // PASO 5: aventura (la del atributo) -> objeto Aventura, y devolver el turno completo
        // AVENTURA: el objeto, a partir del idAventura del atributo. Es obligatorio:
        // sin él, Hibernate da "not-null property references a null ... Turno.aventura"
        Aventura a = aventuraDAO.buscarAventura(sesion, idAventura);
        if (a == null) {
            throw new IllegalArgumentException("La aventura ya no existe");
        }
        
        t.setAventura(a);
        
        return t;
    }

    /**
     * Convierte un texto en número entero (short).
     *
     * @param texto texto escrito por el usuario
     * @param campo nombre del campo, para el mensaje de error
     * @return el número leído
     * @throws IllegalArgumentException si el texto está vacío o no es un número
     * entero
     */
    private Short leerShort(String texto, String campo) {
        if(texto.trim().isEmpty()){
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio");
        }
        try {
            // trim() quita los espacios de los extremos; parseShort lanza NumberFormatException si no es un número
            return Short.parseShort(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo " + campo + " debe de ser un numero entero");
        }
    }
    
    /**
     * Indica si dos intervalos de tiempo se solapan. Cada intervalo empieza en
     * su fecha y hora y dura los minutos indicados. Dos turnos seguidos (uno
     * acaba justo cuando empieza el otro) NO se solapan. Lo usan R4, R5 y la
     * modificación de la duración de una aventura.
     *
     * @param inicioA inicio del primer intervalo
     * @param duracionA duración del primer intervalo en minutos
     * @param inicioB inicio del segundo intervalo
     * @param duracionB duración del segundo intervalo en minutos
     * @return {@code true} si se solapan, {@code false} si no
     */
    public static boolean seSolapan(LocalDateTime inicioA, int duracionA, LocalDateTime inicioB, int duracionB){
        // PASO 1: calcular el final de cada intervalo (inicio + duración)
        LocalDateTime finA = inicioA.plusMinutes(duracionA);
        LocalDateTime finB = inicioB.plusMinutes(duracionB);
        
        // PASO 2: se solapan si cada uno empieza antes de que termine el otro
        // Se solapan si cada uno empieza antes de que acabe el otro (isBefore es estricto:
        // si A acaba a las 13:00 y B empieza a las 13:00, no se solapan)
        return inicioA.isBefore(finB) &&  inicioB.isBefore(finA);
    }

    /**
     * Atiende los botones de las dos ventanas según su actionCommand.
     *
     * @param e evento con el actionCommand del botón pulsado
     */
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
