/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Guia;
import Modelo.GuiaDAO;
import Modelo.UtilDAO;
import Vista.GestionTablasGuia;
import Vista.VistaCRUDGuia;
import Vista.VistaGestionGuias;
import Vista.VistaMensajes;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.WindowConstants;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 * Controlador del panel de gestión de guías. Muestra la tabla de guías y
 * gestiona el alta, la modificación y la baja mediante un formulario modal,
 * comprobando los campos obligatorios, el email único y la regla R3 (fecha de
 * alta anterior a hoy).
 * <p>
 * El mismo formulario sirve para alta y modificación: el atributo esAlta
 * indica en qué modo se ha abierto.
 *
 * @author Airam
 */
public class ControladorGuia implements ActionListener {

    /** Conexión con la base de datos. */
    private final SessionFactory sessionFactory;
    /** DAO de guías. */
    private final GuiaDAO guiaDAO;
    /** Panel con la tabla de guías (lo crea el ControladorPrincipal). */
    private VistaGestionGuias vGuias;
    /** Vista para mostrar mensajes emergentes. */
    private VistaMensajes vMensaje;
    /** Formulario modal de alta y modificación. */
    private VistaCRUDGuia vCRUDGuia;
    /** true si el formulario se abrió con "Nuevo" (insertar); false si con "Modificar" (actualizar). */
    private boolean esAlta;

    /**
     * Crea el controlador del panel de guías, crea el formulario y registra
     * los oyentes de los botones.
     *
     * @param sessionFactory conexión con la base de datos
     * @param vGuias panel de gestión de guías
     */
    public ControladorGuia(SessionFactory sessionFactory, VistaGestionGuias vGuias) {
        // PASO 1: guardar la conexión y el panel (los crea el ControladorPrincipal) y crear
        // el DAO, el formulario y la vista de mensajes
        this.sessionFactory = sessionFactory;
        this.guiaDAO = new GuiaDAO();
        this.vGuias = vGuias;
        this.vMensaje = new VistaMensajes();
        this.vCRUDGuia = new VistaCRUDGuia();
        // PASO 2: registrar los oyentes y configurar el formulario. La tabla se rellena
        // después, cuando el ControladorPrincipal llama a inicializarVista()
        addListeners();
        configurarDialogoCRUD();
    }
    
    /**
     * Registra este controlador como oyente de los botones del panel y del
     * formulario.
     */
        private void addListeners() {
        vGuias.jButtonNuevoGuia.addActionListener(this);
        vGuias.jButtonBajaGuia.addActionListener(this);
        vGuias.jButtonModificarGuia.addActionListener(this);
        vCRUDGuia.jButtonCancelar.addActionListener(this);
        vCRUDGuia.jButtonAceptar.addActionListener(this);

    }

    /**
     * Pone las columnas de la tabla y la rellena con los guías. La llama el
     * ControladorPrincipal al crear el panel.
     */
    public void inicializarVista() {
        // PASO 1: poner columnas y anchos; PASO 2: cargar los datos
        GestionTablasGuia.dibujarTablaGuias(vGuias);
        refrescaTablaGuias();
    }

    /**
     * Vuelve a leer todos los guías y rellena la tabla. Se llama después de
     * cada alta, modificación o baja.
     */
    private void refrescaTablaGuias() {

        // PASO 1: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;
        try {

            // PASO 2: abrir sesión y transacción
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            // PASO 3: pedir la lista al DAO, vaciar la tabla y rellenarla
            List<Guia> guias = guiaDAO.listaGuias(sesion);
            GestionTablasGuia.vaciarTablaGuias();
            GestionTablasGuia.rellenarTablaGuias(guias);
            // PASO 4: confirmar
            tr.commit();
        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(null, "Error en la petición de guias\n" + e.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }

        }
    }

    /**
     * Configura el formulario: centrado, modal, se destruye al cerrarse y no se
     * redimensiona.
     */
    private void configurarDialogoCRUD() {
        vCRUDGuia.setLocationRelativeTo(null);
        vCRUDGuia.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vCRUDGuia.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        vCRUDGuia.setResizable(false);

    }

    /**
     * Botón "Nuevo": obtiene el código siguiente, deja el formulario vacío y lo
     * abre en modo alta.
     */
    private void nuevoGuia() {

        // PASO 1: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;
        String id = null;
        try {

            // PASO 2: abrir sesión y pedir el id siguiente a la BD (R13)
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            // R13: el código es el siguiente al mayor existente ("G010" -> "G011").
            // En MariaDB los nombres de columna no distinguen mayúsculas ("idGUIA" = "idGuia")
            id = UtilDAO.siguienteId(sesion, "GUIA", "idGUIA", "G", 3);

            // PASO 3: confirmar
            tr.commit();
        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
        // Si falla, return: no se abre el formulario
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vGuias, "Error al generar el ID del guia " + e.getMessage(), "ERROR", "error");
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        // PASO 4: poner el id y dejar el resto del formulario en blanco
        vCRUDGuia.jTextFieldId.setText(id);
        vCRUDGuia.jTextFieldEmail.setText("");
        vCRUDGuia.jTextFieldApellidos.setText("");
        vCRUDGuia.jDateChooserAlta.setDate(null);
        vCRUDGuia.jTextFieldNombre.setText("");
        vCRUDGuia.jTextFieldTelefono.setText("");
        vCRUDGuia.setTitle("Nuevo Guia");
        // PASO 5: marcar el modo ALTA, para que aceptar sepa que debe insertar
        esAlta = true;
        // PASO 6: mostrar el formulario (modal: espera aquí) y al volver refrescar la tabla
        vCRUDGuia.setVisible(true);

        refrescaTablaGuias();

    }

    /**
     * Botón Aceptar del formulario: lee y valida los datos y, según esAlta,
     * inserta o modifica el guía. Si algo falla, muestra el motivo y el
     * formulario sigue abierto para corregirlo.
     */
    private void aceptarGuia() {
        // PASO 1: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;
        try {
            // PASO 2: abrir sesión y transacción: algunas comprobaciones consultan la BD (email)
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            // PASO 3: pasar lo escrito en el formulario a un objeto Guia
            // Se crea el Guia con lo escrito (falla si no hay fecha de alta)
            Guia g = leerFormulario();

            // PASO 4: validar campos obligatorios y longitudes; la primera comprobación que falle
            // lanza la excepción y se salta al catch sin guardar nada
            // Campos obligatorios y longitudes máximas de la tabla GUIA
            // (en GUIA el email y el teléfono también son obligatorios)
            if (g.getNombre().isBlank()) {
                throw new IllegalArgumentException("El nombre es obligatorio");
            }
            if (g.getApellidos().isBlank()) {
                throw new IllegalArgumentException("Los apellidos son obligatorios");
            }
            if (g.getNombre().length() > 50) {
                throw new IllegalArgumentException("El nombre no puede superar 50 caracteres");
            }
            if (g.getApellidos().length() > 100) {
                throw new IllegalArgumentException("Los apelidos no pueden superar 100 caracteres");
            }
            if (g.getTelefono().length() > 15) {
                throw new IllegalArgumentException("El telefono no puede superar 15 caracteres");
            }

            if (g.getEmail().length() > 100) {
                throw new IllegalArgumentException("El email no puede superar 100 caracteres");
            }

            if (g.getEmail().isBlank()) {
                throw new IllegalArgumentException("El email es obligatorio");
            }
            if (g.getTelefono().isBlank()) {
                throw new IllegalArgumentException("El telefono es obligatorio");
            }

            // PASO 5: reglas de negocio: R3 (fecha de alta anterior a hoy) y email único
            // R3: la fecha de alta debe ser anterior a hoy (no se admite la de hoy).
            // La fecha del guía es java.util.Date: se pasa a LocalDate para compararla con hoy
            if (!g.getFechaAlta().toInstant().atZone(ZoneId.systemDefault()).toLocalDate().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("R3: la fecha de alta debe de ser anterior a hoy (no se admite la fecha de hoy ni futura)");
            }

            // Email único: dos guías no pueden tener el mismo email
            if (esAlta) {
                if (g.getEmail() != null && guiaDAO.existeEmail(sesion, g.getEmail())) {
                    throw new IllegalArgumentException("Email ya existente en la BD");
                }
            } else {
                // Al modificar, si el email no ha cambiado no es "repetido": es el suyo.
                // Solo se comprueba si es distinto del que tenía guardado.
                Guia g2 = guiaDAO.buscarGuia(sesion, g.getIdGuia());
                if (g.getEmail() != null && !g.getEmail().equals(g2.getEmail()) && guiaDAO.existeEmail(sesion, g.getEmail())) {
                    throw new IllegalArgumentException("Email ya existente en la BD");

                }
            }

            // PASO 6: según el modo, insertar (persist) o modificar (merge), y confirmar
            if (esAlta) {
                guiaDAO.insertarGuia(sesion, g);
            } else {
                guiaDAO.modificarGuia(sesion, g);
            }
            tr.commit();
            // PASO 7: informar y cerrar el formulario
            if (esAlta) {
                vMensaje.Mensaje(vCRUDGuia, "Guia insertado correctamente", "EXITO", "info");
            } else {
                vMensaje.Mensaje(vCRUDGuia, "Guia modificado correctamente", "EXITO", "info");
            }
            vCRUDGuia.dispose();
        // SI ALGO FALLA: rollback y mensaje SIN cerrar el formulario, para que el usuario corrija
        // SIEMPRE (finally): cerrar la sesión
        } catch (Exception e) {
            // El formulario es el padre del mensaje, para que salga por delante de él
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vCRUDGuia, e.getMessage(), "ERROR", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    /**
     * Crea un Guia con los datos escritos en el formulario (sin espacios en los
     * extremos). Solo comprueba la fecha de alta; el resto de validaciones las
     * hace aceptarGuia().
     *
     * @return el guía con los datos del formulario
     * @throws IllegalArgumentException si no se ha elegido la fecha de alta
     */
    private Guia leerFormulario() {
        // PASO 1: crear el Guia vacío y copiar los campos de texto (trim quita espacios)
        Guia g = new Guia();
        g.setIdGuia(vCRUDGuia.jTextFieldId.getText().trim());
        g.setNombre(vCRUDGuia.jTextFieldNombre.getText().trim());
        g.setApellidos(vCRUDGuia.jTextFieldApellidos.getText().trim());
        g.setTelefono(vCRUDGuia.jTextFieldTelefono.getText().trim());
        g.setEmail(vCRUDGuia.jTextFieldEmail.getText().trim());

        // PASO 2: la fecha es obligatoria: se comprueba y se guarda
        // Fecha: se comprueba el null; en Guia es java.util.Date, así que no hace falta convertirla
        java.util.Date d = vCRUDGuia.jDateChooserAlta.getDate();
        if (d == null) {
            throw new IllegalArgumentException("Falta la fecha de alta");
        }
        g.setFechaAlta(d);

        return g;
    }

    /**
     * Atiende los botones del panel y del formulario según su actionCommand.
     *
     * @param e evento con el actionCommand del botón pulsado
     */
    @Override
    public void actionPerformed(ActionEvent e) {

        switch (e.getActionCommand()) {
            case "NuevoGuia":
                nuevoGuia();
                break;
            case "BajaGuia":
                bajaGuia();
                break;
            case "ModificarGuia":
                modificarGuia();
                break;
            case "AceptarGuia":
                aceptarGuia();
                break;
            case "CancelarGuia":
                vCRUDGuia.dispose();
                break;
            default:
                vMensaje.Mensaje(vGuias, "ERROR, NO SE HA PULSADO BOTON", "ERROR", "error");
                break;
        }

    }

    /**
     * Botón "Baja": elimina el guía seleccionado, previa confirmación. No se
     * permite si el guía tiene turnos asignados.
     */
    private void bajaGuia() {
        // PASO 1: comprobar que hay un guia seleccionado; si no, avisar y salir
        int fila = vGuias.jTableGuias.getSelectedRow();
        if (fila == -1) {
            vMensaje.Mensaje(vGuias, "¡No has seleccionado ningún guia!", "¡AVISO!", "aviso");
            return;
        }
        // PASO 2: sacar el id de la fila y pedir confirmación (si no dice Sí, no se hace nada)
        // Columna 0 = identificador del guía
        String idG = (String) vGuias.jTableGuias.getValueAt(fila, 0);
        int respuesta = vMensaje.confirmar(vGuias, "¿Seguro que quieres dar de baja el guia " + idG + "?");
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

            // PASO 4: buscar el guia EN ESTA SESIÓN y comprobar que se puede borrar (que no tenga turnos asignados)
            Guia g = guiaDAO.buscarGuia(sesion, idG);
            if (g == null) {
                throw new IllegalArgumentException("El guia ya no existe");
            // getTurnos() es @OneToMany (carga perezosa): solo funciona con la sesión abierta
            } else if (!g.getTurnos().isEmpty()) {
                throw new IllegalArgumentException("El guia aún tiene turnos asignados");
            }
            // PASO 5: borrar y confirmar
            guiaDAO.eliminarGuia(sesion, g);
            tr.commit();

            // PASO 6: refrescar la tabla e informar
            refrescaTablaGuias();
            vMensaje.Mensaje(vGuias, "Guia " + idG + " eliminado exitosamente", "Resultado Operacion", "info");
        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vGuias, "Error en la eliminación del guia " + e.getMessage(), "ERROR", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    /**
     * Botón "Modificar": carga los datos del guía seleccionado en el formulario
     * (con el código no editable) y lo abre en modo modificación.
     */
    private void modificarGuia() {
        // PASO 1: comprobar que hay un guia seleccionado; si no, avisar y salir
        int fila = vGuias.jTableGuias.getSelectedRow();
        if (fila == -1) {
            vMensaje.Mensaje(vGuias, "¡No has seleccionado ningún guia!", "¡AVISO!", "aviso");
            return;
        }
        // PASO 2: sacar su id de la columna 0
        String idg = (String) vGuias.jTableGuias.getValueAt(fila, 0);

        // PASO 3: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;
        Guia g = null;
        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            // PASO 4: cargar el guia de la BD (la tabla solo tiene texto) y confirmar
            g = guiaDAO.buscarGuia(sesion, idg);

            tr.commit();
        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
        // Si falla, return: no se abre el formulario
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vGuias, "Error al cargar el guia " + e.getMessage(), "ERROR", "error");
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        // PASO 5: volcar sus datos al formulario (el id no es editable)
        vCRUDGuia.jTextFieldId.setText(g.getIdGuia());
        vCRUDGuia.jTextFieldNombre.setText(g.getNombre());
        vCRUDGuia.jTextFieldApellidos.setText(g.getApellidos());
        vCRUDGuia.jTextFieldTelefono.setText(g.getTelefono());
        vCRUDGuia.jTextFieldEmail.setText(g.getEmail());

        vCRUDGuia.jDateChooserAlta.setDate(g.getFechaAlta());

        // PASO 6: marcar el modo MODIFICACIÓN, para que aceptar sepa que debe actualizar
        esAlta = false;
        vCRUDGuia.setTitle("Modificar Guia");
        // PASO 7: mostrar el formulario (modal: espera aquí) y al volver refrescar la tabla
        vCRUDGuia.setVisible(true);
        refrescaTablaGuias();
    }
}