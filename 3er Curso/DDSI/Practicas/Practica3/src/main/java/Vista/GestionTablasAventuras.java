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
 * Clase auxiliar de la vista que gestiona la JTable de aventuras de el panel de gestión de aventuras:
 * la prepara, le pone las columnas y la rellena o vacía con los datos que le
 * pasa el controlador.
 * <p>
 * Todos los métodos son estáticos y guardan el modelo de la tabla en un
 * atributo, así el controlador puede vaciarla y rellenarla sin tener que
 * pasarlo cada vez. No accede a la base de datos (eso es cosa de los DAO).
 *
 * @author Airam
 */
public class GestionTablasAventuras {

    /**
     * Constructor privado: la clase solo tiene métodos estáticos y no se
     * instancia.
     */
    private GestionTablasAventuras() {
    }

    /** Modelo de datos de la tabla: la JTable solo dibuja; las filas están en este modelo. */
    private static DefaultTableModel modeloTablaAventuras;

    /**
     * Crea el modelo de la tabla con las celdas NO editables y se lo asigna a
     * la JTable de la vista. Se llama una sola vez, al crear la vista.
     *
     * @param vAventuras vista que contiene la JTable de aventuras
     */
    public static void inicializarTablaAventuras(VistaGestionAventuras vAventuras) {
        // Clase anónima que hereda de DefaultTableModel y sobrescribe isCellEditable
        // para que devuelva siempre false: así el usuario no puede editar las celdas
        modeloTablaAventuras = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vAventuras.jTableAventuras.setModel(modeloTablaAventuras);
    }

    /**
     * Pone las cabeceras de las columnas, sus anchos y el modo de selección
     * (una sola fila cada vez).
     *
     * @param vAventuras vista que contiene la JTable de aventuras
     */
    public static void dibujarTablaAventuras(VistaGestionAventuras vAventuras) {
        String[] columnasTabla = {"Aventura", "Nombre", "Descripcion", "Tipo",
            "Dificultad", "Duracion", "Precio", "Edad Minima"};
        // setColumnIdentifiers crea las columnas del modelo con esos títulos
        modeloTablaAventuras.setColumnIdentifiers(columnasTabla);
        // AUTO_RESIZE_OFF: cada columna mantiene el ancho indicado abajo. Como entre todas
        // no caben en el panel, el JScrollPane muestra una barra horizontal; así ningún texto
        // se corta con "..." (con AUTO_RESIZE_ALL_COLUMNS se estrechaban para caber y se cortaban)
        vAventuras.jTableAventuras.setAutoResizeMode(
                JTable.AUTO_RESIZE_OFF);
        // Evita el redimensionamiento manual de las columnas
        vAventuras.jTableAventuras.getTableHeader().setResizingAllowed(false);
        // Sólo se puede seleccionar una aventura cada vez
        vAventuras.jTableAventuras.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);
        // Anchos medidos con Nimbus para el texto más largo de cada columna (más un pequeño margen):
        // Aventura, Nombre, Descripcion, Tipo, Dificultad, Duracion, Precio, Edad Minima
        int[] anchuras = {65, 245, 530, 155, 75, 75, 70, 95};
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

    /**
     * Añade a la tabla una fila por cada elemento de la lista, en el mismo
     * orden de las columnas. No vacía la tabla antes: si hace falta, el
     * controlador llama primero a vaciarTablaAventuras().
     *
     * @param aventuras lista de aventuras que se muestran
     */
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
            // addRow copia los valores del array, por eso se puede reutilizar "fila" en cada vuelta
            modeloTablaAventuras.addRow(fila);
        }
    }

    /**
     * Elimina todas las filas de la tabla (las columnas se mantienen).
     */
    public static void vaciarTablaAventuras() {
        // Se borra siempre la primera fila hasta que no quede ninguna
        while (modeloTablaAventuras.getRowCount() > 0) {
            modeloTablaAventuras.removeRow(0);
        }
    }
}
