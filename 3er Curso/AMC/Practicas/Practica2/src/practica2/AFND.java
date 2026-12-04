package practica2;

import java.util.ArrayList;
import java.util.Collections;

/**
 * Automata Finito No Determinista (con transiciones lambda).
 *
 * Igual que en el AFD, cada estado es un numero (su posicion en la lista
 * "estados"). Un macroestado es un conjunto de estados: se guarda como
 * ArrayList<Integer>.
 *
 * @author Airam
 * @author Laura
 */
public class AFND implements Proceso {

    private ArrayList<String> estados = new ArrayList<>();
    private int inicial = 0;
    private ArrayList<Integer> estadosFinales = new ArrayList<>();
    private ArrayList<TransicionAFND> transiciones = new ArrayList<>();
    private ArrayList<TransicionLambda> transicionesLambda = new ArrayList<>();

    public AFND() {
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

    public ArrayList<TransicionAFND> getTransiciones() {
        return transiciones;
    }

    public ArrayList<TransicionLambda> getTransicionesLambda() {
        return transicionesLambda;
    }

    public void agregarTransicion(int e1, char simbolo, ArrayList<Integer> e2) {
        for (int i = 0; i < transiciones.size(); i++) {
            TransicionAFND t = transiciones.get(i);
            if (t.getOrigen() == e1 && t.getSimbolo() == simbolo) {
                anadirSinRepetir(t.getDestinos(), e2);
                return;
            }
        }
        transiciones.add(new TransicionAFND(e1, simbolo, e2));
    }

    public void agregarTransicionLambda(int e1, ArrayList<Integer> e2) {
        for (int i = 0; i < transicionesLambda.size(); i++) {
            TransicionLambda t = transicionesLambda.get(i);
            if (t.getOrigen() == e1) {
                anadirSinRepetir(t.getDestinos(), e2);
                return;
            }
        }
        transicionesLambda.add(new TransicionLambda(e1, e2));
    }

    // Estados a los que se llega desde un estado consumiendo el simbolo (sin lambda-clausura).   
    public ArrayList<Integer> transicion(int estado, char simbolo) {
        ArrayList<Integer> destinos = new ArrayList<>();
        for (int i = 0; i < transiciones.size(); i++) {
            TransicionAFND t = transiciones.get(i);
            if (t.getOrigen() == estado && t.getSimbolo() == simbolo) {
                anadirSinRepetir(destinos, t.getDestinos());
            }
        }
        return destinos;
    }

    // Transicion de un macroestado con un simbolo:
    //se juntan los destinos de todos sus estados y al final se hace la lambda-clausura.  
    public ArrayList<Integer> transicion(ArrayList<Integer> macroestado, char simbolo) {
        ArrayList<Integer> resultado = new ArrayList<>();
        for (int i = 0; i < macroestado.size(); i++) {
            int estado = macroestado.get(i);
            anadirSinRepetir(resultado, transicion(estado, simbolo));
        }
        return lambdaClausura(resultado);
    }

    //Estados a los que se llega desde un estado con UNA transicion lambda.
    public ArrayList<Integer> transicionLambda(int estado) {
        ArrayList<Integer> destinos = new ArrayList<>();
        for (int i = 0; i < transicionesLambda.size(); i++) {
            TransicionLambda t = transicionesLambda.get(i);
            if (t.getOrigen() == estado) {
                anadirSinRepetir(destinos, t.getDestinos());
            }
        }
        return destinos;
    }

    //Lambda-clausura: el macroestado mas todos los estados a los que se llega
    //con transiciones lambda (aunque haya que encadenar varias).
    public ArrayList<Integer> lambdaClausura(ArrayList<Integer> macroestado) {
        ArrayList<Integer> nuevos = new ArrayList<>(macroestado);
        ArrayList<Integer> viejos;

        do {
            viejos = new ArrayList<>(nuevos);
            //añadir estados a los que se llega con una lambda desde algun estado de viejos
            for (int i = 0; i < viejos.size(); i++) {
                int p = viejos.get(i);
                ArrayList<Integer> destinos = transicionLambda(p);
                //j y no i, porque este for va dentro del otro y cada uno necesita su propio contador
                for (int j = 0; j < destinos.size(); j++) {
                    int q = destinos.get(j);
                    if (!nuevos.contains(q)) {
                        nuevos.add(q);
                    }
                }
            }
            //Como solo se añaden estados, si el tamaño no cambia es que Viejos = Nuevos y se termina
        } while (nuevos.size() != viejos.size());

        //Collections.sort ordena la lista de menor a mayor, para que se muestre siempre igual
        Collections.sort(nuevos);
        return nuevos;
    }

    /**
     * Macroestado inicial: lambda-clausura del estado inicial.
     */
    public ArrayList<Integer> macroestadoInicial() {
        ArrayList<Integer> inicio = new ArrayList<>();
        inicio.add(inicial);
        return lambdaClausura(inicio);
    }

    //true si estado es un estado final.
    @Override
    public boolean esFinal(int estado) {
        return estadosFinales.contains(estado);
    }

    //true si el macroestado contiene algun estado final.
    public boolean esFinal(ArrayList<Integer> macroestado) {
        for (int i = 0; i < macroestado.size(); i++) {
            int estado = macroestado.get(i);
            if (esFinal(estado)) {
                return true;
            }
        }
        return false;
    }

    //true si la cadena pertenece al lenguaje del AFND.   
    @Override
    public boolean reconocer(String cadena) {
        char[] simbolo = cadena.toCharArray();
        ArrayList<Integer> macroestado = macroestadoInicial();
        for (int i = 0; i < simbolo.length; i++) {
            macroestado = transicion(macroestado, simbolo[i]);
        }
        return esFinal(macroestado);
    }

    public ArrayList<Character> getAlfabeto() {
        ArrayList<Character> alfabeto = new ArrayList<>();
        for (int i = 0; i < transiciones.size(); i++) {
            TransicionAFND t = transiciones.get(i);
            if (!alfabeto.contains(t.getSimbolo())) {
                alfabeto.add(t.getSimbolo());
            }
        }
        Collections.sort(alfabeto);
        return alfabeto;
    }

    //Cada casilla es un conjunto de estados, "-" si esta vacia.
    public String tablaTransiciones() {
        ArrayList<Character> alfabeto = getAlfabeto();

        ArrayList<String> columnas = new ArrayList<>();
        for (int i = 0; i < alfabeto.size(); i++) {
            char c = alfabeto.get(i);
            columnas.add(LectorAutomata.simboloSinComillas(c));
        }
        columnas.add("lambda");

        String[] filas = new String[estados.size()];
        String[][] celdas = new String[estados.size()][columnas.size()];
        for (int e = 0; e < estados.size(); e++) {
            filas[e] = TablaTransiciones.tituloFila(nombreEstado(e), e == inicial, esFinal(e));
            for (int s = 0; s < alfabeto.size(); s++) {
                celdas[e][s] = conjunto(transicion(e, alfabeto.get(s)));
            }
            //Ultima columna: transiciones lambda
            celdas[e][alfabeto.size()] = conjunto(transicionLambda(e));
        }
        return TablaTransiciones.escribir(columnas, filas, celdas);
    }

    private String conjunto(ArrayList<Integer> lista) {
        if (lista.isEmpty()) {
            return "-";
        }
        Collections.sort(lista);
        String texto = "{";
        for (int i = 0; i < lista.size(); i++) {
            if (i > 0) {
                texto += ",";
            }
            texto += nombreEstado(lista.get(i));
        }
        return texto + "}";
    }

    @Override
    public String toString() {
        String texto = "TIPO: AFND\n";

        texto += "ESTADOS:";
        for (String e : estados) {
            texto += " " + e;
        }

        texto += "\nINICIAL: " + nombreEstado(inicial) + "\n";

        texto += "FINALES:";
        for (int f : estadosFinales) {
            texto += " " + nombreEstado(f);
        }

        texto += "\nTRANSICIONES:\n";
        for (TransicionAFND t : transiciones) {
            texto += nombreEstado(t.getOrigen()) + " " + LectorAutomata.textoSimbolo(t.getSimbolo());
            for (int d : t.getDestinos()) {
                texto += " " + nombreEstado(d);
            }
            texto += "\n";
        }

        texto += "TRANSICIONES LAMBDA:\n";
        for (int i = 0; i < transicionesLambda.size(); i++) {
            TransicionLambda t = transicionesLambda.get(i);
            texto += nombreEstado(t.getOrigen());
            for (int j = 0; j < t.getDestinos().size(); j++) {
                int d = t.getDestinos().get(j);
                texto += " " + nombreEstado(d);
            }
            texto += "\n";
        }
        texto += "FIN";
        return texto;
    }

    //Mete en "lista" los estados de "nuevos" que no estuvieran ya (un conjunto no tiene repetidos)
    private void anadirSinRepetir(ArrayList<Integer> lista, ArrayList<Integer> nuevos) {
        for (int e : nuevos) {
            if (!lista.contains(e)) {
                lista.add(e);
            }
        }
    }
}
