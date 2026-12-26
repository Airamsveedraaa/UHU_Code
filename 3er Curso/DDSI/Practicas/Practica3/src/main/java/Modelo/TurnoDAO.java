/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;

/**
 * DAO (Data Access Object) de la entidad {@link Turno}. Agrupa todas las
 * operaciones de acceso a la tabla TURNO, incluidas las consultas que usan las
 * reglas R4/R5 y las estadísticas de ocupación.
 * <p>
 * La sesión la abre y la cierra el controlador, que también hace commit o
 * rollback; aquí solo se trabaja con ella y las excepciones suben al
 * controlador.
 *
 * @author Airam
 */
public class TurnoDAO {

    /**
     * Crea el DAO. No necesita inicialización: la sesión se recibe en cada
     * método.
     */
    public TurnoDAO() {
    }

    /**
     * Devuelve todos los turnos ordenados de mayor a menor capacidad, mediante
     * una consulta SQL nativa.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @return lista con todos los turnos ordenados por capacidad descendente
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public List<Turno> getTurnosPorCapacidad(Session sesion) {
        // SQL nativo: se escribe en SQL de MariaDB con nombres de TABLAS y columnas, no de clases.
        // Al pasar Turno.class, Hibernate convierte cada fila en un objeto Turno.
        Query<Turno> consulta = sesion.createNativeQuery("SELECT * FROM TURNO T ORDER BY T.CAPACIDAD DESC", Turno.class);
        List<Turno> turnos = consulta.getResultList();
        return turnos;
    }

    /**
     * Devuelve los turnos de una aventura, ordenados por fecha y hora. Lo usan
     * la ventana de turnos, el combo de turnos de reservas y la regla R4.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param idAventura identificador de la aventura (por ejemplo "AV001")
     * @return lista con los turnos de esa aventura (vacía si no tiene)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public List<Turno> turnosDeAventura(Session sesion, String idAventura) {
        // Consulta nombrada propia: WHERE t.aventura.idAventura = :idAventura ORDER BY t.fechaHora
        // (t.aventura navega por la relación @ManyToOne, sin escribir JOIN)
        Query<Turno> consulta = sesion.createNamedQuery("Turno.findByAventura", Turno.class);
        consulta.setParameter("idAventura", idAventura);
        List<Turno> t = consulta.getResultList();
        return t;
    }

    /**
     * Busca un turno por su clave primaria.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param idt identificador del turno (por ejemplo "T0001")
     * @return el turno encontrado, o {@code null} si no existe
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public Turno buscarTurno(Session sesion, String idt) {
        // find() busca por clave primaria; null si no existe
        return sesion.find(Turno.class, idt);
    }

    /**
     * Elimina un turno. Antes de llamar a este método, el controlador debe
     * comprobar que el turno no tiene reservas.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param t turno a eliminar (obtenido con la misma sesión)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public void eliminarTurno(Session sesion, Turno t) {
        // remove() -> DELETE en el commit
        sesion.remove(t);
    }

    /**
     * Inserta un turno nuevo. Se guarda en la base de datos cuando el
     * controlador hace commit.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param t turno a insertar, ya validado (capacidad, R4 y R5)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public void insertarTurno(Session sesion, Turno t) {
        // persist() -> INSERT en el commit
        sesion.persist(t);
    }

    /**
     * Devuelve todos los turnos asignados a un guía, de cualquier aventura. Lo
     * usa la regla R5 (un guía no puede tener dos turnos solapados).
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param idGuia identificador del guía (por ejemplo "G005")
     * @return lista con los turnos de ese guía (vacía si no tiene)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public List<Turno> turnosDeGuia(Session sesion, String idGuia) {
        // Consulta nombrada propia: WHERE t.guia.idGuia = :idGuia
        Query<Turno> consulta = sesion.createNamedQuery("Turno.findByGuia", Turno.class);
        consulta.setParameter("idGuia", idGuia);
        List<Turno> t = consulta.getResultList();
        return t;
    }

    /**
     * Cuenta los turnos programados de una aventura (estadísticas de
     * ocupación), mediante una consulta HQL.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param idAventura identificador de la aventura
     * @return número de turnos de la aventura (0 si no tiene)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public long contarTurnos(Session sesion, String idAventura) {
        // HQL con createQuery. COUNT en HQL devuelve Long, por eso Long.class.
        // getSingleResult(): la consulta devuelve un único valor, no una lista.
        return sesion.createQuery("SELECT COUNT(t) FROM Turno t WHERE t.aventura.idAventura = :idAventura", Long.class)
                .setParameter("idAventura", idAventura)
                .getSingleResult();
    }

    /**
     * Suma la capacidad de todos los turnos de una aventura, es decir, el total
     * de plazas ofertadas (estadísticas de ocupación), mediante HQL.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param idAventura identificador de la aventura
     * @return total de plazas ofertadas (0 si la aventura no tiene turnos)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public long plazasOfertadas(Session sesion, String idAventura) {
        // SUM de ninguna fila devuelve null (no 0); COALESCE(x, 0) lo cambia por 0
        // para no tener un NullPointerException al devolverlo como long.
        return sesion.createQuery("SELECT COALESCE(SUM(t.capacidad), 0) FROM Turno t WHERE t.aventura.idAventura = :idAventura", Long.class)
                .setParameter("idAventura", idAventura)
                .getSingleResult();
    }

}
