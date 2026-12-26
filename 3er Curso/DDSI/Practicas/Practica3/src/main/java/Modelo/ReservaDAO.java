/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;

/**
 * DAO (Data Access Object) de la entidad {@link Reserva}. Agrupa todas las
 * operaciones de acceso a la tabla RESERVA.
 * <p>
 * La sesión la abre y la cierra el controlador, que también hace commit o
 * rollback; aquí solo se trabaja con ella y las excepciones suben al
 * controlador.
 *
 * @author Airam
 */
public class ReservaDAO {

    /**
     * Crea el DAO. No necesita inicialización: la sesión se recibe en cada
     * método.
     */
    public ReservaDAO() {
    }

    /**
     * Devuelve las reservas de un turno ordenadas por identificador. Se usa
     * para la tabla de reservas, para contar las plazas confirmadas (R8) y para
     * comprobar que un cliente no repite turno.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param idTurno identificador del turno (por ejemplo "T0001")
     * @return lista con las reservas del turno en cualquier estado (vacía si
     * no tiene)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public List<Reserva> reservasDeTurno(Session sesion, String idTurno) {
        // Consulta nombrada propia: WHERE r.turno.idTurno = :idTurno ORDER BY r.idReserva
        Query<Reserva> consulta = sesion.createNamedQuery("Reserva.findByTurno", Reserva.class);
        consulta.setParameter("idTurno", idTurno);
        return consulta.getResultList();
    }

    /**
     * Elimina una reserva.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param r reserva a eliminar (obtenida con la misma sesión)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public void eliminarReserva(Session sesion, Reserva r) {
        // remove() -> DELETE en el commit
        sesion.remove(r);
    }

    /**
     * Busca una reserva por su clave primaria.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param idR identificador de la reserva (por ejemplo "R0001")
     * @return la reserva encontrada, o {@code null} si no existe
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public Reserva buscarReserva(Session sesion, String idR) {
        // find() busca por clave primaria; null si no existe
        return sesion.find(Reserva.class, idR);
    }

    /**
     * Inserta una reserva nueva. Se guarda en la base de datos cuando el
     * controlador hace commit.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param r reserva a insertar, ya validada (R6, R7, R8, R9 y sin
     * duplicados)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public void insertarReserva(Session sesion, Reserva r) {
        // persist() -> INSERT en el commit
        sesion.persist(r);
    }

    /**
     * Guarda los cambios de una reserva que ya existe (estado y valoración).
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param r reserva con los datos modificados, ya validada (R8, R10, R11)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public void modificarReserva(Session sesion, Reserva r) {
        // merge() -> UPDATE del registro con ese id en el commit
        sesion.merge(r);
    }

    /**
     * Cuenta las reservas CONFIRMADAS de todos los turnos de una aventura
     * (estadísticas de ocupación), mediante una consulta HQL.
     *
     * @param sesion sesión de Hibernate abierta por el controlador
     * @param idAventura identificador de la aventura
     * @return número de reservas confirmadas (0 si no tiene)
     * @throws org.hibernate.HibernateException si se produce un error al acceder a la base de datos
     */
    public long contarConfirmadas(Session sesion, String idAventura) {
        // r.turno.aventura.idAventura: de la reserva a su turno y del turno a su aventura
        // (navegando por los @ManyToOne, sin JOIN). COUNT devuelve Long.
        return sesion.createQuery("SELECT COUNT(r) FROM Reserva r WHERE r.turno.aventura.idAventura = :idAventura AND r.estado = 'CONFIRMADA'", Long.class)
                .setParameter("idAventura", idAventura)
                .getSingleResult();
    }

}
