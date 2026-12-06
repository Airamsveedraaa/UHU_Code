package practica2;

import java.util.ArrayList;
import java.util.Collections;

/**
 * Automata Finito No Determinista (AFND), con transiciones lambda.
 *
 * quintupla M = (Q, Sigma, f, q0, F)
 * funcion de transicion: f : Q x (Sigma U {λ}) -> P(Q). Es decir:
 * con el mismo estado y simbolo se puede ir a VARIOS estados (o a ninguno)
 * hay transiciones λ, que cambian de estado sin leer ningun simbolo
 * macroestado: conjunto de estados en los que puede estar automata en un instante
 * Cadena se acepta si macroestado final contiene algun estado final.
 *
 * cada estado es un numero, macroestado se guarda como {@code ArrayList<Integer>}.
 *
 * @author Airam
 * @author Laura
 */
public class AFND implements Proceso {

    private ArrayList<String> estados = new ArrayList<>();                         //Q
    private int inicial = 0;                                                       //q0
    private ArrayList<Integer> estadosFinales = new ArrayList<>();                 //F
    private ArrayList<TransicionAFND> transiciones = new ArrayList<>();            //f con simbolo
    private ArrayList<TransicionLambda> transicionesLambda = new ArrayList<>();    //f con λ

    /**
     * Crea un AFND vacio. Los estados y las transiciones se van añadiendo despues
     */
    public AFND() {
    }

    /**
     * Añade un estado a Q, si no estaba ya.
     *
     * @param nombre nombre del estado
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
        return estados.indexOf(nombre);
    }

    /**
     * Nombre de un estado a partir de su numero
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
     * Añade un estado a F
     *
     * @param estado numero del estado
     */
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

    /**
     * Añade la transicion f(e1, simbolo) = e2. 
     * Si ya hubiera una transicion con ese origen y simbolo:se le añaden los nuevos destinos.
     *
     * @param e1      estado origen
     * @param simbolo simbolo que se lee
     * @param e2      estados destino
     */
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

    /**
     * Añade la transicion lambda f(e1, λ) = e2.
     *
     * @param e1 estado origen
     * @param e2 estados a los que se llega sin leer nada
     */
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

    /**
     * f(estado, simbolo) para un estado: los estados a los que se llega
     * consumiendo el simbolo, sin hacer todavia la λ-clausura.
     *
     * @param estado  estado de partida
     * @param simbolo simbolo leido
     * @return lista de destinos (vacia si no hay transicion)
     */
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

    /**
     * Transicion de un macroestado: partiendo del macroestado
     * Ei, el resultado de leer el simbolo a es Ei+1 = λ-clausura(E')
     * E': todos los estados a los que se llega con a desde alguno de los estados de Ei.
     *
     * @param macroestado conjunto de estados actual (Ei)
     * @param simbolo     simbolo leido
     * @return el nuevo macroestado (Ei+1)
     */
    public ArrayList<Integer> transicion(ArrayList<Integer> macroestado, char simbolo) {
        //resultado = E': se juntan los destinos de todos los estados del macroestado
        ArrayList<Integer> resultado = new ArrayList<>();
        for (int i = 0; i < macroestado.size(); i++) {
            int estado = macroestado.get(i);
            anadirSinRepetir(resultado, transicion(estado, simbolo));
        }
        //Al final se anaden los estados a los que se llega con λ desde E'
        return lambdaClausura(resultado);
    }

    /**
     * f(estado, λ): estados a los que se llega desde un estado con una
     * transicion lambda (sin encadenar varias, eso lo hace lambdaClausura).
     *
     * @param estado estado de partida
     * @return lista de destinos (vacia si no tiene transiciones λ)
     */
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

    /**
     * λ-clausura(P): el conjunto P mas todos los estados a los que se llega
     * desde P con transiciones λ, aunque haya que encadenar varias.
     *
     *   Viejos = Nuevos = P
     *   repetir
     *       Viejos = Nuevos
     *       Nuevos = Viejos U {q : f(p, λ) = q, p en Viejos}
     *   mientras Viejos != Nuevos
     *   λ-clausura(P) = Nuevos
     *
     * @param macroestado conjunto de estados P
     * @return la λ-clausura de P, ordenada
     */
    public ArrayList<Integer> lambdaClausura(ArrayList<Integer> macroestado) {
        //new ArrayList<>(lista) crea una copia, para no modificar la lista que nos pasan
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
     * Macroestado inicial: λ-clausura(q0). Antes de leer nada, el automata ya
     * puede estar en todos los estados a los que se llega con λ desde q0.
     *
     * @return el macroestado inicial
     */
    public ArrayList<Integer> macroestadoInicial() {
        ArrayList<Integer> inicio = new ArrayList<>();
        inicio.add(inicial);
        return lambdaClausura(inicio);
    }

    /**
     * true si el estado pertenece a F.
     *
     * @param estado numero del estado
     * @return true si es final
     */
    @Override
    public boolean esFinal(int estado) {
        return estadosFinales.contains(estado);
    }

    /**
     * true si el macroestado contiene algun estado final: basta con que uno de
     * los caminos posibles acabe en un estado final.
     *
     * @param macroestado conjunto de estados
     * @return true si alguno es final
     */
    public boolean esFinal(ArrayList<Integer> macroestado) {
        for (int i = 0; i < macroestado.size(); i++) {
            int estado = macroestado.get(i);
            if (esFinal(estado)) {
                return true;
            }
        }
        return false;
    }

    /**
     * true si la cadena pertenece al lenguaje del AFND.
     *
     * Se empieza en λ-clausura(q0), se hace la transicion del macroestado con
     * cada simbolo y al final se mira si el macroestado contiene algun estado final.
     * Si en algun momento el macroestado queda vacio ya no se puede aceptar.
     *
     * @param cadena cadena de entrada
     * @return true si se acepta
     */
    @Override
    public boolean reconocer(String cadena) {
        char[] simbolo = cadena.toCharArray();
        ArrayList<Integer> macroestado = macroestadoInicial();
        for (int i = 0; i < simbolo.length; i++) {
            macroestado = transicion(macroestado, simbolo[i]);
        }
        return esFinal(macroestado);
    }

    /**
     * Alfabeto de entrada (Sigma): los simbolos de las transiciones.
     * λ no cuenta, porque no es un simbolo del alfabeto sino la cadena vacia.
     *
     * @return los simbolos ordenados
     */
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

    /**
     * Cada casilla es un conjunto de estados ("-" si esta vacio), y hay una columna mas para λ.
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

    //Escribe una lista de estados como conjunto: {q0,q1}, o "-" si esta vacia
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

    /**
     * Muestra el automata con el mismo formato que los ficheros de entrada.
     *
     * @return el automata como texto
     */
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

    //Mete en "lista" los estados de "nuevos" que no estuvieran ya
    private void anadirSinRepetir(ArrayList<Integer> lista, ArrayList<Integer> nuevos) {
        for (int e : nuevos) {
            if (!lista.contains(e)) {
                lista.add(e);
            }
        }
    }
}
