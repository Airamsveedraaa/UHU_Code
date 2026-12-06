/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica2;

import java.util.ArrayList;

/**
 *
 * @author Airam
 */
public class TransicionLambda {
    
    private int origen;
    private ArrayList<Integer> destinos;
    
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
