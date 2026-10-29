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

    public Elemento(int id, String tipo) {
        this.id = id;
        this.tipo = tipo;
    }

    public int getId() {
        return this.id;
    }

    public String getTipo() {
        return this.tipo;
    }

    @Override
    public boolean equals(Object o) {

        if (!(o instanceof Elemento)) {
            return false;
        }

        Elemento otro = (Elemento) o;
        return id == otro.id && tipo.equals(otro.tipo);
    }
    
    @Override
    public int hashCode(){
        return java.util.Objects.hash(id,tipo);
    }

}
