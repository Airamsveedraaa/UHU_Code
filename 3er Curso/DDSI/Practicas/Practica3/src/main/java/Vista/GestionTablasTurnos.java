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
 * Clase auxiliar de la vista que gestiona la JTable de turnos de la ventana de gestión de turnos:
 * la prepara, le pone las columnas y la rellena o vacía con los datos que le
 * pasa el controlador.
 * <p>
 * Todos los métodos son estáticos y guardan el modelo de la tabla en un
 * atributo, así el controlador puede vaciarla y rellenarla sin tener que
 * pasarlo cada vez. No accede a la base de datos (eso es cosa de los DAO).
 *
 * @author Airam
 */
public class GestionTablasTurnos {

    /**
     * Constructor privado: la clase solo tiene métodos estáticos y no se
     * instancia.
     */
    private GestionTablasTurnos() {
    }

    /** Formatos con los que se muestran la fecha y la hora del turno. */
    private static final DateTimeFormatter FORMATO_FECHA
            = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    /** Formato con el que se muestra la hora del turno. */
    private static final DateTimeFormatter FORMATO_HORA
            = DateTimeFormatter.ofPattern("HH:mm");

    /** Modelo de datos de la tabla: la JTable solo dibuja; las filas están en este modelo. */
    private static DefaultTableModel modeloTablaTurnos;

    /**
     * Crea el modelo de la tabla con las celdas NO editables y se lo asigna a
     * la JTable de la vista. Se llama una sola vez, al crear la vista.
     *
     * @param vTurnos vista que contiene la JTable de turnos
     */
    public static void inicializarTablaTurnos(VistaGestionTurnos vTurnos) {
        // Clase anónima que hereda de DefaultTableModel y sobrescribe isCellEditable
        // para que devuelva siempre false: así el usuario no puede editar las celdas
        modeloTablaTurnos = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vTurnos.jTableTurnos.setModel(modeloTablaTurnos);
    }

    /**
     * Pone las cabeceras de las columnas, sus anchos y el modo de selección
     * (una sola fila cada vez).
     *
     * @param vTurnos vista que contiene la JTable de turnos
     */
    public static void dibujarTablaTurnos(VistaGestionTurnos vTurnos) {
        String[] columnasTabla = {"Turno", "Fecha", "Hora", "Guía", "Capacidad"};
        // setColumnIdentifiers crea las columnas del modelo con esos títulos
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

    /**
     * Añade a la tabla una fila por cada elemento de la lista, en el mismo
     * orden de las columnas. No vacía la tabla antes: si hace falta, el
     * controlador llama primero a vaciarTablaTurnos().
     *
     * @param turnos lista de turnos que se muestran
     */
    public static void rellenarTablaTurnos(List<Turno> turnos) {
        Object[] fila = new Object[5];
        for (Turno t : turnos) {
            fila[0] = t.getIdTurno();
            fila[1] = t.getFechaHora().format(FORMATO_FECHA);
            fila[2] = t.getFechaHora().format(FORMATO_HORA);
            // El guía se muestra como "G005 - Nombre Apellidos" (getGuia() carga el objeto Guia por la relación @ManyToOne)
            fila[3] = t.getGuia().getIdGuia() + " - " + t.getGuia().getNombre()
                    + " " + t.getGuia().getApellidos();
            fila[4] = t.getCapacidad();
            // addRow copia los valores del array, por eso se puede reutilizar "fila" en cada vuelta
            modeloTablaTurnos.addRow(fila);
        }
    }

    /**
     * Elimina todas las filas de la tabla (las columnas se mantienen).
     */
    public static void vaciarTablaTurnos() {
        // Se borra siempre la primera fila hasta que no quede ninguna
        while (modeloTablaTurnos.getRowCount() > 0) {
            modeloTablaTurnos.removeRow(0);
        }
    }
}
