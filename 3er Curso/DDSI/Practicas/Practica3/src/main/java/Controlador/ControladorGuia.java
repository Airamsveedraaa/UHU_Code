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
 *
 * @author Airam
 */
public class ControladorGuia implements ActionListener {

    private final SessionFactory sessionFactory;
    private final GuiaDAO guiaDAO;
    private VistaGestionGuias vGuias;
    private VistaMensajes vMensaje;
    private VistaCRUDGuia vCRUDGuia;
    private boolean esAlta;

    public ControladorGuia(SessionFactory sessionFactory, VistaGestionGuias vGuias) {
        this.sessionFactory = sessionFactory;
        this.guiaDAO = new GuiaDAO();
        this.vGuias = vGuias;
        this.vMensaje = new VistaMensajes();
        this.vCRUDGuia = new VistaCRUDGuia();
        addListeners();
        configurarDialogoCRUD();
    }
    
        private void addListeners() {
        vGuias.jButtonNuevoGuia.addActionListener(this);
        vGuias.jButtonBajaGuia.addActionListener(this);
        vGuias.jButtonModificarGuia.addActionListener(this);
        vCRUDGuia.jButtonCancelar.addActionListener(this);
        vCRUDGuia.jButtonAceptar.addActionListener(this);

    }

    public void inicializarVista() {
        GestionTablasGuia.dibujarTablaGuias(vGuias);
        refrescaTablaGuias();
    }

    private void refrescaTablaGuias() {

        Session sesion = null;
        Transaction tr = null;
        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            List<Guia> guias = guiaDAO.listaGuias(sesion);
            GestionTablasGuia.vaciarTablaGuias();
            GestionTablasGuia.rellenarTablaGuias(guias);
            tr.commit();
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

    private void configurarDialogoCRUD() {
        vCRUDGuia.setLocationRelativeTo(null);
        vCRUDGuia.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vCRUDGuia.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        vCRUDGuia.setResizable(false);

    }

    private void nuevoGuia() {

        Session sesion = null;
        Transaction tr = null;
        String id = null;
        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            id = UtilDAO.siguienteId(sesion, "GUIA", "idGUIA", "G", 3);

            tr.commit();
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

        vCRUDGuia.jTextFieldId.setText(id);
        vCRUDGuia.jTextFieldEmail.setText("");
        vCRUDGuia.jTextFieldApellidos.setText("");
        vCRUDGuia.jDateChooserAlta.setDate(null);
        vCRUDGuia.jTextFieldNombre.setText("");
        vCRUDGuia.jTextFieldTelefono.setText("");
        vCRUDGuia.setTitle("Nuevo Guia");
        esAlta = true;
        vCRUDGuia.setVisible(true);

        refrescaTablaGuias();

    }

    private void aceptarGuia() {
        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            //Cliente g = leerFormulario();
            Guia g = leerFormulario();
            //validaciones
            //Comprobaciones R1 y R2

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

            if (!g.getFechaAlta().toInstant().atZone(ZoneId.systemDefault()).toLocalDate().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Fecha de alta no valida");
            }

            //email unico y existente
            if (esAlta) {
                if (g.getEmail() != null && guiaDAO.existeEmail(sesion, g.getEmail())) {
                    throw new IllegalArgumentException("Email ya existente en la BD");
                }
            } else {
                Guia g2 = guiaDAO.buscarGuia(sesion, g.getIdGuia());
                if (g.getEmail() != null && !g.getEmail().equals(g2.getEmail()) && guiaDAO.existeEmail(sesion, g.getEmail())) {
                    throw new IllegalArgumentException("Email ya existente en la BD");

                }
            }

            //insertar + commit
            if (esAlta) {
                guiaDAO.insertarGuia(sesion, g);
            } else {
                guiaDAO.modificarGuia(sesion, g);
            }
            tr.commit();
            if (esAlta) {
                vMensaje.Mensaje(vCRUDGuia, "Guia insertado correctamente", "EXITO", "info");
            } else {
                vMensaje.Mensaje(vCRUDGuia, "Guia modificado correctamente", "EXITO", "info");
            }
            vCRUDGuia.dispose();
            //mensaje de éxito + vCRUDCliente.dispose();
        } catch (Exception e) {
            // rollback + mensaje de error (SIN dispose → el diálogo sigue abierto)
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vMensaje.Mensaje(vCRUDGuia, e.getMessage(), "ERROR", "error");
        } finally {
            // cerrar sesión
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    private Guia leerFormulario() {
        Guia g = new Guia();
        g.setIdGuia(vCRUDGuia.jTextFieldId.getText().trim());
        g.setNombre(vCRUDGuia.jTextFieldNombre.getText().trim());
        g.setApellidos(vCRUDGuia.jTextFieldApellidos.getText().trim());
        g.setTelefono(vCRUDGuia.jTextFieldTelefono.getText().trim());
        g.setEmail(vCRUDGuia.jTextFieldEmail.getText().trim());

        java.util.Date d = vCRUDGuia.jDateChooserAlta.getDate();
        if (d == null) {
            throw new IllegalArgumentException("Falta la fecha de alta");
        }
        g.setFechaAlta(d);

        return g;
    }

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

    private void bajaGuia() {
        int fila = vGuias.jTableGuias.getSelectedRow();
        if (fila == -1) {
            vMensaje.Mensaje(vGuias, "¡No has seleccionado ningún guia!", "¡AVISO!", "aviso");
            return;
        }
        String idG = (String) vGuias.jTableGuias.getValueAt(fila, 0);
        int respuesta = vMensaje.confirmar(vGuias, "¿Seguro que quieres dar de baja el guia " + idG + "?");
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        Session sesion = null;
        Transaction tr = null;

        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            Guia g = guiaDAO.buscarGuia(sesion, idG);
            if (g == null) {
                throw new IllegalArgumentException("El guia ya no existe");
            } else if (!g.getTurnos().isEmpty()) {
                throw new IllegalArgumentException("El guia aún tiene turnos asignados");
            }
            guiaDAO.eliminarGuia(sesion, g);
            tr.commit();

            refrescaTablaGuias();
            vMensaje.Mensaje(vGuias, "Guia " + idG + " eliminado exitosamente", "Resultado Operacion", "info");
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

    private void modificarGuia() {
        int fila = vGuias.jTableGuias.getSelectedRow();
        if (fila == -1) {
            vMensaje.Mensaje(vGuias, "¡No has seleccionado ningún guia!", "¡AVISO!", "aviso");
            return;
        }
        String idg = (String) vGuias.jTableGuias.getValueAt(fila, 0);
        int respuesta = vMensaje.confirmar(vGuias, "¿Seguro que quieres modificar el guia " + idg + "?");
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        Session sesion = null;
        Transaction tr = null;
        Guia g = null;
        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            g = guiaDAO.buscarGuia(sesion, idg);

            tr.commit();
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

        vCRUDGuia.jTextFieldId.setText(g.getIdGuia());
        vCRUDGuia.jTextFieldNombre.setText(g.getNombre());
        vCRUDGuia.jTextFieldApellidos.setText(g.getApellidos());
        vCRUDGuia.jTextFieldTelefono.setText(g.getTelefono());
        vCRUDGuia.jTextFieldEmail.setText(g.getEmail());

        vCRUDGuia.jDateChooserAlta.setDate(g.getFechaAlta());

        esAlta = false;
        vCRUDGuia.setTitle("Modificar Guia");
        vCRUDGuia.setVisible(true);
        refrescaTablaGuias();
    }
}

/*private void modificarTlf() {

        Session sesion = null;
        Transaction tr = null;

        try {

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            String email, tlf = "";
            System.out.println("Email del guia a buscar: ");
            email = sc.nextLine();
            System.out.println("Nuevo telefono: ");
            tlf = sc.nextLine();

            if (!guiaDAO.existeEmail(sesion, email)) {
                throw new IllegalArgumentException("Email no existente en la BD");
            }

            Guia g = guiaDAO.buscarPorEmail(sesion, email);
            guiaDAO.actualizarTlf(g, tlf);

            tr.commit();
            System.out.println("Telefono modificado correctamente");

        } catch (IllegalArgumentException e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            System.out.println("Datos no validos " + e.getMessage());

        } catch (HibernateException e) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            System.out.println("Error inesperado: " + e.getMessage());

        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }*/
