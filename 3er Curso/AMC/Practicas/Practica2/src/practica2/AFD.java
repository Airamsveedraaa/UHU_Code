package practica2;

import java.util.ArrayList;
import java.util.Collections;

/**
 * Automata Finito Determinista.
 *
 * Los estados tienen un nombre cualquier, por dentro cada estado es un numero:
 * su posicion en la lista "estados".
 *
 * @author Airam
 * @author Laura
 */
public class AFD implements Proceso {

    private ArrayList<String> estados = new ArrayList<>();
    private int inicial = 0;
    private ArrayList<Integer> estadosFinales = new ArrayList<>();
    private ArrayList<TransicionAFD> transiciones = new ArrayList<>();

    public AFD() {
    }

    public void agregarEstado(String nombre) {
        if (!estados.contains(nombre)) {
            estados.add(nombre);
        }
    }

    public int numeroEstado(String nombre) {
        return estados.indexOf(nombre);
    }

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

    public void agregarFinal(int estado) {
        if (!estadosFinales.contains(estado)) {
            estadosFinales.add(estado);
        }
    }

    public ArrayList<TransicionAFD> getTransiciones() {
        return transiciones;
    }

    //Si ya habia una transicion con ese origen y ese simbolo no seria determinista, asi que da error.    
    public void agregarTransicion(int e1, char simbolo, int e2) throws Exception {
        if (transicion(e1, simbolo) != -1) {
            throw new Exception("El AFD no puede tener dos transiciones desde " + nombreEstado(e1)
                    + " con el simbolo " + LectorAutomata.textoSimbolo(simbolo));
        }
        transiciones.add(new TransicionAFD(e1, simbolo, e2));
    }

    //Dado un estado y un simbolo devuelve el estado destino, -1 si no existe esa transicion (estado muerto).
    public int transicion(int estado, char simbolo) {
        for (int i = 0; i < transiciones.size(); i++) {
            TransicionAFD t = transiciones.get(i);
            if (t.getOrigen() == estado && t.getSimbolo() == simbolo) {
                return t.getDestino();
            }
        }
        return -1;
    }

    @Override
    public boolean esFinal(int estado) {
        return estadosFinales.contains(estado);
    }

    //true si la cadena pertenece al lenguaje del AFD.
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

    //Alfabeto de entrada: los simbolos que aparecen en las transiciones.
    public ArrayList<Character> getAlfabeto() {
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

    //Tabla de transiciones como en el tema 5: filas = estados, columnas = simbolos.
    //Las casillas vacias ("-") son transiciones al estado muerto.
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
