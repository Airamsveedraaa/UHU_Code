/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package ejemplop5;

/**
 *
 * @author Airam
 */
public class EjemploP5 {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
    }
    //de 4 puntos de ventas, 2 en efectivo y tarjeta
    // clientes que pagan con efectivo solo, y otros que pagan con tarjeta o efectivo
    //los de efectivo tienen prioridad total en sus puntos de venta
    //tarjeta entrara a estos puntos de venta siempre y cuando no haya efectivos
    //efectivos mediante hilos heredereos de thread
    //tarjeta extiende runnable
    //Generador sera el main con el frame y el canvas, lanza un array de 50 y espera a los 50
    //tarjeta con su run, va a querer pagar a secas, depende de que haya huecos, y si el punto es de efectivo que ademas no hayan efectivos esperando
    //primera aproximacion, sin prioridades, si hay sitio paga y listo
    //En frame creo canvas, luego puntodeventa para mandarle el canvas
    //creo hilos
    //espero hilos
    //acabo y me largo
    //el canvas tendra las colas (2 arrays de cubos pa dibujar) y mete/saca monigotes
    //los numeros a pintar se guardaran en arraylist
}
