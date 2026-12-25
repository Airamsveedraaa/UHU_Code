/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import Modelo.Turno;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

/**
 * Gestion de la JTable de turnos del dialogo VistaGestionTurnos
 *
 * @author Airam
 */
public class GestionTablasTurnos {

    // Formatos con los que se muestran la fecha y la hora del turno
    private static final DateTimeFormatter FORMATO_FECHA
            = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_HORA
            = DateTimeFormatter.ofPattern("HH:mm");

    private static DefaultTableModel modeloTablaTurnos;

    public static void inicializarTablaTurnos(VistaGestionTurnos vTurnos) {
        modeloTablaTurnos = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vTurnos.jTableTurnos.setModel(modeloTablaTurnos);
    }

    public static void dibujarTablaTurnos(VistaGestionTurnos vTurnos) {
        String[] columnasTabla = {"Turno", "Fecha", "Hora", "Guía", "Capacidad"};
        modeloTablaTurnos.setColumnIdentifiers(columnasTabla);
        vTurnos.jTableTurnos.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        vTurnos.jTableTurnos.getTableHeader().setResizingAllowed(false);
        // Solo se puede seleccionar un turno cada vez
        vTurnos.jTableTurnos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] anchuras = {60, 90, 60, 200, 80};
        TableColumnModel modeloColumna = vTurnos.jTableTurnos.getColumnModel();
        for (int i = 0; i < anchuras.length; i++) {
            TableColumn columna = modeloColumna.getColumn(i);
            columna.setMinWidth(anchuras[i]);
            columna.setPreferredWidth(anchuras[i]);
        }
    }

    public static void rellenarTablaTurnos(List<Turno> turnos) {
        Object[] fila = new Object[5];
        for (Turno t : turnos) {
            fila[0] = t.getIdTurno();
            fila[1] = t.getFechaHora().format(FORMATO_FECHA);
            fila[2] = t.getFechaHora().format(FORMATO_HORA);
            fila[3] = t.getGuia().getIdGuia() + " - " + t.getGuia().getNombre()
                    + " " + t.getGuia().getApellidos();
            fila[4] = t.getCapacidad();
            modeloTablaTurnos.addRow(fila);
        }
    }

    public static void vaciarTablaTurnos() {
        while (modeloTablaTurnos.getRowCount() > 0) {
            modeloTablaTurnos.removeRow(0);
        }
    }
}
