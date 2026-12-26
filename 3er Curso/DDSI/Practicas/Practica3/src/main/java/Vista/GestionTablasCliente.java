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
 * Clase auxiliar de la vista que gestiona la JTable de clientes de el panel de gestión de clientes:
 * la prepara, le pone las columnas y la rellena o vacía con los datos que le
 * pasa el controlador.
 * <p>
 * Todos los métodos son estáticos y guardan el modelo de la tabla en un
 * atributo, así el controlador puede vaciarla y rellenarla sin tener que
 * pasarlo cada vez. No accede a la base de datos (eso es cosa de los DAO).
 *
 * @author Airam
 */
public class GestionTablasCliente {

    /**
     * Constructor privado: la clase solo tiene métodos estáticos y no se
     * instancia.
     */
    private GestionTablasCliente() {
    }

    /** Formato con el que se muestra la fecha de nacimiento en la tabla. */
    private static final DateTimeFormatter FORMATO_FECHA
            = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Modelo de datos de la tabla: la JTable solo dibuja; las filas están en este modelo. */
    private static DefaultTableModel modeloTablaClientes;

    /**
     * Crea el modelo de la tabla con las celdas NO editables y se lo asigna a
     * la JTable de la vista. Se llama una sola vez, al crear la vista.
     *
     * @param vClientes vista que contiene la JTable de clientes
     */
    public static void inicializarTablaClientes(VistaGestionClientes vClientes) {
        // Clase anónima que hereda de DefaultTableModel y sobrescribe isCellEditable
        // para que devuelva siempre false: así el usuario no puede editar las celdas
        modeloTablaClientes = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vClientes.jTableClientes.setModel(modeloTablaClientes);
    }

    /**
     * Pone las cabeceras de las columnas, sus anchos y el modo de selección
     * (una sola fila cada vez).
     *
     * @param vClientes vista que contiene la JTable de clientes
     */
    public static void dibujarTablaClientes(VistaGestionClientes vClientes) {
        String[] columnasTabla = {"Cliente", "Nombre", "Apellidos", "Teléfono",
            "Fecha de Nacimiento", "Email", "Idioma", "Categoría"};
        // setColumnIdentifiers crea las columnas del modelo con esos títulos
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

    /**
     * Añade a la tabla una fila por cada elemento de la lista, en el mismo
     * orden de las columnas. No vacía la tabla antes: si hace falta, el
     * controlador llama primero a vaciarTablaClientes().
     *
     * @param clientes lista de clientes que se muestran
     */
    public static void rellenarTablaClientes(List<Cliente> clientes) {
        Object[] fila = new Object[8];
        for (Cliente c : clientes) {
            fila[0] = c.getIdCliente();
            fila[1] = c.getNombre();
            fila[2] = c.getApellidos();
            fila[3] = c.getTelefono();
            // Operador ternario: si no hay fecha la celda queda vacía; si la hay, se formatea dd/MM/yyyy
            fila[4] = (c.getFechaNacimiento() == null) ? null
                    : c.getFechaNacimiento().format(FORMATO_FECHA);
            fila[5] = c.getEmail();
            fila[6] = c.getIdiomaPreferido();
            fila[7] = c.getCategoria();
            // addRow copia los valores del array, por eso se puede reutilizar "fila" en cada vuelta
            modeloTablaClientes.addRow(fila);
        }
    }

    /**
     * Elimina todas las filas de la tabla (las columnas se mantienen).
     */
    public static void vaciarTablaClientes() {
        // Se borra siempre la primera fila hasta que no quede ninguna
        while (modeloTablaClientes.getRowCount() > 0) {
            modeloTablaClientes.removeRow(0);
        }
    }
}
