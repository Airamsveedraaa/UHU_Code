/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica7;

/**
 *Clase Elemento utilizada en el Canvas para añadir y quitar elementos 
 * de los ArrayLists
 * @author Airam
 */
public class Elemento {
    
    private final int id;
    private final char tipo;
    
    /**
     * Constructor parametrizado de la clase
     * @param id
     * @param tipo 
     */
    public Elemento(int id, char tipo){
        this.id = id;
        this.tipo = tipo;
    }
    
    /**
     * Método que devuelve el id del Elemento
     * @return 
     */
    public int getId(){
        return this.id;
    }
    
    /**
     * Método que devuelve el Tipo del Elemento
     * @return 
     */
    public char getTipo(){
        return this.tipo;
    }
    
    /**
     * Equals sobrecargado para poder eliminar buscando por id y/o tipo
     * @param obj
     * @return 
     */
    @Override 
    public boolean equals(Object obj){
        
        if(this==obj)return true;
        
        if(obj==null || getClass()!=obj.getClass()) return false;
        
        Elemento otro = (Elemento) obj;
        
        return this.id==otro.id && this.tipo==otro.tipo;
        
    }
    
}
