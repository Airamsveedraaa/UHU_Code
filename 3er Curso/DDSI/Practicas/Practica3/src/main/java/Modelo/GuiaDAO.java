/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;


/**
 * Clase Guia generada automaticamente para hibernate y poder usarla contra la
 * BD
 *
 * @author Airam
 */

public class GuiaDAO{

    
    public void actualizarTlf(Guia g, String tlf){
        
        g.setTelefono(tlf);
    }
    
    public boolean existeEmail(Session sesion, String email){
        
            Query<Guia> consulta = sesion.createNamedQuery("Guia.findByEmail", Guia.class);
            consulta.setParameter("email", email);
            List<Guia> g = consulta.getResultList();
            
            return !g.isEmpty();
    }
    
    public Guia buscarPorEmail(Session sesion, String email){
        
        Query<Guia> consulta = sesion.createNamedQuery("Guia.findByEmail",Guia.class);
        consulta.setParameter("email", email);
        List<Guia> g = consulta.getResultList();
        
        return g.get(0);
        
    }
    
    public List<Guia> listaGuias(Session sesion) {
        Query<Guia> consulta = sesion.createNamedQuery("Guia.findAll", Guia.class);
        List<Guia> g = consulta.getResultList();    
        return g;
    }
    
    public void insertarGuia(Session sesion, Guia guia) {
        sesion.persist(guia);
    }
    
     public Guia buscarGuia(Session sesion, String idG){
        return sesion.find(Guia.class, idG);
    }
    
    public void eliminarGuia(Session sesion, Guia g){
        sesion.remove(g);
    }
    
    
    public void modificarGuia(Session sesion, Guia g) {
        
        sesion.merge(g);
    }
    
}
