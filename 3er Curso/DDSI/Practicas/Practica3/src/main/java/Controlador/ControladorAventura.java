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
 * Controlador del panel de gestión de aventuras. Muestra la tabla de aventuras
 * con su filtro (nombre, tipo y dificultad) y gestiona el alta, la
 * modificación y la baja mediante un formulario modal. Al modificar la
 * duración o la edad mínima comprueba que los turnos y reservas existentes
 * siguen cumpliendo R4, R5 y R7 (R12). También abre la ventana de turnos de la
 * aventura seleccionada.
 * <p>
 * El mismo formulario sirve para alta y modificación: el atributo esAlta
 * indica en qué modo se ha abierto.
 *
 * @author Airam
 */
public class ControladorAventura implements ActionListener {

    /** Conexión con la base de datos. */
    private final SessionFactory sessionFactory;
    /** DAO de aventuras. */
    private final AventuraDAO aventuraDAO;
    /** Panel con la tabla y el filtro de aventuras (lo crea el ControladorPrincipal). */
    private VistaGestionAventuras vAventuras;
    /** Vista para mostrar mensajes emergentes. */
    private VistaMensajes vMensaje;
    /** Formulario modal de alta y modificación. */
    private VistaCRUDAventura vCRUDAventura;
    /** DAO de turnos, para comprobar R5 al cambiar la duración. */
    private TurnoDAO turnoDAO;
    /** true si el formulario se abrió con "Nueva" (insertar); false si con "Modificar" (actualizar). */
    private boolean esAlta;

    /**
     * Crea el controlador del panel de aventuras, crea el formulario y
     * registra los oyentes de los botones.
     *
     * @param sessionFactory conexión con la base de datos
     * @param vAventuras panel de gestión de aventuras
     */
    public ControladorAventura(SessionFactory sessionFactory, VistaGestionAventuras vAventuras) {
        // PASO 1: guardar la conexión y el panel (los crea el ControladorPrincipal) y crear
        // los DAO, la vista de mensajes y el formulario
        this.sessionFactory = sessionFactory;
        this.aventuraDAO = new AventuraDAO();
        this.turnoDAO = new TurnoDAO();
        this.vAventuras = vAventuras;
        this.vMensaje = new VistaMensajes();
        this.vCRUDAventura = new VistaCRUDAventura();
        // PASO 2: registrar los oyentes y configurar el formulario. La tabla se rellena
        // después, cuando el ControladorPrincipal llama a inicializarVista()
        addListeners();
        configurarDialogoCRUD();

    }

    /**
     * Registra este controlador como oyente de los botones del panel (también
     * los del filtro) y del formulario.
     */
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

    /**
     * Configura el formulario: centrado, modal, se destruye al cerrarse y no se
     * redimensiona.
     */
    private void configurarDialogoCRUD() {
        vCRUDAventura.setLocationRelativeTo(null);
        vCRUDAventura.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vCRUDAventura.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        vCRUDAventura.setResizable(false);

    }

    /**
     * Pone las columnas de la tabla y la rellena con las aventuras. La llama el
     * ControladorPrincipal al crear el panel.
     */
    public void inicializarVista() {
        // PASO 1: poner columnas y anchos; PASO 2: cargar los datos
        GestionTablasAventuras.dibujarTablaAventuras(vAventuras);
        refrescaTablaAventuras();
    }

    /**
     * Vuelve a leer todas las aventuras y rellena la tabla. Se llama después de
     * cada alta, modificación o baja y al quitar el filtro.
     */
    private void refrescaTablaAventuras() {

        // PASO 1: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;
        try {

            // PASO 2: abrir sesión y transacción
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            // PASO 3: pedir todas las aventuras al DAO, vaciar la tabla y rellenarla
            List<Aventura> aventuras = aventuraDAO.listaAventuras(sesion);
            GestionTablasAventuras.vaciarTablaAventuras();
            GestionTablasAventuras.rellenarTablaAventuras(aventuras);
            // PASO 4: confirmar
            tr.commit();
        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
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

    /**
     * Botón "Filtrar": muestra en la tabla solo las aventuras que cumplen a la
     * vez el nombre (contiene el texto), el tipo y la dificultad elegidos. Si
     * ninguna cumple, la tabla queda vacía y se avisa.
     */
    private void filtrarAventuras() {

        // PASO 1: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;
        try {

            // PASO 2: abrir sesión y transacción
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            // PASO 3: leer los tres criterios del filtro
            String nombre = vAventuras.jTextFieldFiltroNombre.getText().trim();
            String tipo = (String) vAventuras.jComboBoxFiltroTipo.getSelectedItem();
            String dificultad = (String) vAventuras.jComboBoxFiltroDificultad.getSelectedItem();

            // PASO 4: pedir al DAO solo las que cumplen, vaciar la tabla y rellenarla
            // La consulta HQL hace todo el filtrado en la BD ("TODOS"/"TODAS" = sin filtrar)
            List<Aventura> aventuras = aventuraDAO.filtrarAventuras(sesion, nombre, tipo, dificultad);
            GestionTablasAventuras.vaciarTablaAventuras();
            GestionTablasAventuras.rellenarTablaAventuras(aventuras);
            // PASO 5: confirmar y, si no ha salido ninguna, avisar
            tr.commit();
            if (aventuras.isEmpty()) {
                vMensaje.Mensaje(vAventuras, "No hay aventuras que cumplan el filtro", "AVISO", "aviso");
                return;
            }
        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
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

    /**
     * Botón "Quitar filtro": deja los controles del filtro como al principio y
     * vuelve a mostrar todas las aventuras.
     */
    private void quitarFiltro() {
        // PASO 1: dejar los controles del filtro como al principio
        vAventuras.jTextFieldFiltroNombre.setText("");
        // Posición 0 = "TODOS" / "TODAS" (setSelectedIndex: por posición)
        vAventuras.jComboBoxFiltroTipo.setSelectedIndex(0);
        vAventuras.jComboBoxFiltroDificultad.setSelectedIndex(0);
        // PASO 2: volver a mostrar todas las aventuras
        refrescaTablaAventuras();
    }

    /**
     * Botón "Nueva": obtiene el código siguiente, deja el formulario vacío y lo
     * abre en modo alta.
     */
    private void nuevaAventura() {

        // PASO 1: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;
        String id = null;
        try {

            // PASO 2: abrir sesión y pedir el id siguiente a la BD (R13)
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            // R13: el código es el siguiente al mayor existente ("AV025" -> "AV026")
            id = UtilDAO.siguienteId(sesion, "AVENTURA", "idAventura", "AV", 3);

            // PASO 3: confirmar
            tr.commit();
        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
        // Si falla, return: no se abre el formulario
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

        // PASO 4: poner el id y dejar el resto del formulario en blanco
        vCRUDAventura.jTextFieldId.setText(id);
        vCRUDAventura.jTextFieldDescripcion.setText("");
        vCRUDAventura.jTextFieldDuracion.setText("");
        vCRUDAventura.jTextFieldEdadMinima.setText("");
        vCRUDAventura.jTextFieldNombre.setText("");
        vCRUDAventura.jTextFieldPrecio.setText("");
        vCRUDAventura.jComboBoxDificultad.setSelectedIndex(0);
        vCRUDAventura.jComboBoxTipo.setSelectedIndex(0);
        vCRUDAventura.setTitle("Nueva Aventura");
        // PASO 5: marcar el modo ALTA, para que aceptar sepa que debe insertar
        esAlta = true;
        // PASO 6: mostrar el formulario (modal: espera aquí) y al volver refrescar la tabla
        vCRUDAventura.setVisible(true);

        refrescaTablaAventuras();

    }

    /**
     * Botón Aceptar del formulario: lee y valida los datos y, según esAlta,
     * inserta o modifica la aventura. Al modificar comprueba R12 (los turnos y
     * reservas existentes deben seguir cumpliendo R4, R5 y R7 con la nueva
     * duración y edad mínima). Si algo falla, muestra el motivo y el formulario
     * sigue abierto para corregirlo.
     */
    private void aceptarAventura() {
        // PASO 1: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;
        try {
            // PASO 2: abrir sesión y transacción: R12 necesita consultar turnos y reservas
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            // PASO 3: pasar lo escrito en el formulario a un objeto Aventura
            // Se crea la Aventura con lo escrito (falla si duración, edad o precio no son números)
            Aventura a = leerFormulario();

            // PASO 4: validar obligatorios y rangos; la primera comprobación que falle lanza la
            // excepción y se salta al catch sin guardar nada
            // Campos obligatorios y rangos: nombre obligatorio, duración > 0, edad y precio >= 0
            if (a.getNombre().isBlank()) {
                throw new IllegalArgumentException("El nombre es obligatorio");
            }

            if (a.getNombre().length() > 100) {
                throw new IllegalArgumentException("El nombre no puede superar 100 caracteres");
            }

            // La descripción es opcional: si está vacía se guarda como NULL
            if (a.getDescripcion().isBlank()) {
                a.setDescripcion(null);
            }

            if (a.getDuracion() <= 0) {
                throw new IllegalArgumentException("La duracion debe de ser mayor a 0");
            }

            if (a.getEdadMinima() < 0) {
                throw new IllegalArgumentException("La edad minima debe de ser un numero mayor o igual que 0");
            }

            // BigDecimal no se compara con < o >: compareTo devuelve negativo, 0 o positivo
            if (a.getPrecio().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("El precio de la aventura debe de ser mayor o igual que 0");
            }
            // DECIMAL(8,2): como máximo 6 cifras enteras y 2 decimales
            if (a.getPrecio().compareTo(new BigDecimal("999999.99")) > 0) {
                throw new IllegalArgumentException("El precio no puede superar 999999.99 €");
            }

            // PASO 5: ALTA -> insertar directamente. MODIFICACIÓN -> antes comprobar R12: con la
            // nueva duración, sus turnos siguen sin solaparse (R4) y sus guías sin turnos a la vez (R5),
            // y con la nueva edad mínima, los clientes con reserva la siguen cumpliendo (R7)
            if (esAlta) {
                aventuraDAO.insertarAventura(sesion, a);
            } else {
                // Se cargan los turnos de la aventura tal como está en la BD (getTurnos() es
                // @OneToMany: se copia a una lista con la sesión abierta para recorrerla por posición)
                Aventura original = aventuraDAO.buscarAventura(sesion, a.getIdAventura());
                List<Turno> turnos = new ArrayList<>(original.getTurnos());
                int nuevaDur = a.getDuracion();

                // R12 + R4: los turnos de esta aventura no pueden solaparse con la nueva duración
                // Se compara cada pareja de turnos una sola vez (j empieza en i + 1)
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
                            // Los turnos de esta misma aventura ya los ha comprobado R4
                            continue;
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
                // La edad se calcula en la fecha de cada turno, no hoy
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

                // Todas las comprobaciones de R12 se cumplen: se modifica
                aventuraDAO.modificarAventura(sesion, a);
            }
            // PASO 6: confirmar
            tr.commit();
            // PASO 7: informar y cerrar el formulario
            if (esAlta) {
                vMensaje.Mensaje(vCRUDAventura, "Aventura insertada correctamente", "EXITO", "info");
            } else {
                vMensaje.Mensaje(vCRUDAventura, "Aventura modificada correctamente", "EXITO", "info");
            }
            vCRUDAventura.dispose();
        // SI ALGO FALLA: rollback y mensaje SIN cerrar el formulario, para que el usuario corrija
        // SIEMPRE (finally): cerrar la sesión
        } catch (Exception e) {
            // El formulario es el padre del mensaje, para que salga por delante de él
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vCRUDAventura, e.getMessage(), "ERROR", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    /**
     * Crea una Aventura con los datos escritos en el formulario (sin espacios
     * en los extremos), convirtiendo los campos numéricos. El tipo y la
     * dificultad se leen de los desplegables.
     *
     * @return la aventura con los datos del formulario
     * @throws IllegalArgumentException si la duración, la edad mínima o el
     * precio no son números válidos
     */
    private Aventura leerFormulario() {
        // PASO 1: crear la Aventura vacía y copiar cada campo, convirtiendo los numéricos
        // (si no son números, leerShort/leerPrecio lanzan la excepción con el mensaje)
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
            return Short.parseShort(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo " + campo + " debe de ser un numero entero");
        }
    }

    /**
     * Convierte un texto en precio (BigDecimal). Admite coma o punto decimal.
     *
     * @param texto texto escrito por el usuario
     * @return el precio leído
     * @throws IllegalArgumentException si el texto está vacío o no es un número
     */
    private BigDecimal leerPrecio(String texto) {
        if(texto.trim().isEmpty()){
            throw new IllegalArgumentException("El campo precio es obligatorio");
        }
        try {
            // BigDecimal para dinero: guarda los decimales exactos (double tiene errores de redondeo)
            return new BigDecimal(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo precio debe de ser un número decimal");
        }
    }

    /**
     * Botón "Baja": elimina la aventura seleccionada, previa confirmación. No
     * se permite si alguno de sus turnos tiene reservas. Si tiene turnos sin
     * reservas, la base de datos los borra también (ON DELETE CASCADE).
     */
    private void bajaAventura() {
        // PASO 1: comprobar que hay una aventura seleccionada; si no, avisar y salir
        int fila = vAventuras.jTableAventuras.getSelectedRow();

        if (fila == -1) {
            vMensaje.Mensaje(vAventuras, "¡No has seleccionado ninguna aventura!", "¡AVISO!", "aviso");
            return;
        }

        // PASO 2: sacar su id de la columna 0
        // Columna 0 = identificador de la aventura
        String idAv = (String) vAventuras.jTableAventuras.getValueAt(fila, 0);
        int numTurnos;
        // PASO 3: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;

        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            // PASO 4 (primera sesión): comprobar que ningún turno tiene reservas y contar los turnos
            // para avisar de que se borrarán también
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
        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
        // Si no se puede borrar, return: ni siquiera se pregunta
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

        // PASO 5: pedir confirmación, con la sesión ya cerrada (si no dice Sí, no se hace nada)
        String texto = "¿Seguro que quieres eliminar la aventura " + idAv + " ?";
        if (numTurnos > 0) {
            texto += "\nSe eliminaran tambien sus " + numTurnos + " turnos";
        }

        int respuesta = vMensaje.confirmar(vAventuras, texto);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            // PASO 6 (segunda sesión): volver a buscar la aventura y borrarla
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            Aventura a = aventuraDAO.buscarAventura(sesion, idAv);
            if (a == null) {
                throw new IllegalArgumentException("La aventura ya no existe");
            }
            aventuraDAO.eliminarAventura(sesion, a);
            tr.commit();
            // PASO 7: refrescar la tabla e informar
            refrescaTablaAventuras();
            vMensaje.Mensaje(vAventuras, "La aventura con id " + idAv + " ha sido eliminada exitosamente", "Resultado operacion", "info");
        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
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

    /**
     * Botón "Modificar": carga los datos de la aventura seleccionada en el
     * formulario (con el código no editable) y lo abre en modo modificación.
     */
    private void modificarAventura() {
        // PASO 1: comprobar que hay una aventura seleccionada; si no, avisar y salir
        int fila = vAventuras.jTableAventuras.getSelectedRow();
        if (fila == -1) {
            vMensaje.Mensaje(vAventuras, "¡No has seleccionado ninguna aventura!", "¡AVISO!", "aviso");
            return;
        }
        // PASO 2: sacar su id de la columna 0
        String idAv = (String) vAventuras.jTableAventuras.getValueAt(fila, 0);

        // PASO 3: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;
        Aventura a = null;
        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            // PASO 4: cargar la aventura de la BD (la tabla solo tiene texto) y confirmar
            a = aventuraDAO.buscarAventura(sesion, idAv);

            tr.commit();
        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
        // Si falla, return: no se abre el formulario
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

        // PASO 5: volcar sus datos al formulario (el id no es editable)
        vCRUDAventura.jTextFieldId.setText(a.getIdAventura());
        vCRUDAventura.jTextFieldNombre.setText(a.getNombre());
        vCRUDAventura.jTextFieldDescripcion.setText(a.getDescripcion());
        vCRUDAventura.jTextFieldDuracion.setText(String.valueOf(a.getDuracion()));
        vCRUDAventura.jTextFieldEdadMinima.setText(String.valueOf(a.getEdadMinima()));
        vCRUDAventura.jTextFieldPrecio.setText(String.valueOf(a.getPrecio()));
        // setSelectedItem con un texto que sí está en el combo ("MEDIA", "KAYAK"...)
        vCRUDAventura.jComboBoxDificultad.setSelectedItem(a.getDificultad());
        vCRUDAventura.jComboBoxTipo.setSelectedItem(a.getTipo());

        // PASO 6: marcar el modo MODIFICACIÓN, para que aceptar sepa que debe actualizar
        esAlta = false;
        vCRUDAventura.setTitle("Modificar Aventura");
        // PASO 7: mostrar el formulario (modal: espera aquí) y al volver refrescar la tabla
        vCRUDAventura.setVisible(true);
        refrescaTablaAventuras();
    }

    /**
     * Botón "Gestión de Turnos": abre la ventana modal de turnos de la aventura
     * seleccionada.
     */
    private void gestionTurnos() {

        // PASO 1: comprobar que hay una aventura seleccionada; si no, avisar y salir
        int fila = vAventuras.jTableAventuras.getSelectedRow();
        if (fila == -1) {
            vMensaje.Mensaje(vAventuras, "¡No has seleccionado ninguna aventura!", "¡AVISO!", "aviso");
            return;
        }

        // PASO 2: sacar su id y su nombre de la tabla (columnas 0 y 1)
        String idAv = (String) vAventuras.jTableAventuras.getValueAt(fila, 0);
        String nombre = (String) vAventuras.jTableAventuras.getValueAt(fila, 1);

        // PASO 3: abrir la ventana de turnos de esa aventura
        // El constructor de ControladorTurno monta y muestra la ventana; no hace falta guardar el objeto
        new ControladorTurno(sessionFactory, idAv, nombre);
    }

    /**
     * Atiende los botones del panel, del filtro y del formulario según su
     * actionCommand.
     *
     * @param e evento con el actionCommand del botón pulsado
     */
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
