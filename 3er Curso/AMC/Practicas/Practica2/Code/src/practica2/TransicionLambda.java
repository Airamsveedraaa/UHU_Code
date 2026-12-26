/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica2;

import java.util.ArrayList;

/**
 * Una transicion lambda de un AFND: (estado origen, lista de estados destino).
 *
 * Es f(q, λ) = {p1, p2, ...}: el automata puede pasar de q a esos estados
 * sin leer ningun simbolo de la cadena. Por eso no tiene simbolo.
 * Solo existen en los AFND.
 *
 * @author Airam
 * @author Laura
 */
public class TransicionLambda {
    
    private int origen;
    private ArrayList<Integer> destinos;
    
    /**
     * Crea la transicion lambda f(origen, λ) = destinos.
     *
     * @param origen   estado de partida
     * @param destinos estados a los que se llega sin leer nada
     */
    public TransicionLambda(int origen, ArrayList<Integer> destinos){
        this.origen = origen;
        this.destinos = destinos;
    }
    
    public int getOrigen(){
        return this.origen;
    }
    
    public ArrayList<Integer> getDestinos(){
        return this.destinos;
    }
    
}
