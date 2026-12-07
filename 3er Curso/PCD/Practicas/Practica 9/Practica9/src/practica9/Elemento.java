/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica9;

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
    public boolean equals(Object o){
        if(this==o) return true;
        if(this.getClass()!=o.getClass()) return false;
        
        Elemento otro = (Elemento)o;
        
        return this.id == otro.id && this.tipo == otro.tipo;
    }

    @Override
    public int hashCode() {
        int hash = 3;
        hash = 59 * hash + this.id;
        hash = 59 * hash + this.tipo;
        return hash;
    }
    
}
