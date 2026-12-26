/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package Practica1;

import java.util.Random;

/**
 *
 * @author Airam
 */
public class UsaCola {

/**
 * Clase main que hace la prueba de los metodos de la clase cola
 * @param args 
 */
    
    public static void main(String[] args) {
        Cola c = new Cola(4);
        Random r = new Random(System.currentTimeMillis());
        
        for (int i = 0; i < 10; i++) {
            int numero = r.nextInt(2);
            if (numero == 0) {
                try {
                    System.out.println("Desacolado el elemento: " + c.desacola());
                } catch (Exception e) {
                    System.out.println("Excepcion: " + e.getMessage());
                }
            } else {
                try {
                    c.acola(i);
                    System.out.println("Acolado el elemento: " + i);
                } catch (Exception e) {
                    System.out.println("Excepcion: " + e.getMessage());
                }
            }
        }
    }
}
