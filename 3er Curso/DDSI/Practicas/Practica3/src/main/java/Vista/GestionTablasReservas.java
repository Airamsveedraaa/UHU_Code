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
 * Clase auxiliar de la vista que gestiona la JTable de reservas de la ventana de gestión de reservas:
 * la prepara, le pone las columnas y la rellena o vacía con los datos que le
 * pasa el controlador.
 * <p>
 * Todos los métodos son estáticos y guardan el modelo de la tabla en un
 * atributo, así el controlador puede vaciarla y rellenarla sin tener que
 * pasarlo cada vez. No accede a la base de datos (eso es cosa de los DAO).
 *
 * @author Airam
 */
public class GestionTablasReservas {

    /**
     * Constructor privado: la clase solo tiene métodos estáticos y no se
     * instancia.
     */
    private GestionTablasReservas() {
    }

    /** Formato con el que se muestra la fecha y hora de la reserva. */
    private static final DateTimeFormatter FORMATO_FECHA
            = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Modelo de datos de la tabla: la JTable solo dibuja; las filas están en este modelo. */
    private static DefaultTableModel modeloTablaReservas;

    /**
     * Crea el modelo de la tabla con las celdas NO editables y se lo asigna a
     * la JTable de la vista. Se llama una sola vez, al crear la vista.
     *
     * @param vReservas vista que contiene la JTable de reservas
     */
    public static void inicializarTablaReservas(VistaGestionReservas vReservas) {
        // Clase anónima que hereda de DefaultTableModel y sobrescribe isCellEditable
        // para que devuelva siempre false: así el usuario no puede editar las celdas
        modeloTablaReservas = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vReservas.jTableReservas.setModel(modeloTablaReservas);
    }

    /**
     * Pone las cabeceras de las columnas, sus anchos y el modo de selección
     * (una sola fila cada vez).
     *
     * @param vReservas vista que contiene la JTable de reservas
     */
    public static void dibujarTablaReservas(VistaGestionReservas vReservas) {
        String[] columnasTabla = {"Reserva", "Cliente", "Fecha reserva",
            "Importe", "Estado", "Valoración"};
        // setColumnIdentifiers crea las columnas del modelo con esos títulos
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

    /**
     * Añade a la tabla una fila por cada elemento de la lista, en el mismo
     * orden de las columnas. No vacía la tabla antes: si hace falta, el
     * controlador llama primero a vaciarTablaReservas().
     *
     * @param reservas lista de reservas que se muestran
     */
    public static void rellenarTablaReservas(List<Reserva> reservas) {
        Object[] fila = new Object[6];
        for (Reserva r : reservas) {
            fila[0] = r.getIdReserva();
            // El cliente se muestra como "CL001 - Nombre Apellidos"
            fila[1] = r.getCliente().getIdCliente() + " - " + r.getCliente().getNombre()
                    + " " + r.getCliente().getApellidos();
            fila[2] = r.getFechaReserva().format(FORMATO_FECHA);
            fila[3] = r.getImporte();
            fila[4] = r.getEstado();
            // La valoracion es opcional: si no tiene, la celda queda vacia
            fila[5] = r.getValoracion() == null ? "" : r.getValoracion();
            // addRow copia los valores del array, por eso se puede reutilizar "fila" en cada vuelta
            modeloTablaReservas.addRow(fila);
        }
    }

    /**
     * Elimina todas las filas de la tabla (las columnas se mantienen).
     */
    public static void vaciarTablaReservas() {
        // Se borra siempre la primera fila hasta que no quede ninguna
        while (modeloTablaReservas.getRowCount() > 0) {
            modeloTablaReservas.removeRow(0);
        }
    }
}
