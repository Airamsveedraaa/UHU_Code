/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import Modelo.Cliente;
import java.time.LocalDate;
import java.util.Scanner;

/**
 *
 * @author Airam
 */
public class VistaCliente {

    private final Scanner sc = new Scanner(System.in);

    public String mostrarMenuCliente() {
        System.out.println("********");
        System.out.println("Clientes");
        System.out.println("********");
        System.out.println("1. Alta de un cliente");
        System.out.println("2. Volver");
        System.out.println("Elija una opcion");
        return sc.nextLine();

    }
    
    public Cliente pedirDatosCliente(){
        
        Cliente c = new Cliente();
        
        //Pedir datos del cliente
            System.out.println("Nombre del cliente a insertar: ");
            c.setNombre(sc.nextLine());
            System.out.println("Apellidos del cliente a insertar: ");
            c.setApellidos(sc.nextLine());
            System.out.println("Telefono del cliente a insertar: ");
            c.setTelefono(sc.nextLine());
            System.out.println("Email del cliente a insertar: ");
            c.setEmail(sc.nextLine());
            System.out.println("Idioma preferido del cliente a insertar: ");
            c.setIdiomaPreferido(sc.nextLine());
            System.out.println("Categoria de edad del cliente a insertar :");
            c.setCategoria(sc.nextLine());
            System.out.println("Fecha de nacimiento del cliente a insertar (aaaa-MM-dd) :");
            c.setFechaNacimiento(LocalDate.parse(sc.nextLine()));

        
        return c;
    }

}
