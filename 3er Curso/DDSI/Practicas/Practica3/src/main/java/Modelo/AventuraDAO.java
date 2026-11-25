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

}
