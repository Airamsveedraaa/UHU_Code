package Vista;

import java.awt.Component;
import javax.swing.JOptionPane;

/**
 * Vista encargada de mostrar mensajes al usuario mediante ventanas emergentes
 * (JOptionPane)
 *
 * @author Airam
 */
public class VistaMensajes {

    /**
     * Muestra un mensaje en una ventana emergente
     *
     * @param C ventana sobre la que se muestra el mensaje
     * @param texto texto del mensaje
     * @param titulo título de la ventana
     * @param tipoMensaje "info" para un mensaje de información o "error" para
     * un mensaje de error
     */
    public void Mensaje(Component C, String texto, String titulo, String tipoMensaje) {
        int tipo = JOptionPane.PLAIN_MESSAGE;
        if ("info".equals(tipoMensaje)) {
            tipo = JOptionPane.INFORMATION_MESSAGE;
        } else if ("error".equals(tipoMensaje)) {
            tipo = JOptionPane.ERROR_MESSAGE;
        } else if("aviso".equals(tipoMensaje)){
            tipo = JOptionPane.WARNING_MESSAGE;
        }
        JOptionPane.showMessageDialog(C, texto, titulo, tipo);
    }

    /**
     * Muestra una ventana de confirmación con las opciones Sí, No y Cancelar
     *
     * @param C ventana sobre la que se muestra el diálogo
     * @param texto pregunta que se muestra al usuario
     * @return la opción elegida: JOptionPane.YES_OPTION, NO_OPTION,
     * CANCEL_OPTION o CLOSED_OPTION si se cierra la ventana
     */
    public int Dialogo(Component C, String texto) {
        return JOptionPane.showConfirmDialog(C, texto, "Atención", JOptionPane.YES_NO_CANCEL_OPTION);
    }
    
    public int confirmar(Component c, String texto){
        
        return JOptionPane.showConfirmDialog(c, texto,"Confirmacion",JOptionPane.YES_NO_OPTION);
        
    }
}
