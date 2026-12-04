package practica2;

import java.util.Scanner;

/**
 *
 * @author Laura
 */
public class MenuTexto {

    static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Simulacion sim = null;
        int opcion;

        do {
            System.out.println("\n1. Cargar autómata desde fichero");
            System.out.println("2. Introducir automata por teclado");
            System.out.println("3. Mostrar automata");
            System.out.println("4. Simular cadena de una vez");
            System.out.println("5. Simular cadena paso a paso");
            System.out.println("0. Salir");
            System.out.print("Opcion: ");

            try {
                opcion = Integer.parseInt(sc.nextLine().trim());
            } catch (Exception e) {
                opcion = -1;
            }

            switch (opcion) {
                case 1:
                    System.out.println("Ruta del fichero: ");
                    String ruta = sc.nextLine().trim();
                    try {
                        sim = LectorAutomata.leerFichero(ruta);
                        System.out.println("Automata cargado: \n" + sim.descripcion());
                    } catch (Exception e) {
                        System.out.println("No se ha podido cargar" + e.getMessage());
                    }
                    break;
                case 2:
                    try {
                        sim = LectorAutomata.pedirTeclado(sc);
                        System.out.println("Automata cargado: \n" + sim.descripcion());
                    } catch (Exception e) {
                        System.out.println("Automata no valido: " + e.getMessage());
                    }
                    break;
                case 3:
                    if (sim == null) {
                        System.out.println("Primero carga un automata");
                    } else {
                        System.out.println(sim);
                        System.out.println();
                        System.out.println(sim.descripcion());
                    }
                    break;
                case 4:
                    if (sim == null) {
                        System.out.println("Primero carga un automata");
                    } else {
                        System.out.println("Cadena entrada: ");
                        String cadena = sc.nextLine();
                        System.out.println(sim.simularTodo(cadena));
                    }
                    break;
                case 5:
                    if (sim == null) {
                        System.out.println("Primero carga un automata");
                    } else {
                        System.out.println("Cadena entrada: ");
                        String cadena = sc.nextLine();
                        sim.empezar(cadena);
                        System.out.println(sim.textoInicio());
                        while (!sim.terminada()) {
                            System.out.println("Enter para siguiente paso");
                            sc.nextLine();
                            System.out.println(sim.paso());
                        }
                        System.out.println(sim.textoResultado());
                    }
                    break;
                case 0:
                    System.out.println("Fin del programa");
                    break;
                default:
                    System.out.println("Opcion no valida");
            }

        } while (opcion != 0);
    }

}
