/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;

/**
 * DAO (Data Access Object) de la entidad {@link Aventura}. Agrupa todas las
 * operaciones de acceso a la tabla AVENTURA.
 * <p>
 * Ningún método abre ni cierra la sesión ni gestiona transacciones: la sesión
 * la recibe ya abierta desde el controlador, que es quien hace commit o
 * rollback. Por eso aquí no hay try/catch: si algo falla, la excepción sube
 * al controlador.
 *
 * @author Airam
 */
public class AventuraDAO {

    /**
     * Crea el DAO. No necesita inicialización: la sesión se recibe en cada
     * método.
     */
    public AventuraDAO() {
    }

    /**
     * Devuelve todas las aventuras de la base de datos.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @return lista con todas las aventuras (vacía si no hay ninguna)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public List<Aventura> listaAventuras(Session sesion) {
        // Consulta nombrada: el HQL está definido con @NamedQuery en la entidad Aventura
        Query<Aventura> consulta = sesion.createNamedQuery("Aventura.findAll", Aventura.class);
        // getResultList() ejecuta la consulta y devuelve los resultados como objetos Aventura
        List<Aventura> a = consulta.getResultList();
        return a;
    }

    /**
     * Busca una aventura por su clave primaria.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param id identificador de la aventura (por ejemplo "AV001")
     * @return la aventura encontrada, o {@code null} si no existe
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public Aventura buscarAventura(Session sesion, String id) {
        // find() busca por clave primaria; devuelve null si no hay ninguna con ese id
        return sesion.find(Aventura.class, id);
    }

    /**
     * Inserta una aventura nueva. El cambio se guarda en la base de datos
     * cuando el controlador hace commit de la transacción.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param a aventura a insertar, con todos sus campos obligatorios rellenos
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public void insertarAventura(Session sesion, Aventura a) {
        // persist() marca el objeto como nuevo: Hibernate hará el INSERT en el commit
        sesion.persist(a);
    }

    /**
     * Elimina una aventura. Antes de llamar a este método, el controlador debe
     * comprobar que ninguno de sus turnos tiene reservas.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param a aventura a eliminar (obtenida con la misma sesión)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public void eliminarAventura(Session sesion, Aventura a) {
        // remove() solo admite objetos cargados en esta sesión; el DELETE se hace en el commit
        sesion.remove(a);
    }

    /**
     * Guarda los cambios de una aventura que ya existe en la base de datos.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param a aventura con los datos modificados (mismo identificador)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public void modificarAventura(Session sesion, Aventura a) {
        // merge() copia el estado del objeto sobre el registro con ese id: UPDATE en el commit
        sesion.merge(a);
    }

    /**
     * Devuelve las aventuras que cumplen a la vez los tres criterios del filtro
     * del panel de aventuras (consulta HQL).
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param nombre texto que debe contener el nombre, sin distinguir
     * mayúsculas; si está vacío no se filtra por nombre
     * @param tipo tipo de aventura, o "TODOS" para no filtrar por tipo
     * @param dificultad dificultad, o "TODAS" para no filtrar por dificultad
     * @return lista con las aventuras que cumplen el filtro (vacía si ninguna)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public List<Aventura> filtrarAventuras(Session sesion, String nombre, String tipo, String dificultad) {
        // PASO 1: escribir la consulta HQL con tres parámetros (:nombre, :tipo, :dificultad)
        // Consulta HQL escrita aquí con createQuery: usa nombres de clase y atributos Java, no de tablas.
        // (:tipo = 'TODOS' OR a.tipo = :tipo) -> si se eligió TODOS la condición siempre se cumple
        Query<Aventura> consulta = sesion.createQuery(
                "SELECT a FROM Aventura a "
                + "WHERE LOWER(a.nombre) LIKE :nombre "
                + "AND (:tipo = 'TODOS' OR a.tipo = :tipo) "
                + "AND (:dificultad = 'TODAS' OR a.dificultad = :dificultad)", Aventura.class);
        // PASO 2: dar valor a cada parámetro
        // % = cualquier texto: "%aracena%" -> que contenga "aracena". Ambos lados en minúsculas.
        // Si el nombre está vacío queda "%%", que coincide con todos.
        consulta.setParameter("nombre", "%" + nombre.toLowerCase() + "%");
        consulta.setParameter("tipo", tipo);
        consulta.setParameter("dificultad", dificultad);
        // PASO 3: ejecutarla y devolver la lista
        return consulta.getResultList();
    }

}
