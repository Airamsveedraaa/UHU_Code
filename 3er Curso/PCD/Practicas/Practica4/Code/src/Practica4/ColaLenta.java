/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Practica4;

/**
 * Clase ColaLenta que implementa los metodos de la interfaz ICola
 *
 * @author Airam
 */
public class ColaLenta implements ICola {

    private int head;
    private int tail;
    private int capacidad;
    private int numelementos;
    private Object[] datos;
    private CanvasCola canvas;

    /**
     * Constructor parametrizado de la clase cola
     *
     * @param elementos -> número de elementos que pueden almacenarse en el
     * array
     */
    public ColaLenta(int elementos, CanvasCola canvas) {

        this.capacidad = elementos;
        this.datos = new Object[this.capacidad];
        this.head = 0;
        this.tail = 0;
        this.numelementos = 0;
        this.canvas = canvas;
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
     * Método sincronizado para pruebas que intenta acolar un número en la cola
     * esperando retardos de 100 ms entre operaciones.
     *
     * @param elemento -> Objeto a acolar en la cola
     * @throws Exception si la cola esta llena lanza excepción
     */
    @Override
    public synchronized void acola(Object elemento) throws Exception {

        int intentos = 0;
        while (colallena() && intentos < 3) {
            System.out.println("Hilo " + Thread.currentThread().threadId()
                    + ": cola llena, espero hueco (intento " + (intentos + 1)
                    + " de 3)");
            //Mientras la cola este llena y no haya llegado a 3 intentos espera e incrementa en 1 el numero de intentos
            wait();
            intentos++;

            System.out.println("Hilo " + Thread.currentThread().threadId()
                    + ": despierto, vuelvo a intentarlo");
        }
        if (!colallena()) {
            //Si sale del bucle while, comprobamos si es porque hay hueco en la cola
            //de ser así, inserta el elemento
            this.datos[this.tail] = elemento;
            Thread.sleep(100);

            this.numelementos++;
            Thread.sleep(100);

            this.tail = (this.tail + 1) % this.capacidad;
            Thread.sleep(100);

            canvas.representar(this.datos, this.head, this.tail, this.numelementos);
            notifyAll(); //al terminar avisa a todos los hilos productores para que intenten insertar
        } else {
            //Si sale del bucle while y no es por un hueco en la cola indicara que ha gastado sus 3 intentos
            //avisa de que desiste y lanza excepcion de cola llena
            canvas.avisa("COLA LLENA");
            throw new Exception("COLA LLENA");

        }

    }

    /**
     * Método sincronizado para pruebas que intenta desacolar un número de la
     * cola esperando retardos de 100 ms entre operaciones
     *
     * @return el Objeto que se ha desacolado de la cola
     * @throws Exception si la cola esta vacia lanza excepción
     */
    @Override
    public synchronized Object desacola() throws Exception {

        Object devolver;
        int intentos = 0;
        while (colavacia() && intentos < 3) {
            //mientras la cola este vacia y lleve menos de 3 intentos espera e incrementa el numero de intentos
            System.out.println("Hilo " + Thread.currentThread().threadId()
                    + ": cola vacia, espero elemento (intento " + (intentos + 1)
                    + " de 3)");
            wait();
            intentos++;

            System.out.println("Hilo " + Thread.currentThread().threadId()
                    + ": despierto, vuelvo a intentarlo");
        }
        if (!colavacia()) {
            //si sale del while, comprobar que es porque la cola tiene elementos a desacolar
            //si es asi, desacola
            devolver = this.datos[this.head];
            Thread.sleep(100);

            this.datos[this.head] = null;
            Thread.sleep(100);

            this.head = (this.head + 1) % this.capacidad;
            Thread.sleep(100);

            this.numelementos--;
            Thread.sleep(100);

            canvas.representar(this.datos, this.head, this.tail, this.numelementos);
            notifyAll(); //y al acabar avisa a todos los hilos para que despierten y sigan la ejecucion
        } else {
            //si sale del while y no es porque haya elementos a desacolar quiere decir que ha agotado intentos
            //avisa de que desiste y lanza excepcion
            canvas.avisa("COLA VACIA");
            throw new Exception("COLA VACIA");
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
