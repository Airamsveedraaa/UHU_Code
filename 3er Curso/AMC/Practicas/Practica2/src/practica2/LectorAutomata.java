package practica2;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Scanner;

/**
 *
 * @author Laura
 */
public class LectorAutomata {

    public static Simulacion leerFichero(String ruta) throws Exception {
        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            return leer(br);
        }
    }

    public static Simulacion leerTexto(String texto) throws Exception {
        try (BufferedReader br = new BufferedReader(new StringReader(texto))) {
            return leer(br);
        }
    }

    static Simulacion pedirTeclado(Scanner sc) throws Exception {

        String texto = ""; //String donde se guardará todo

        System.out.println("TIPO (AFD/AFND)"); //definir tipo de automata
        String tipo = sc.nextLine().toUpperCase();
        texto += "TIPO: " + tipo + "\n";

        System.out.println("Estados separados por espacios, ej:" //definir sus estados
                + "\n q0 q1 q2 q3...");
        texto += "ESTADOS: " + sc.nextLine() + "\n";

        System.out.println("Estado inicial: "); //definir cual sera el inicial
        texto += "INICIAL: " + sc.nextLine() + "\n";

        System.out.println("Estados finales separados por espacios, ej:" //y cual/cuales los finales
                + "\n q1 q2");
        texto += "FINALES: " + sc.nextLine() + "\n";

        //definir transiciones entre estados
        texto += "TRANSICIONES: \n";
        if (tipo.equals("AFD")) {
            //Determinista, transiciones de un estado a otro, 1-1 unicamente
            System.out.println("Transiciones, una por linea, ej: "
                    + "\nq0 'a' q1. Escribe FIN para finalizar: ");
        } else {
            //No determinista, de un estado puede ir a varios
            System.out.println("Transiciones, una por linea, ej: "
                    + "\nq0 'a' q1 q3. Escribe FIN para finalizar: ");
        }
        //añadirlas todas 
        texto += leerHastaFin(sc);
        if (tipo.equals("AFND")) {
            //no determinista tiene transiciones LAMBDA
            texto += "TRANSICIONES LAMBDA: \n";
            System.out.println("Transiciones lambda, una por línea, ej: "
                    + "\nq0 q1 q2. Escribe FIN para finalizar:");
            texto += leerHastaFin(sc);
        }
        texto += "FIN\n";

        return leerTexto(texto);

    }

    private static String leerHastaFin(Scanner sc) {

        String lineas = "";
        String linea = sc.nextLine();
        while (!linea.equalsIgnoreCase("FIN")) {
            //mientras no sea fin/FIN
            if (!linea.isEmpty()) {
                //si hay algo que leer, lee
                lineas += linea + "\n";
            }
            linea = sc.nextLine();//pasamos a la siguiente linea por si hay algo
        }
        return lineas;
    }

    private static Simulacion leer(BufferedReader br) throws IOException, Exception {

        //Inicializacion de las lineas a leer
        String tipo = "";
        String[] estados = null;
        String inicial = null;
        String[] finales = new String[0];
        ArrayList<String> lineasTransiciones = new ArrayList<>();
        ArrayList<String> lineasLambda = new ArrayList<>();

        //nos moveremos por bloques, cabecera, transiciones...
        int bloque = 0;
        String linea;
        while ((linea = br.readLine()) != null && !linea.trim().equalsIgnoreCase("FIN")) {
            //mientras la siguiente linea no sea nulo
            linea = linea.trim(); //quitar espacios de relleno
            if (linea.isEmpty()) {
                //si no tiene nada, pasamos a la siguiente
                continue;
            }

            String clave = linea.split("[:\\s]+")[0].toUpperCase(); //cogemos todo lo que haya antes de : y lo usamos

            switch (clave) {

                case "TIPO" ->
                    tipo = valor(linea).toUpperCase();
                case "ESTADOS" ->
                    estados = valor(linea).split("\\s+");
                case "INICIAL" ->
                    inicial = valor(linea);
                case "FINALES" ->
                    finales = valor(linea).split("\\s+");
                case "TRANSICIONES" -> 
                    bloque = clave.contains("LAMBDA") ? 2 : 1;
                default -> 
                {
                    //no es cabecera, asi que es transicion del bloque en el que estemos
                    if(bloque == 1){
                        //AFD o AFND, transiciones normales
                        lineasTransiciones.add(linea);
                    }
                    else if (bloque == 2){
                        //AFND solo, transiciones LAMBDA
                        lineasLambda.add(linea);
                    }
                    else{
                        throw new Exception("Linea no reconocida" + linea);
                    }
                }

            }
        }
        
        if(estados == null || estados[0].isEmpty()){
            //si está vacío, tirar exception
            throw new Exception("¡FALTAN LOS ESTADOS!");
        }
        if(inicial == null || inicial.isEmpty())
            throw new Exception("¡FALTA EL ESTADO INICIAL!");
  
        if(tipo.equals("AFD")){
            if(!lineasLambda.isEmpty())
            {
                //un AFD no puede tener transiciones LAMBDA
                throw new Exception("¡UN ADF NO PUEDE TENER TRANSICIONES LAMBDA!");
            }
            return new Simulacion(crearAFD(estados,inicial,finales,lineasTransiciones));
        }
        else if(tipo.equals("AFND")){
            return new Simulacion(crearAFND(estados,inicial,finales,lineasTransiciones,lineasLambda));
        }
        else{
            throw new Exception("¡TIPO DE AUTOMATA INCORRECTO!");
        }
    
    }
    


    private static String valor(String linea) {
        return linea.substring(linea.indexOf(":") + 1).trim();
        //devuelve todo lo que hay despues de :
    }

    static String textoSimbolo(char c) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
