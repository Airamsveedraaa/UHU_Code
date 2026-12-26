/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import org.hibernate.Session;

/**
 * Métodos de acceso a datos comunes a varias entidades.
 *
 * @author Airam
 */
public class UtilDAO {

    /**
     * Constructor privado: la clase solo tiene métodos estáticos y no se
     * instancia.
     */
    private UtilDAO() {
    }

    /**
     * Genera el siguiente identificador libre de una tabla (R13), a partir del
     * mayor identificador existente. Ejemplo:
     * {@code siguienteId(sesion, "CLIENTE", "idCliente", "CL", 3)} devuelve
     * "CL011" si el último es "CL010".
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param tabla nombre de la tabla en la base de datos (por ejemplo
     * "CLIENTE")
     * @param columna nombre de la columna del identificador (por ejemplo
     * "idCliente")
     * @param prefijo letras con las que empieza el identificador ("CL", "G",
     * "AV", "T", "R")
     * @param digitos cantidad de cifras del número del identificador
     * @return el siguiente identificador libre, con ceros a la izquierda
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public static String siguienteId(Session sesion, String tabla, String columna, String prefijo, int digitos) {
        // PASO 1: pedir a la BD el mayor id actual
        // SQL nativo: MAX funciona porque todos los ids tienen la misma longitud ("CL009" < "CL010").
        // Devuelve null si la tabla está vacía.
        String ultimo = sesion.createNativeQuery("SELECT MAX(" + columna + ") FROM " + tabla, String.class).getSingleResult();
        // PASO 2: quedarse con su parte numérica
        // Se corta el prefijo y se queda el número ("CL010" -> 10); 0 si la tabla está vacía
        int numero = (ultimo == null) ? 0 : Integer.parseInt(ultimo.substring(prefijo.length()));
        // PASO 3: sumarle 1 y volver a formar el id con su prefijo y sus ceros
        // Con digitos = 3 el formato queda "%03d": 11 -> "011"
        return prefijo + String.format("%0" + digitos + "d", numero + 1);
    }

}
