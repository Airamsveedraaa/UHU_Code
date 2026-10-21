/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ejemplop4;

/**
 *
 * @author Airam
 */
public class Ordenador {

    private int turno;

    public Ordenador(int turno) {
        this.turno = turno;
    }

    public synchronized void cogerTurno(int id) {
        //siempre con while para que despues del wait compruebe si tengo que seguir o no
        while(turno != id)try {
            wait(); //espero a que el turno me toque para cogerlo, wait en bloque sincronizado siempre
        } catch (InterruptedException ex) {
        }
    }

    public synchronized void pasarTurno() {
        turno = (turno+1) % 5;
        //avisar al proximo de que le toca mediante notify
        notifyAll(); //avisa a un hilo en espera en wait, notifyAll despierta a todos para que en orden sigan la sincronizacion
        
        //En practica, el productor intenta 3 veces meter numeros, si no consigue el turno en 3 intentos se va al carajo y no sigue
        //Cada vez que me despierten sumo 1 al num de intentos
    }

}
