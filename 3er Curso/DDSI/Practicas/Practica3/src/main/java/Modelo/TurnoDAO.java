/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;

/**
 * Clase Turno generada automaticamente para hibernate y poder usarla contra la
 * BD
 *
 * @author Airam
 */
public class TurnoDAO {

    public List<Turno> getTurnosPorCapacidad(Session sesion) {

        Query<Turno> consulta = sesion.createNativeQuery("SELECT * FROM TURNO T ORDER BY T.CAPACIDAD DESC", Turno.class);
        List<Turno> turnos = consulta.getResultList();
        return turnos;
    }

    public List<Turno> turnosDeAventura(Session sesion, String idAventura) {
        Query<Turno> consulta = sesion.createNamedQuery("Turno.findByAventura", Turno.class);
        consulta.setParameter("idAventura", idAventura);
        List<Turno> t = consulta.getResultList();

        return t;
    }

    public Turno buscarTurno(Session sesion, String idt) {
        return sesion.find(Turno.class, idt);
    }

    public void eliminarTurno(Session sesion, Turno t) {
        sesion.remove(t);
    }

    public void insertarTurno(Session sesion, Turno t) {
        sesion.persist(t);
    }

    public List<Turno> turnosDeGuia(Session sesion, String idGuia) {
        Query<Turno> consulta = sesion.createNamedQuery("Turno.findByGuia", Turno.class);
        consulta.setParameter("idGuia", idGuia);
        List<Turno> t = consulta.getResultList();

        return t;
    }
    
    public long contarTurnos(Session sesion, String idAventura){
        return sesion.createQuery("SELECT COUNT(t) FROM Turno t WHERE t.aventura.idAventura = :idAventura",Long.class).setParameter("idAventura", idAventura).getSingleResult();
    }
    
    public long plazasOfertadas(Session sesion, String idAventura){
        return sesion.createQuery("SELECT COALESCE(SUM(t.capacidad),0) FROM Turno t WHERE t.aventura.idAventura = :idAventura",Long.class).setParameter("idAventura", idAventura).getSingleResult();
    }

}
