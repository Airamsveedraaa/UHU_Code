/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica7;

/**
 *
 * @author Airam
 */
public class Elemento {
    
    private final int id;
    private final char tipo;
    
    public Elemento(int id, char tipo){
        this.id = id;
        this.tipo = tipo;
    }
    
    public int getId(){
        return this.id;
    }
    
    public char getTipo(){
        return this.tipo;
    }
    
    @Override 
    public boolean equals(Object obj){
        
        if(this==obj)return true;
        
        if(obj==null || getClass()!=obj.getClass()) return false;
        
        Elemento otro = (Elemento) obj;
        
        return this.id==otro.id && this.tipo==otro.tipo;
        
    }
    
}
