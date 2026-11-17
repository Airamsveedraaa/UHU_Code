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

}
