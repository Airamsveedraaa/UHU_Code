/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import Modelo.Cliente;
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
public class GestionTablasCliente {

    // Formato con el que se muestra la fecha de nacimiento en la tabla
    private static final DateTimeFormatter FORMATO_FECHA
            = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static DefaultTableModel modeloTablaClientes;

    public static void inicializarTablaClientes(VistaGestionClientes vClientes) {
        modeloTablaClientes = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vClientes.jTableClientes.setModel(modeloTablaClientes);
    }

    public static void dibujarTablaClientes(VistaGestionClientes vClientes) {
        String[] columnasTabla = {"Cliente", "Nombre", "Apellidos", "Teléfono",
            "Fecha de Nacimiento", "Email", "Idioma", "Categoría"};
        modeloTablaClientes.setColumnIdentifiers(columnasTabla);
        // Sirve para ajustar el ancho de las columnas al JTable cuando el
        // tamaño es algo menor
        vClientes.jTableClientes.setAutoResizeMode(
                JTable.AUTO_RESIZE_ALL_COLUMNS);
        // Evita el redimensionamiento manual de las columnas
        vClientes.jTableClientes.getTableHeader().setResizingAllowed(false);
        // Sólo se puede seleccionar un cliente cada vez
        vClientes.jTableClientes.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);
        int[] anchuras = {60, 110, 170, 100, 130, 230, 60, 100};
        // Se obtiene el modelo de columnas del JTable
        TableColumnModel modeloColumna
                = vClientes.jTableClientes.getColumnModel();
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

    public static void rellenarTablaClientes(List<Cliente> clientes) {
        Object[] fila = new Object[8];
        for (Cliente c : clientes) {
            fila[0] = c.getIdCliente();
            fila[1] = c.getNombre();
            fila[2] = c.getApellidos();
            fila[3] = c.getTelefono();
            fila[4] = (c.getFechaNacimiento() == null) ? null
                    : c.getFechaNacimiento().format(FORMATO_FECHA);
            fila[5] = c.getEmail();
            fila[6] = c.getIdiomaPreferido();
            fila[7] = c.getCategoria();
            modeloTablaClientes.addRow(fila);
        }
    }

    public static void vaciarTablaClientes() {
        while (modeloTablaClientes.getRowCount() > 0) {
            modeloTablaClientes.removeRow(0);
        }
    }
}
