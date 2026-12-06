/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package practica2;

import java.util.Scanner;

/**
 * Clase principal del simulador de AFD y AFND: pregunta si se quiere usar el
 * modo texto o el modo grafico.
 *
 * @author Airam
 * @author Laura
 */
public class Practica2 {

    /**
     * Usar modo texto o gráfico
     *
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        //vamos a tener un grafo con estados y las flechas son letras del alfabeto
        //tenemos que hacer recorrido viendo letras y si acaba en el ultimo estado es valida

        //PARA EXAMEN TEORIA:
        //trasformar de uno a otro: grafo, gramatica, expresion regular
        //transformar de uno a otro: automata finito determinista, no determinista
        Scanner sc = new Scanner(System.in);
        System.out.println("1. Modo texto");
        System.out.println("2. Modo gráfico");
        System.out.println("Opción: ");
        String opcion = sc.nextLine().trim();
        if (opcion.equals("1")) {
            MenuTexto.main(args);
        } else {
            VentanaPrincipal.main(args);
        }

    }

}
