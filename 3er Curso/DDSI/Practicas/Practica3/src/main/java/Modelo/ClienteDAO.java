/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;

/**
 * Clase Cliente generada automaticamente para hibernate y poder usarla contra
 * la BD
 *
 * @author Airam
 */
public class ClienteDAO {

    public void insertarCliente(Session sesion, Cliente cliente) {
        sesion.persist(cliente);
    }

    public boolean existeEmail(Session sesion, String email) {
        Query<Cliente> consulta = sesion.createNamedQuery("Cliente.findByEmail", Cliente.class);
        consulta.setParameter("email", email);
        List<Cliente> c = consulta.getResultList();
        
        return !c.isEmpty();
    }
    
    public List<Cliente> listaClientes(Session sesion) {
        Query<Cliente> consulta = sesion.createNamedQuery("Cliente.findAll", Cliente.class);
        List<Cliente> c = consulta.getResultList();    
        return c;
    }
    
    public Cliente buscarCliente(Session sesion, String idCli){
        return sesion.find(Cliente.class, idCli);
    }
    
    public void eliminarCliente(Session sesion, Cliente cli){
        sesion.remove(cli);
    }
    
    
    public void modificarCliente(Session sesion, Cliente c) {
        
        sesion.merge(c);
    }
    
        /**
     * Genera el siguiente identificador libre de una tabla (R13). Ej:
     * siguienteId(sesion, "CLIENTE", "idCliente", "CL", 3) -> "CL011"
     *
     * @param sesion -> sesion abierta
     * @param tabla -> tabla de la BD
     * @param columna -> columna del id
     * @param prefijo -> letras del principio del id ("CL", "R"...)
     * @param digitos -> cantidad de numeros del id
     * @return el siguiente id
     */
    public String siguienteId(Session sesion, String tabla, String columna, String prefijo, int digitos) {
        String ultimo = sesion.createNativeQuery("SELECT MAX(" + columna + ") FROM " + tabla, String.class).getSingleResult();
        //corto el prefijo y me quedo con el numero (0 si la tabla esta vacia)
        int numero = (ultimo == null) ? 0 : Integer.parseInt(ultimo.substring(prefijo.length()));
        //con digitos = 3 el formato queda "%03d"
        return prefijo + String.format("%0" + digitos + "d", numero + 1);
    }

}
