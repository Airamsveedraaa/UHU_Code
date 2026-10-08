/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Practica2;

/**
 * Clase Cola que implementa los metodos de la interfaz ICola
 *
 * @author Airam
 */
public class Cola implements ICola {

    private int head;
    private int tail;
    private int capacidad;
    private int numelementos;
    private Object[] datos;

    /**
     * Constructor parametrizado de la clase cola
     *
     * @param elementos -> capacidad del array en resumidas cuentas
     */
    public Cola(int elementos) {

        this.capacidad = elementos;
        this.datos = new Object[this.capacidad];
        this.head = 0;
        this.tail = 0;
        this.numelementos = 0;
    }

    /**
     * Devuelve el número de elementos efectivos de la cola
     *
     * @return número de elementos efectivos en la cola
     */
    @Override
    public int getNum() {
        return this.numelementos;
    }

    /**
     * Intenta acolar un elemento en la cola
     *
     * @param elemento -> Objeto a acolar en la cola
     * @throws Exception si la cola esta llena lanza excepción
     */
    @Override
    public void acola(Object elemento) throws Exception {

        if (colallena()) {
            throw new Exception("Cola llena");
        } else {
            this.datos[this.tail] = elemento;
            this.numelementos++;
            this.tail = (this.tail + 1) % this.capacidad;
        }

    }

    /**
     * Intenta desacolar el primer elemento de la cola
     *
     * @return el Objeto que se ha desacolado de la cola
     * @throws Exception si la cola esta vacia lanza excepción
     */
    @Override
    public Object desacola() throws Exception {

        Object devolver;
        if (colavacia()) {
            throw new Exception("Cola vacia");
        } else {
            devolver = this.datos[this.head];
            this.datos[this.head]=null;
            this.head = (this.head + 1) % this.capacidad;
            this.numelementos--;
        }

        return devolver;
    }

    /**
     * Intenta devolver el primer elemento de la cola, el head
     *
     * @return primer elemento de la cola si existiese uno
     * @throws Exception si la cola esta vacía
     */
    @Override
    public Object primero() throws Exception {

        if (colavacia()) {
            throw new Exception("Cola vacia, no existe primero");
        } else {
            return this.datos[this.head];
        }
    }

    /**
     * Comprueba si la cola esta vacía
     *
     * @return true si esta vacía, false en caso contrario
     */
    private boolean colavacia() {

        return this.numelementos == 0;
    }

    /**
     * Devuelve si la cola esta llena
     *
     * @return true si esta llena, false en caso contrario
     */
    private boolean colallena() {

        return this.numelementos == this.capacidad;

    }

}
