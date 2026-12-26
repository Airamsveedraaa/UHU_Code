/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;

/**
 * DAO (Data Access Object) de la entidad {@link Guia}. Agrupa todas las
 * operaciones de acceso a la tabla GUIA.
 * <p>
 * La sesión la abre y la cierra el controlador, que también hace commit o
 * rollback; aquí solo se trabaja con ella y las excepciones suben al
 * controlador.
 *
 * @author Airam
 */
public class GuiaDAO {

    /**
     * Crea el DAO. No necesita inicialización: la sesión se recibe en cada
     * método.
     */
    public GuiaDAO() {
    }

    /**
     * Indica si ya hay algún guía con ese correo electrónico. Se usa para que
     * dos guías no puedan tener el mismo email.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param email correo electrónico a comprobar
     * @return {@code true} si existe al menos un guía con ese email,
     * {@code false} si no
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public boolean existeEmail(Session sesion, String email) {
        // Consulta nombrada generada en la entidad Guia: WHERE g.email = :email
        Query<Guia> consulta = sesion.createNamedQuery("Guia.findByEmail", Guia.class);
        consulta.setParameter("email", email);
        List<Guia> g = consulta.getResultList();
        // Si la lista no está vacía, el email ya lo usa otro guía
        return !g.isEmpty();
    }

    /**
     * Devuelve todos los guías de la base de datos.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @return lista con todos los guías (vacía si no hay ninguno)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public List<Guia> listaGuias(Session sesion) {
        // Consulta nombrada definida con @NamedQuery en la entidad Guia
        Query<Guia> consulta = sesion.createNamedQuery("Guia.findAll", Guia.class);
        List<Guia> g = consulta.getResultList();
        return g;
    }

    /**
     * Inserta un guía nuevo. Se guarda en la base de datos cuando el
     * controlador hace commit.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param guia guía a insertar, ya validado (R3, email único...)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public void insertarGuia(Session sesion, Guia guia) {
        // persist() -> INSERT en el commit
        sesion.persist(guia);
    }

    /**
     * Busca un guía por su clave primaria.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param idG identificador del guía (por ejemplo "G005")
     * @return el guía encontrado, o {@code null} si no existe
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public Guia buscarGuia(Session sesion, String idG) {
        // find() busca por clave primaria; null si no existe
        return sesion.find(Guia.class, idG);
    }

    /**
     * Elimina un guía. Antes de llamar a este método, el controlador debe
     * comprobar que el guía no tiene turnos asignados.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param g guía a eliminar (obtenido con la misma sesión)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public void eliminarGuia(Session sesion, Guia g) {
        // remove() -> DELETE en el commit
        sesion.remove(g);
    }

    /**
     * Guarda los cambios de un guía que ya existe en la base de datos.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param g guía con los datos modificados (mismo identificador)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public void modificarGuia(Session sesion, Guia g) {
        // merge() -> UPDATE del registro con ese id en el commit
        sesion.merge(g);
    }

}
