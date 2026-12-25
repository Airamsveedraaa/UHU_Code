/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import Modelo.Reserva;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

/**
 * Gestion de la JTable de reservas del dialogo VistaGestionReservas
 *
 * @author Airam
 */
public class GestionTablasReservas {

    // Formato con el que se muestra la fecha y hora de la reserva
    private static final DateTimeFormatter FORMATO_FECHA
            = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static DefaultTableModel modeloTablaReservas;

    public static void inicializarTablaReservas(VistaGestionReservas vReservas) {
        modeloTablaReservas = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vReservas.jTableReservas.setModel(modeloTablaReservas);
    }

    public static void dibujarTablaReservas(VistaGestionReservas vReservas) {
        String[] columnasTabla = {"Reserva", "Cliente", "Fecha reserva",
            "Importe", "Estado", "Valoración"};
        modeloTablaReservas.setColumnIdentifiers(columnasTabla);
        vReservas.jTableReservas.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        vReservas.jTableReservas.getTableHeader().setResizingAllowed(false);
        // Solo se puede seleccionar una reserva cada vez
        vReservas.jTableReservas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] anchuras = {60, 200, 120, 70, 90, 70};
        TableColumnModel modeloColumna = vReservas.jTableReservas.getColumnModel();
        for (int i = 0; i < anchuras.length; i++) {
            TableColumn columna = modeloColumna.getColumn(i);
            columna.setMinWidth(anchuras[i]);
            columna.setPreferredWidth(anchuras[i]);
        }
    }

    public static void rellenarTablaReservas(List<Reserva> reservas) {
        Object[] fila = new Object[6];
        for (Reserva r : reservas) {
            fila[0] = r.getIdReserva();
            fila[1] = r.getCliente().getIdCliente() + " - " + r.getCliente().getNombre()
                    + " " + r.getCliente().getApellidos();
            fila[2] = r.getFechaReserva().format(FORMATO_FECHA);
            fila[3] = r.getImporte();
            fila[4] = r.getEstado();
            // La valoracion es opcional: si no tiene, la celda queda vacia
            fila[5] = r.getValoracion() == null ? "" : r.getValoracion();
            modeloTablaReservas.addRow(fila);
        }
    }

    public static void vaciarTablaReservas() {
        while (modeloTablaReservas.getRowCount() > 0) {
            modeloTablaReservas.removeRow(0);
        }
    }
}
