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
 *
 * @author Airam
 */
public class ControladorEstadisticas implements ActionListener {

    private final SessionFactory sessionFactory;
    private final AventuraDAO aventuraDAO;
    private final TurnoDAO turnoDAO;
    private final ReservaDAO reservaDAO;
    private final VistaEstadisticas vEstadisticas;
    private final VistaMensajes vMensaje;

    public ControladorEstadisticas(SessionFactory sesion) {
        this.sessionFactory = sesion;
        this.aventuraDAO = new AventuraDAO();
        this.turnoDAO = new TurnoDAO();
        this.reservaDAO = new ReservaDAO();
        this.vEstadisticas = new VistaEstadisticas();
        this.vMensaje = new VistaMensajes();
        vEstadisticas.setTitle("Estadisticas de ocupacion");
        addListeners();
        configurarDialogo();
        cargarAventuras();
        vEstadisticas.setVisible(true);
    }

    private void addListeners() {
        vEstadisticas.jButtonVolver.addActionListener(this);
        vEstadisticas.jComboBoxAventura.setActionCommand("CambioAventura");
        vEstadisticas.jComboBoxAventura.addActionListener(this);
    }

    private void configurarDialogo() {
        vEstadisticas.setLocationRelativeTo(null);
        vEstadisticas.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vEstadisticas.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        vEstadisticas.setResizable(false);
    }

    private void cargarAventuras() {
        Session sesion = null;
        Transaction tr = null;

        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            vEstadisticas.jComboBoxAventura.removeAllItems();
            for (Aventura a : aventuraDAO.listaAventuras(sesion)) {
                vEstadisticas.jComboBoxAventura.addItem(a.getIdAventura() + " - " + a.getNombre());
            }
            tr.commit();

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

    private void mostrarEstadisticas() {
        String textoAv = (String) vEstadisticas.jComboBoxAventura.getSelectedItem();
        if (textoAv == null) {
            return;
        }
        String idAv = textoAv.split(" - ")[0];
        Session sesion = null;
        Transaction tr = null;

        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            long turnos = turnoDAO.contarTurnos(sesion, idAv);
            long plazas = turnoDAO.plazasOfertadas(sesion, idAv);
            long confirmadas = reservaDAO.contarConfirmadas(sesion, idAv);
            tr.commit();

            double porcentaje = 0;
            if (plazas > 0) {
                porcentaje = confirmadas * 100.0 / plazas;
            }
            String textoPct = String.format("%.2f %%", porcentaje);

            vEstadisticas.jLabelValorTurnos.setText(String.valueOf(turnos));
            vEstadisticas.jLabelValorPlazas.setText(String.valueOf(plazas));
            vEstadisticas.jLabelValorConfirmadas.setText(String.valueOf(confirmadas));
            vEstadisticas.jLabelValorPorcentaje.setText(textoPct);
            vEstadisticas.jProgressBarOcupacion.setValue((int) Math.round(porcentaje));
            vEstadisticas.jProgressBarOcupacion.setString(textoPct);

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
