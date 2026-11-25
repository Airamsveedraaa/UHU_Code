/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import Modelo.Guia;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

/**
 *
 * @author Airam
 */
public class GestionTablasGuia {

    // Formato con el que se muestra la fecha de nacimiento en la tabla
    private static final DateTimeFormatter FORMATO_FECHA
            = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final SimpleDateFormat FORMATO_FECHA_GUIA
            = new SimpleDateFormat("dd/MM/yyyy");

    private static DefaultTableModel modeloTablaGuias;

    public static void inicializarTablaGuias(VistaGestionGuias vGuias) {
        modeloTablaGuias = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vGuias.jTableGuias.setModel(modeloTablaGuias);
    }

    public static void dibujarTablaGuias(VistaGestionGuias vGuias) {
        String[] columnasTabla = {"Guia", "Nombre", "Apellidos", "Teléfono",
            "Email", "Fecha de Alta"};
        modeloTablaGuias.setColumnIdentifiers(columnasTabla);
        // Sirve para ajustar el ancho de las columnas al JTable cuando el
        // tamaño es algo menor
        vGuias.jTableGuias.setAutoResizeMode(
                JTable.AUTO_RESIZE_ALL_COLUMNS);
        // Evita el redimensionamiento manual de las columnas
        vGuias.jTableGuias.getTableHeader().setResizingAllowed(false);
        // Sólo se puede seleccionar un guia cada vez
        vGuias.jTableGuias.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);
        int[] anchuras = {60, 110, 170, 100, 230, 130};
        // Se obtiene el modelo de columnas del JTable
        TableColumnModel modeloColumna
                = vGuias.jTableGuias.getColumnModel();
        for (int i = 0; i < anchuras.length; i++) {
            // Se recupera la columna en la posición i
            TableColumn columna = modeloColumna.getColumn(i);
            int ancho = anchuras[i];
            // Ancho mínimo: la columna nunca será menor
            columna.setMinWidth(ancho);
            // Ancho preferido: el que intentará mantener la tabla
            columna.setPreferredWidth(ancho);
        }

    }

    public static void rellenarTablaGuias(List<Guia> guias) {
        Object[] fila = new Object[6];
        for (Guia g : guias) {
            fila[0] = g.getIdGuia();
            fila[1] = g.getNombre();
            fila[2] = g.getApellidos();
            fila[3] = g.getTelefono();
            fila[4] = g.getEmail();
            fila[5] = (g.getFechaAlta() == null) ? null
                    : FORMATO_FECHA_GUIA.format(g.getFechaAlta());
            modeloTablaGuias.addRow(fila);
        }
    }

    public static void vaciarTablaGuias() {
        while (modeloTablaGuias.getRowCount() > 0) {
            modeloTablaGuias.removeRow(0);
        }
    }
}
