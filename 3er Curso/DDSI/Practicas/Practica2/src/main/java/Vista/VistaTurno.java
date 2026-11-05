/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import Modelo.Turno;
import java.util.List;

/**
 *
 * @author Airam
 */
public class VistaTurno {

    public void mostrarMenuTurno() {
        System.out.println("********");
        System.out.println("Turnos");
        System.out.println("********");
        System.out.println("1. Mostrar turnos ordenados por capacidad");
        System.out.println("2. Volver");
        System.out.println("Elija una opcion");

    }

    public void mostratTurnosPorCapacidad(List<Turno> turnos) {

        System.out.println("Mostrando informacion de los turnos ordenados por capacidad:");
        for (Turno turno : turnos) {
            System.out.println(turno.getIdTurno()
                    + "\t" + turno.getAventura().getNombre()
                    + "\t" + turno.getFechaHora()
                    + "\t" + turno.getGuia().getNombre() +
                    " " + turno.getGuia().getApellidos()
                    + "\t" + turno.getCapacidad()); 
        }

    }

}
