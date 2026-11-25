/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import Modelo.Aventura;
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
public class GestionTablasAventuras {

    private static DefaultTableModel modeloTablaAventuras;

    public static void inicializarTablaAventuras(VistaGestionAventuras vAventuras) {
        modeloTablaAventuras = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vAventuras.jTableAventuras.setModel(modeloTablaAventuras);
    }

    public static void dibujarTablaAventuras(VistaGestionAventuras vAventuras) {
        String[] columnasTabla = {"Aventura", "Nombre", "Descripcion", "Tipo",
            "Dificultad", "Duracion", "Precio", "Edad Minima"};
        modeloTablaAventuras.setColumnIdentifiers(columnasTabla);
        // Sirve para ajustar el ancho de las columnas al JTable cuando el
        // tamaño es algo menor
        vAventuras.jTableAventuras.setAutoResizeMode(
                JTable.AUTO_RESIZE_ALL_COLUMNS);
        // Evita el redimensionamiento manual de las columnas
        vAventuras.jTableAventuras.getTableHeader().setResizingAllowed(false);
        // Sólo se puede seleccionar un cliente cada vez
        vAventuras.jTableAventuras.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);
        int[] anchuras = {60, 110, 230, 70, 70, 130, 130, 130};
        // Se obtiene el modelo de columnas del JTable
        TableColumnModel modeloColumna
                = vAventuras.jTableAventuras.getColumnModel();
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

    public static void rellenarTablaAventuras(List<Aventura> aventuras) {
        Object[] fila = new Object[8];
        for (Aventura a : aventuras) {
            fila[0] = a.getIdAventura();
            fila[1] = a.getNombre();
            fila[2] = a.getDescripcion();
            fila[3] = a.getTipo();
            fila[4] = a.getDificultad();
            fila[5] = a.getDuracion();
            fila[6] = a.getPrecio();
            fila[7] = a.getEdadMinima();
            modeloTablaAventuras.addRow(fila);
        }
    }

    public static void vaciarTablaAventuras() {
        while (modeloTablaAventuras.getRowCount() > 0) {
            modeloTablaAventuras.removeRow(0);
        }
    }
}
