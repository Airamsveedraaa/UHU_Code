/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;

/**
 * Clase Aventura generada automaticamente para hibernate y poder usarla contra
 * la BD
 *
 * @author Airam
 */
public class AventuraDAO {

    public List<Aventura> listaAventuras(Session sesion) {
        Query<Aventura> consulta = sesion.createNamedQuery("Aventura.findAll", Aventura.class);
        List<Aventura> a = consulta.getResultList();
        return a;
    }

    public Aventura buscarAventura(Session sesion, String id) {
        return sesion.find(Aventura.class, id);
    }

    public void insertarAventura(Session sesion, Aventura a) {
        sesion.persist(a);
    }

    public void eliminarAventura(Session sesion, Aventura a) {
        sesion.remove(a);
    }

    public void modificarAventura(Session sesion, Aventura a) {
        sesion.merge(a);
    }

    public List<Aventura> filtrarAventuras(Session sesion, String nombre, String tipo, String dificultad) {
        Query<Aventura> consulta = sesion.createQuery(
                "SELECT a FROM Aventura a "
                + "WHERE LOWER(a.nombre) LIKE :nombre "
                + "AND (:tipo = 'TODOS' OR a.tipo = :tipo) "
                + "AND(:dificultad = 'TODAS' OR a.dificultad = :dificultad)", Aventura.class);
        consulta.setParameter("nombre", "%" + nombre.toLowerCase() + "%");
        consulta.setParameter("tipo", tipo);
        consulta.setParameter("dificultad", dificultad);
        return consulta.getResultList();
    }

}
