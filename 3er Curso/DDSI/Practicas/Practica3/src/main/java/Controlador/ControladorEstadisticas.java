/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Aventura;
import Modelo.AventuraDAO;
import Modelo.ReservaDAO;
import Modelo.TurnoDAO;
import Vista.VistaEstadisticas;
import Vista.VistaMensajes;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.WindowConstants;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 * Controlador de la ventana modal de estadísticas de ocupación (menú
 * Utilidades). Al elegir una aventura en el desplegable muestra sus turnos
 * programados, plazas ofertadas, reservas confirmadas y porcentaje de
 * ocupación, también en un JProgressBar.
 * <p>
 * Se crea un controlador nuevo cada vez que se abre la ventana: el constructor
 * la prepara y la muestra.
 *
 * @author Airam
 */
public class ControladorEstadisticas implements ActionListener {

    /** Conexión con la base de datos. */
    private final SessionFactory sessionFactory;
    /** DAO para cargar las aventuras en el desplegable. */
    private final AventuraDAO aventuraDAO;
    /** DAO para contar turnos y sumar plazas. */
    private final TurnoDAO turnoDAO;
    /** DAO para contar las reservas confirmadas. */
    private final ReservaDAO reservaDAO;
    /** Ventana de estadísticas. */
    private final VistaEstadisticas vEstadisticas;
    /** Vista para mostrar mensajes emergentes. */
    private final VistaMensajes vMensaje;

    /**
     * Crea la ventana, registra los oyentes, carga las aventuras y la muestra.
     * Como la ventana es modal, setVisible(true) bloquea hasta que se cierra;
     * por eso es la última instrucción.
     *
     * @param sesion conexión con la base de datos
     */
    public ControladorEstadisticas(SessionFactory sesion) {
        // PASO 1: guardar la conexión y crear los DAO y las vistas
        this.sessionFactory = sesion;
        this.aventuraDAO = new AventuraDAO();
        this.turnoDAO = new TurnoDAO();
        this.reservaDAO = new ReservaDAO();
        this.vEstadisticas = new VistaEstadisticas();
        this.vMensaje = new VistaMensajes();
        // PASO 2: título, oyentes y configuración de la ventana; los oyentes ANTES de cargar
        // las aventuras, para que al cargarlas se calculen ya las estadísticas de la primera
        vEstadisticas.setTitle("Estadisticas de ocupacion");
        addListeners();
        configurarDialogo();
        // PASO 3: cargar las aventuras y mostrar la ventana (lo último: es modal)
        // Al cargar las aventuras se selecciona la primera sola y se disparan sus estadísticas
        cargarAventuras();
        vEstadisticas.setVisible(true);
    }

    /**
     * Registra este controlador como oyente del botón Volver y del desplegable.
     */
    private void addListeners() {
        vEstadisticas.jButtonVolver.addActionListener(this);
        // Un JComboBox lanza un ActionEvent cada vez que cambia la selección. Su actionCommand
        // por defecto es "comboBoxChanged"; se le da un nombre propio para distinguirlo en el switch
        vEstadisticas.jComboBoxAventura.setActionCommand("CambioAventura");
        vEstadisticas.jComboBoxAventura.addActionListener(this);
    }

    /**
     * Configura la ventana: centrada, modal (bloquea el resto de la
     * aplicación hasta cerrarla), se destruye al cerrarse y no se redimensiona.
     */
    private void configurarDialogo() {
        vEstadisticas.setLocationRelativeTo(null);
        vEstadisticas.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vEstadisticas.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        vEstadisticas.setResizable(false);
    }

    /**
     * Rellena el desplegable con todas las aventuras, con el formato
     * "AV001 - Nombre".
     */
    private void cargarAventuras() {
        // PASO 1: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;

        try {

            // PASO 2: abrir sesión y transacción
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            // PASO 3: vaciar el combo y añadir una línea "id - nombre" por aventura
            vEstadisticas.jComboBoxAventura.removeAllItems();
            for (Aventura a : aventuraDAO.listaAventuras(sesion)) {
                vEstadisticas.jComboBoxAventura.addItem(a.getIdAventura() + " - " + a.getNombre());
            }
            // PASO 4: confirmar
            tr.commit();

        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vEstadisticas, "Error " + e.getMessage(), "ERROR", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    /**
     * Calcula y muestra los cuatro indicadores de la aventura seleccionada. El
     * porcentaje es confirmadas / plazas * 100, y 0 si no hay plazas.
     */
    private void mostrarEstadisticas() {
        // PASO 1: leer la aventura elegida; si el combo está vacío, salir
        String textoAv = (String) vEstadisticas.jComboBoxAventura.getSelectedItem();
        // removeAllItems() también dispara el evento con el combo vacío (null): en ese caso no se hace nada
        if (textoAv == null) {
            return;
        }
        // PASO 2: sacar el id del texto del combo
        // "AV001 - Nombre" -> split(" - ") -> ["AV001", "Nombre"] -> se queda el id
        String idAv = textoAv.split(" - ")[0];
        // PASO 3: variables de sesión y transacción a null FUERA del try, porque el catch
        // y el finally también las usan (si se declararan dentro del try no existirían allí)
        Session sesion = null;
        Transaction tr = null;

        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            // PASO 4: pedir los tres números a la BD con consultas HQL (contar y sumar en la BD es
            // más eficiente que traer todos los turnos y recorrerlos) y confirmar
            long turnos = turnoDAO.contarTurnos(sesion, idAv);
            long plazas = turnoDAO.plazasOfertadas(sesion, idAv);
            long confirmadas = reservaDAO.contarConfirmadas(sesion, idAv);
            tr.commit();

            // PASO 5: calcular el porcentaje con decimales, evitando dividir entre 0
            // Sin plazas (aventura sin turnos) el porcentaje es 0: así no se divide entre 0 (daría NaN)
            double porcentaje = 0;
            if (plazas > 0) {
                // 100.0 hace que la operación sea decimal (200.0 / 42 = 4,76). Con enteros se perderían
                // los decimales (2 * 100 / 42 = 4) o daría 0 si se divide primero (2 / 42 * 100 = 0)
                porcentaje = confirmadas * 100.0 / plazas;
            }
            // %.2f = número con 2 decimales; %% = el símbolo % literal -> "4,76 %"
            String textoPct = String.format("%.2f %%", porcentaje);

            // PASO 6: escribir los cuatro indicadores y actualizar la barra
            vEstadisticas.jLabelValorTurnos.setText(String.valueOf(turnos));
            vEstadisticas.jLabelValorPlazas.setText(String.valueOf(plazas));
            vEstadisticas.jLabelValorConfirmadas.setText(String.valueOf(confirmadas));
            vEstadisticas.jLabelValorPorcentaje.setText(textoPct);
            // La barra solo admite enteros (0-100): se redondea, y encima se escribe el texto exacto
            vEstadisticas.jProgressBarOcupacion.setValue((int) Math.round(porcentaje));
            vEstadisticas.jProgressBarOcupacion.setString(textoPct);

        // SI ALGO FALLA: rollback (deshace todo lo de esta transacción) y mensaje.
        // SIEMPRE (finally): cerrar la sesión, haya ido bien o mal, para no dejar conexiones abiertas
        } catch (Exception e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vEstadisticas, "Error " + e.getMessage(), "ERROR", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    /**
     * Atiende los eventos de la ventana según su actionCommand: el cambio de
     * aventura recalcula las estadísticas y Volver cierra la ventana.
     *
     * @param e evento con el actionCommand del componente
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "CambioAventura":
                mostrarEstadisticas();
                break;
            case "VolverEstadisticas":
                vEstadisticas.dispose();
                break;
            default:
                vMensaje.Mensaje(vEstadisticas, "¡No has pulsado ningun boton!", "ERROR", "error");
                break;
        }
    }

}
