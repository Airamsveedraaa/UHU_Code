/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;

/**
 * Clase Reserva generada automaticamente para hibernate y poder usarla contra
 * la BD
 *
 * @author Airam
 */
public class ReservaDAO {

    public List<Reserva> reservasDeTurno(Session sesion, String idTurno) {

        Query<Reserva> consulta = sesion.createNamedQuery("Reserva.findByTurno", Reserva.class);
        consulta.setParameter("idTurno", idTurno);

        return consulta.getResultList();
    }

    public void eliminarReserva(Session sesion, Reserva r) {
        sesion.remove(r);
    }

    public Reserva buscarReserva(Session sesion, String idR) {
        return sesion.find(Reserva.class, idR);
    }

    public void insertarReserva(Session sesion, Reserva r) {
        sesion.persist(r);
    }

    public void modificarReserva(Session sesion, Reserva r) {
        sesion.merge(r);
    }
    
    public long contarConfirmadas(Session sesion, String idAventura){
        return sesion.createQuery("SELECT COUNT(r) FROM Reserva r WHERE r.turno.aventura.idAventura = :idAventura AND r.estado = 'CONFIRMADA'",Long.class).setParameter("idAventura", idAventura).getSingleResult();
    }

}
