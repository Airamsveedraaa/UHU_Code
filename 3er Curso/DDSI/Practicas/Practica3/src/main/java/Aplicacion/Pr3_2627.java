/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package Aplicacion;

import javax.swing.SwingUtilities;
import Controlador.ControladorConexion;
import javax.swing.UIManager;

/**
 * Clase principal de la aplicación "Huelva Sin Límites". Es la única clase del
 * proyecto con método main() y solo se encarga de arrancar la ventana de
 * acceso (ControladorConexion).
 *
 * @author Airam
 */
public class Pr3_2627 {

    /**
     * Constructor privado: esta clase solo contiene el método main() y no se
     * instancia.
     */
    private Pr3_2627() {
    }

    /**
     * Punto de entrada de la aplicación. Crea la ventana de acceso dentro del
     * hilo de eventos de Swing (Event Dispatch Thread) mediante
     * SwingUtilities.invokeLater(), que es donde deben crearse y modificarse
     * los componentes gráficos.
     *
     * @param args argumentos de la línea de comandos (no se usan)
     */
    public static void main(String[] args) {

        // PASO 1: activar el aspecto Nimbus ANTES de crear ninguna ventana, porque las que
        // ya existen no cambian de aspecto. Se busca por su nombre entre los instalados.
        try{
            
            for(UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()){
                if("Nimbus".equals(info.getName())){
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
            
        }catch(Exception e){
            // Si Nimbus no estuviera disponible, la aplicación sigue con el aspecto por defecto:
            // no tiene sentido impedir que arranque por algo solo visual
        }
        // PASO 2: crear la ventana de acceso. invokeLater encola la tarea en el hilo de Swing;
        // la lambda crea el controlador, que a su vez crea y muestra la ventana de login
        SwingUtilities.invokeLater(() -> new ControladorConexion());
    }

}
