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
 * Clase auxiliar de la vista que gestiona la JTable de guías de el panel de gestión de guías:
 * la prepara, le pone las columnas y la rellena o vacía con los datos que le
 * pasa el controlador.
 * <p>
 * Todos los métodos son estáticos y guardan el modelo de la tabla en un
 * atributo, así el controlador puede vaciarla y rellenarla sin tener que
 * pasarlo cada vez. No accede a la base de datos (eso es cosa de los DAO).
 *
 * @author Airam
 */
public class GestionTablasGuia {

    /**
     * Constructor privado: la clase solo tiene métodos estáticos y no se
     * instancia.
     */
    private GestionTablasGuia() {
    }

    /** Formato dd/MM/yyyy para fechas LocalDate (no se usa: la fecha de alta del guía es java.util.Date). */
    private static final DateTimeFormatter FORMATO_FECHA
            = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    /** Formato con el que se muestra la fecha de alta (java.util.Date) en la tabla. */
    private static final SimpleDateFormat FORMATO_FECHA_GUIA
            = new SimpleDateFormat("dd/MM/yyyy");

    /** Modelo de datos de la tabla: la JTable solo dibuja; las filas están en este modelo. */
    private static DefaultTableModel modeloTablaGuias;

    /**
     * Crea el modelo de la tabla con las celdas NO editables y se lo asigna a
     * la JTable de la vista. Se llama una sola vez, al crear la vista.
     *
     * @param vGuias vista que contiene la JTable de guías
     */
    public static void inicializarTablaGuias(VistaGestionGuias vGuias) {
        // Clase anónima que hereda de DefaultTableModel y sobrescribe isCellEditable
        // para que devuelva siempre false: así el usuario no puede editar las celdas
        modeloTablaGuias = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vGuias.jTableGuias.setModel(modeloTablaGuias);
    }

    /**
     * Pone las cabeceras de las columnas, sus anchos y el modo de selección
     * (una sola fila cada vez).
     *
     * @param vGuias vista que contiene la JTable de guías
     */
    public static void dibujarTablaGuias(VistaGestionGuias vGuias) {
        String[] columnasTabla = {"Guia", "Nombre", "Apellidos", "Teléfono",
            "Email", "Fecha de Alta"};
        // setColumnIdentifiers crea las columnas del modelo con esos títulos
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

    /**
     * Añade a la tabla una fila por cada elemento de la lista, en el mismo
     * orden de las columnas. No vacía la tabla antes: si hace falta, el
     * controlador llama primero a vaciarTablaGuias().
     *
     * @param guias lista de guías que se muestran
     */
    public static void rellenarTablaGuias(List<Guia> guias) {
        Object[] fila = new Object[6];
        for (Guia g : guias) {
            fila[0] = g.getIdGuia();
            fila[1] = g.getNombre();
            fila[2] = g.getApellidos();
            fila[3] = g.getTelefono();
            fila[4] = g.getEmail();
            // Operador ternario: si no hay fecha la celda queda vacía; si la hay, se formatea
            fila[5] = (g.getFechaAlta() == null) ? null
                    : FORMATO_FECHA_GUIA.format(g.getFechaAlta());
            // addRow copia los valores del array, por eso se puede reutilizar "fila" en cada vuelta
            modeloTablaGuias.addRow(fila);
        }
    }

    /**
     * Elimina todas las filas de la tabla (las columnas se mantienen).
     */
    public static void vaciarTablaGuias() {
        // Se borra siempre la primera fila hasta que no quede ninguna
        while (modeloTablaGuias.getRowCount() > 0) {
            modeloTablaGuias.removeRow(0);
        }
    }
}
