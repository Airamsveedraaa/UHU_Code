/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ejemplop4;

/**
 *
 * @author Airam
 */
public class Hilo extends Thread {

    private int id;
    private Ordenador o;
    
    public Hilo(int id, Ordenador o) {
        this.id = id;
        this.o = o;
    }

    @Override
    public void run() {
        for (int i = 0; i < 5; i++) {
            //esperar a que me toque el turno
            o.cogerTurno(id); //intentar coger el turno, si sale tiene el turno
            System.out.println("Soy el hilo : " + id);
            //correr el turno
            o.pasarTurno(); //sumar 1 al turno para pasarlo al siguiente
        }
    }

}
