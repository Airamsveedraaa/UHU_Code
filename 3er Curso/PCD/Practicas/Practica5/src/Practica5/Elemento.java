/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Practica5;

/**
 *
 * @author Airam
 */
public class Elemento {
    
    private int id;
    private String tipo;
    
    public Elemento(int id, String tipo){
        this.id = id;
        this.tipo = tipo;
    }
    
    public int getId(){
        return this.id;
    }
    
    public String getTipo(){
        return this.tipo;
    }
    
}
