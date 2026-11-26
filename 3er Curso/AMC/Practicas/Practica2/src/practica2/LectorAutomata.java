package practica2;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.Scanner;

/**
 *
 * @author Laura
 */
public class LectorAutomata {
    public static Simulacion leerFichero(String ruta)throws Exception{
        try(BufferedReader br =new BufferedReader(new FileReader(ruta))){
            return leer(br);
        }
    }

    static Simulacion pedirTeclado(Scanner sc) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    private static Simulacion leer(BufferedReader br) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
