package practica2;

import java.util.ArrayList;
import java.util.Collections;

/**
 * Automata Finito Determinista (AFD).
 *
 * Un AFD es la quintupla M = (Q, Sigma, f, q0, F) del tema 5.
 * Q (estados): la lista "estados"
 * Sigma (alfabeto): no se guarda, se saca de los simbolos de las transiciones (getAlfabeto)
 * f (funcion de transicion): la lista "transiciones". En un AFD es f : Q x Sigma -> Q,
 *     es decir, con un estado y un simbolo se va a un unico estado (o a ninguno)
 * q0 (estado inicial)
 * F (estados finales)
 *
 * Determinista: desde cada estado, con cada simbolo, hay como
 * mucho una transicion: solo hay un camino posible para cada cadena.
 *
 * Los estados tienen un nombre cualquiera, pero por dentro cada estado es un
 * numero: su posicion en la lista "estados"
 *
 * @author Airam
 * @author Laura
 */
public class AFD implements Proceso {

    private ArrayList<String> estados = new ArrayList<>();               //Q: nombres de los estados
    private int inicial = 0;                                             //q0: numero del estado inicial
    private ArrayList<Integer> estadosFinales = new ArrayList<>();       //F: numeros de los estados finales
    private ArrayList<TransicionAFD> transiciones = new ArrayList<>();   //f: las transiciones

    /**
     * Crea un AFD vacio. Los estados y las transiciones se van añadiendo despues
     * (lo hace LectorAutomata al leer el fichero).
     */
    public AFD() {
    }

    /**
     * Añade un estado a Q si no estaba.
     *
     * @param nombre nombre del estado (q0, A, par...)
     */
    public void agregarEstado(String nombre) {
        if (!estados.contains(nombre)) {
            estados.add(nombre);
        }
    }

    /**
     * Numero de un estado a partir de su nombre.
     *
     * @param nombre nombre del estado
     * @return su posicion en la lista, o -1 si no existe
     */
    public int numeroEstado(String nombre) {
        //indexOf devuelve la posicion del nombre en la lista, o -1 si no esta
        return estados.indexOf(nombre);
    }

    /**
     * Nombre de un estado a partir de su numero.
     *
     * @param estado numero del estado
     * @return su nombre
     */
    public String nombreEstado(int estado) {
        return estados.get(estado);
    }

    public ArrayList<String> getEstados() {
        return estados;
    }

    public void setInicial(int estado) {
        inicial = estado;
    }

    public int getInicial() {
        return inicial;
    }

    /**
     * Añade un estado a F.
     *
     * @param estado numero del estado
     */
    public void agregarFinal(int estado) {
        if (!estadosFinales.contains(estado)) {
            estadosFinales.add(estado);
        }
    }

    public ArrayList<TransicionAFD> getTransiciones() {
        return transiciones;
    }

    /**
     * Añade la transicion f(e1, simbolo) = e2.
     *
     * @param e1      estado origen
     * @param simbolo simbolo que se lee
     * @param e2      estado destino
     * @throws Exception si ya existe una transicion desde e1 con ese simbolo (no sería determinista)
     */
    public void agregarTransicion(int e1, char simbolo, int e2) throws Exception {
        if (transicion(e1, simbolo) != -1) {
            throw new Exception("El AFD no puede tener dos transiciones desde " + nombreEstado(e1)
                    + " con el simbolo " + LectorAutomata.textoSimbolo(simbolo));
        }
        transiciones.add(new TransicionAFD(e1, simbolo, e2));
    }

    /**
     * Funcion de transicion f(estado, simbolo).
     *
     * Si no hay transicion, el automata pasa al estado muerto: la cadena ya no
     * se puede aceptar, se representa con -1.
     *
     * @param estado  estado actual
     * @param simbolo simbolo leido
     * @return el estado destino, o -1 si no hay transicion (estado muerto)
     */
    public int transicion(int estado, char simbolo) {
        for (int i = 0; i < transiciones.size(); i++) {
            TransicionAFD t = transiciones.get(i);
            if (t.getOrigen() == estado && t.getSimbolo() == simbolo) {
                return t.getDestino();
            }
        }
        return -1;
    }

    /**
     * true si el estado pertenece a F.
     *
     * @param estado numero del estado
     * @return true si es final
     */
    @Override
    public boolean esFinal(int estado) {
        //contains mira si el numero esta en la lista de finales
        return estadosFinales.contains(estado);
    }

    /**
     * true si la cadena pertenece al lenguaje del AFD.
     *
     * la cadena se ACEPTA si el estado en el
     * que queda al terminal es final y se RECHAZA si no.
     *
     * @param cadena cadena de entrada
     * @return true si se acepta
     */
    @Override
    public boolean reconocer(String cadena) {
        //toCharArray convierte el String en un array con sus caracteres
        char[] simbolo = cadena.toCharArray();
        int estado = inicial;
        for (int i = 0; i < simbolo.length; i++) {
            estado = transicion(estado, simbolo[i]);
            //Si no hay transicion se va al estado muerto y ya no puede aceptar
            if (estado == -1) {
                return false;
            }
        }
        return esFinal(estado);
    }

    /**
     * Alfabeto de entrada (Sigma): los simbolos que aparecen en las transiciones.
     *
     * @return los simbolos ordenados
     */
    public ArrayList<Character> getAlfabeto() {
        //Character es la version "objeto" de char, para poder guardarlo en un ArrayList
        ArrayList<Character> alfabeto = new ArrayList<>();
        for (int i = 0; i < transiciones.size(); i++) {
            //get(i) = la transicion que esta en la posicion i
            TransicionAFD t = transiciones.get(i);
            if (!alfabeto.contains(t.getSimbolo())) {
                alfabeto.add(t.getSimbolo());
            }
        }
        //Ordena los simbolos para que la tabla salga siempre en el mismo orden
        Collections.sort(alfabeto);
        return alfabeto;
    }

    /**
     * Tabla de transiciones: filas = estados, columnas = simbolos,
     * y en cada casilla f(estado, simbolo). 
     * Las casillas vacias ("-") son transiciones al estado muerto.
     *
     * @return la tabla como texto
     */
    public String tablaTransiciones() {
        ArrayList<Character> alfabeto = getAlfabeto();

        ArrayList<String> columnas = new ArrayList<>();
        for (int i = 0; i < alfabeto.size(); i++) {
            char c = alfabeto.get(i);
            columnas.add(LectorAutomata.simboloSinComillas(c));
        }

        String[] filas = new String[estados.size()];
        String[][] celdas = new String[estados.size()][alfabeto.size()];
        for (int e = 0; e < estados.size(); e++) {
            filas[e] = TablaTransiciones.tituloFila(nombreEstado(e), e == inicial, esFinal(e));
            for (int s = 0; s < alfabeto.size(); s++) {
                int destino = transicion(e, alfabeto.get(s));
                if (destino == -1) {
                    celdas[e][s] = "-";
                } else {
                    celdas[e][s] = nombreEstado(destino);
                }
            }
        }
        return TablaTransiciones.escribir(columnas, filas, celdas);
    }

    /**
     * Muestra el automata con el mismo formato que los ficheros de entrada.
     *
     * @return el automata como texto
     */
    @Override
    public String toString() {
        String texto = "TIPO: AFD\n";

        texto += "ESTADOS:";
        for (int i = 0; i < estados.size(); i++) {
            texto += " " + estados.get(i);
        }

        texto += "\nINICIAL: " + nombreEstado(inicial) + "\n";

        texto += "FINALES:";
        for (int i = 0; i < estadosFinales.size(); i++) {
            int f = estadosFinales.get(i);
            texto += " " + nombreEstado(f);
        }

        texto += "\nTRANSICIONES:\n";
        for (int i = 0; i < transiciones.size(); i++) {
            TransicionAFD t = transiciones.get(i);
            texto += nombreEstado(t.getOrigen()) + " " + LectorAutomata.textoSimbolo(t.getSimbolo())
                    + " " + nombreEstado(t.getDestino()) + "\n";
        }
        texto += "FIN";
        return texto;
    }
}
