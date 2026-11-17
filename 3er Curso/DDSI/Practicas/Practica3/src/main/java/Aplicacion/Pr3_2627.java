/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package Aplicacion;

import javax.swing.SwingUtilities;
import Controlador.ControladorConexion;

/**
 * Clase principal que hace uso de los Modelos de la BD y los usa contra la BD
 * junto a una sesión y transacción
 *
 * @author Airam
 */
public class Pr3_2627 {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new ControladorConexion());
    }

}
