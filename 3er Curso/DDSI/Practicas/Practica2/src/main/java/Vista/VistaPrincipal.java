/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import java.util.Scanner;

/**
 *
 * @author Airam
 */
public class VistaPrincipal {
    
    private final Scanner sc = new Scanner(System.in);
    
    
    public String mostrarMenu(){
        System.out.println("=== MENU PRINCIPAL===");
        System.out.println("1. Clientes");
        System.out.println("2. Guías");
        System.out.println("3. Turnos");
        System.out.println("4. Salir");
        System.out.println("Elija una opcion: ");
        return sc.nextLine();
    }
}
