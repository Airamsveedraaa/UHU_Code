/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;

/**
 * DAO (Data Access Object) de la entidad {@link Cliente}. Agrupa todas las
 * operaciones de acceso a la tabla CLIENTE.
 * <p>
 * La sesión la abre y la cierra el controlador, que también hace commit o
 * rollback; aquí solo se trabaja con ella y las excepciones suben al
 * controlador.
 *
 * @author Airam
 */
public class ClienteDAO {

    /**
     * Crea el DAO. No necesita inicialización: la sesión se recibe en cada
     * método.
     */
    public ClienteDAO() {
    }

    /**
     * Inserta un cliente nuevo. Se guarda en la base de datos cuando el
     * controlador hace commit.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param cliente cliente a insertar, ya validado (R1, R2, email único...)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public void insertarCliente(Session sesion, Cliente cliente) {
        // persist() -> INSERT en el commit
        sesion.persist(cliente);
    }

    /**
     * Indica si ya hay algún cliente con ese correo electrónico. Se usa para
     * que dos clientes no puedan tener el mismo email.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param email correo electrónico a comprobar
     * @return {@code true} si existe al menos un cliente con ese email,
     * {@code false} si no
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public boolean existeEmail(Session sesion, String email) {
        // Consulta nombrada generada en la entidad Cliente: WHERE c.email = :email
        Query<Cliente> consulta = sesion.createNamedQuery("Cliente.findByEmail", Cliente.class);
        consulta.setParameter("email", email);
        List<Cliente> c = consulta.getResultList();
        // Si la lista no está vacía, el email ya lo usa otro cliente
        return !c.isEmpty();
    }

    /**
     * Devuelve todos los clientes de la base de datos.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @return lista con todos los clientes (vacía si no hay ninguno)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public List<Cliente> listaClientes(Session sesion) {
        // Consulta nombrada definida con @NamedQuery en la entidad Cliente
        Query<Cliente> consulta = sesion.createNamedQuery("Cliente.findAll", Cliente.class);
        List<Cliente> c = consulta.getResultList();
        return c;
    }

    /**
     * Busca un cliente por su clave primaria.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param idCli identificador del cliente (por ejemplo "CL001")
     * @return el cliente encontrado, o {@code null} si no existe
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public Cliente buscarCliente(Session sesion, String idCli) {
        // find() busca por clave primaria; null si no existe
        return sesion.find(Cliente.class, idCli);
    }

    /**
     * Elimina un cliente. Antes de llamar a este método, el controlador debe
     * comprobar que el cliente no tiene reservas.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param cli cliente a eliminar (obtenido con la misma sesión)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public void eliminarCliente(Session sesion, Cliente cli) {
        // remove() -> DELETE en el commit
        sesion.remove(cli);
    }

    /**
     * Guarda los cambios de un cliente que ya existe en la base de datos.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param c cliente con los datos modificados (mismo identificador)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public void modificarCliente(Session sesion, Cliente c) {
        // merge() -> UPDATE del registro con ese id en el commit
        sesion.merge(c);
    }

}
