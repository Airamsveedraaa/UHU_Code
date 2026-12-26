package practica2;

import java.util.ArrayList;

/**
 * Lleva la simulacion de una cadena en el automata cargado (AFD o AFND).
 * La usan el menu de texto y la ventana, asi los dos modos hacen exactamente lo mismo.
 *
 * El estado actual se guarda siempre como una lista de estados, para simular
 * los dos tipos con el mismo codigo:
 * AFD: una lista con un solo estado, o vacia si esta en el estado muerto
 * AFND: el macroestado
 *
 * @author Airam
 * @author Laura
 */
  

    public class Simulacion {

        //Solo uno de los dos tiene valor, el otro se queda en null
        private AFD afd = null;
        private AFND afnd = null;

        private String cadena = "";    //cadena que se esta simulando
        private int posicion = 0; //cuantos simbolos se han leido ya

        private ArrayList<Integer> actual = new ArrayList<>();     //estado(s) en los que esta ahora
        private ArrayList<Integer> anterior = new ArrayList<>();   //estado(s) antes del ultimo paso
        private char ultimoSimbolo;                                //simbolo leido en el ultimo paso
        private boolean hayPaso = false;                           //false hasta el primer paso (para el dibujo)

        /**
         * Simulacion de un AFD.
         *
         * @param afd el automata
         */
        public Simulacion(AFD afd) {
            this.afd = afd;
        }

        /**
         * Simulacion de un AFND.
         *
         * @param afnd el automata
         */
        public Simulacion(AFND afnd) {
            this.afnd = afnd;
        }

        //true si el automata cargado es un AFD (si no, es un AFND)
        boolean esAFD() {
            return afd != null;
        }

        /**
         * Pone el automata en su estado inicial para empezar a leer la cadena:
         * q0 en el AFD y λ-clausura(q0) en el AFND.
         *
         * @param cadena cadena de entrada
         */
        void empezar(String cadena) {
            this.cadena = cadena;
            posicion = 0;
            hayPaso = false;
            anterior = new ArrayList<>();
            if (esAFD()) {
                actual = new ArrayList<>();
                actual.add(afd.getInicial());
            } else {
                actual = afnd.macroestadoInicial();
            }
        }

        /**
         * true si ya se han leido todos los simbolos de la cadena.
         *
         * @return true si ha terminado
         */
        public boolean terminada() {
            return posicion >= cadena.length();
        }

        /**
         * Lee el siguiente simbolo, hace la transicion y devuelve una linea
         * explicando el paso
         *
         * @return el texto del paso
         */
        public String paso() {
            //charAt(posicion) = el simbolo que toca leer
            char c = cadena.charAt(posicion);
            anterior = actual;
            if (esAFD()) {
                actual = new ArrayList<>();
                //Si ya estaba en el estado muerto (lista vacia) se queda ahi: del estado muerto no se sale
                if (!anterior.isEmpty()) {
                    int destino = afd.transicion(anterior.get(0), c);
                    if (destino != -1) {
                        actual.add(destino);
                    }
                }
            } else {
                //AFND: transicion del macroestado (destinos con c + λ-clausura)
                actual = afnd.transicion(anterior, c);
            }
            ultimoSimbolo = c;
            hayPaso = true;
            posicion++;

            String texto = "Paso " + posicion + ": " + nombres(anterior) + " --"
                    + LectorAutomata.textoSimbolo(c) + "--> " + nombres(actual);

            //Si hay estados a los que se ha llegado solo por λ, se avisa de que se ha hecho la clausura
            if (!esAFD() && hayLambdas()) {
                texto += " (con lambda-clausura)";
            }

            //Un simbolo que no esta en Sigma no tiene ninguna transicion: lleva al estado muerto
            if (!getAlfabeto().contains(c)) {
                texto += " (" + LectorAutomata.textoSimbolo(c) + " no pertenece al alfabeto)";
            }
            return texto;
        }

        /**
         * true si la cadena se acepta en el estado actual: en el AFD si el estado
         * es final, en el AFND si el macroestado contiene algun estado final.
         *
         * @return true si se acepta
         */
        public boolean aceptada() {
            if (esAFD()) {
                return !actual.isEmpty() && afd.esFinal(actual.get(0));
            } else {
                return afnd.esFinal(actual);
            }
        }

        /**
         * Primera linea de la simulacion: la cadena y el estado (o macroestado) inicial.
         *
         * @return el texto
         */
        public String textoInicio() {
            String texto = "Cadena: \"" + cadena + "\"\n";
            if (esAFD()) {
                texto += "Estado inicial: " + nombres(actual);
            } else {
                texto += "Macroestado inicial = lambda-clausura(" + afnd.nombreEstado(afnd.getInicial())
                        + ") = " + nombres(actual);
            }
            return texto;
        }

        /**
         * Ultima linea de la simulacion: donde termina y si la cadena se ACEPTA o se RECHAZA.
         *
         * @return el texto
         */
        public String textoResultado() {
            if (aceptada()) {
                return "Termina en " + nombres(actual) + " -> cadena ACEPTADA";
            } else {
                return "Termina en " + nombres(actual) + " -> cadena RECHAZADA";
            }
        }

        /**
         * Simula toda la cadena de una vez y devuelve todos los pasos.
         * Al final llama tambien a reconocer() del automata, para comprobar que
         * la simulacion paso a paso y reconocer() dan el mismo resultado.
         *
         * @param cadena cadena de entrada
         * @return todos los pasos y el resultado
         */
        public String simularTodo(String cadena) {
            empezar(cadena);
            String texto = textoInicio() + "\n";
            while (!terminada()) {
                texto += paso() + "\n";
            }
            texto += textoResultado() + "\n";

            boolean reconocida;
            if (esAFD()) {
                reconocida = afd.reconocer(cadena);
            } else {
                reconocida = afnd.reconocer(cadena);
            }
            texto += "reconocer(\"" + cadena + "\") = " + reconocida;
            return texto;
        }

        //Nombres de una lista de estados. AFD: "q1" (o "estado muerto"). AFND: "{q0, q1}"
        private String nombres(ArrayList<Integer> lista) {
            if (esAFD()) {
                if (lista.isEmpty()) {
                    return "estado muerto";
                }
                return afd.nombreEstado(lista.get(0));
            }
            String texto = "{";
            for (int i = 0; i < lista.size(); i++) {
                if (i > 0) {
                    texto += ", ";
                }
                texto += afnd.nombreEstado(lista.get(i));
            }
            return texto + "}";
        }

        //true si en el ultimo paso se ha llegado a algun estado solo por una transicion λ
        private boolean hayLambdas() {
            for (int i = 0; i < actual.size(); i++) {
                int d = actual.get(i);
                boolean conSimbolo = false;
                for (int j = 0; j < anterior.size(); j++) {
                    int o = anterior.get(j);
                    if (afnd.transicion(o, ultimoSimbolo).contains(d)) {
                        conSimbolo = true;
                    }
                }
                if (!conSimbolo) {
                    return true;
                }
            }
            return false;
        }

        /**
         * Alfabeto de entrada (Sigma) del automata.
         *
         * @return los simbolos
         */
        public ArrayList<Character> getAlfabeto() {
            if (esAFD()) {
                return afd.getAlfabeto();
            }
            return afnd.getAlfabeto();
        }

        /**
         * Describe el automata: la quintupla M = (Q, Sigma, f, q0, F)
         * y la tabla de transiciones, que es la funcion f.
         *
         * @return la descripcion
         */
        public String descripcion() {
            String texto;
            if (esAFD()) {
                texto = "AFD M = (Q, Sigma, f, q0, F)\n";
            } else {
                texto = "AFND M = (Q, Sigma, f, q0, F)\n";
            }

            texto += "Q (estados) = {";
            for (int i = 0; i < getEstados().size(); i++) {
                if (i > 0) {
                    texto += ", ";
                }
                texto += getEstados().get(i);
            }

            texto += "}\n";
            texto += "Sigma (alfabeto) = {";
            ArrayList<Character> alfabeto = getAlfabeto();
            for (int i = 0; i < alfabeto.size(); i++) {
                if (i > 0) {
                    texto += ", ";
                }
                texto += LectorAutomata.simboloSinComillas(alfabeto.get(i));
            }
            texto += "}\n";
            texto += "q0 (inicial) = " + getEstados().get(getInicial()) + "\n";
            texto += "F (finales) = {";
            boolean primero = true;
            for (int i = 0; i < getEstados().size(); i++) {
                if (esFinal(i)) {
                    if (!primero) {
                        texto += ", ";
                    }
                    texto += getEstados().get(i);
                    primero = false;
                }
            }
            texto += "}\n\n";

            texto += "Tabla de transiciones (f):\n";
            if (esAFD()) {
                texto += afd.tablaTransiciones();
                texto += "(\"-\" = transicion al estado muerto)";
            } else {
                texto += afnd.tablaTransiciones();
            }
            return texto;
        }

    //PARA EL DIBUJO

    /**
     * Nombres de los estados (Q).
     *
     * @return lista de nombres
     */
    public ArrayList<String> getEstados() {
        if (esAFD()) {
            return afd.getEstados();
        }
        return afnd.getEstados();
    }

    /**
     * Numero del estado inicial (q0).
     *
     * @return el estado inicial
     */
    public int getInicial() {
        if (esAFD()) {
            return afd.getInicial();
        }
        return afnd.getInicial();
    }

    /**
     * true si el estado es final.
     *
     * @param estado numero del estado
     * @return true si pertenece a F
     */
    public boolean esFinal(int estado) {
        if (esAFD()) {
            return afd.esFinal(estado);
        }
        return afnd.esFinal(estado);
    }

    /**
     * Estado(s) en los que esta ahora el automata (para pintarlos en amarillo).
     *
     * @return lista de estados actuales
     */
    public ArrayList<Integer> getActual() {
        return actual;
    }

    /**
     * Cadena que se esta simulando.
     *
     * @return la cadena
     */
    public String getCadena() {
        return cadena;
    }

    /**
     * Lo que hay que escribir en cada flecha del dibujo:
     * etiquetas[o][d] = simbolos que van de o a d separados por comas
     * o null si no hay flecha. Las transiciones λ se escriben como "λ".
     *
     * @return la tabla de etiquetas
     */
        public String[][] getEtiquetas() {
        int n = getEstados().size();
        String[][] etiquetas = new String[n][n];   //empieza todo a null

        if (esAFD()) {
            ArrayList<TransicionAFD> transiciones = afd.getTransiciones();
            for (int i = 0; i < transiciones.size(); i++) {
                TransicionAFD t = transiciones.get(i);
                anadirEtiqueta(etiquetas, t.getOrigen(), t.getDestino(),
                        LectorAutomata.simboloSinComillas(t.getSimbolo()));
            }
        } else {
            ArrayList<TransicionAFND> transiciones = afnd.getTransiciones();
            for (int i = 0; i < transiciones.size(); i++) {
                TransicionAFND t = transiciones.get(i);
                //Una flecha por cada destino de la transicion
                for (int j = 0; j < t.getDestinos().size(); j++) {
                    int d = t.getDestinos().get(j);
                    anadirEtiqueta(etiquetas, t.getOrigen(), d,
                            LectorAutomata.simboloSinComillas(t.getSimbolo()));
                }
            }
            ArrayList<TransicionLambda> lambdas = afnd.getTransicionesLambda();
            for (int i = 0; i < lambdas.size(); i++) {
                TransicionLambda t = lambdas.get(i);
                for (int j = 0; j < t.getDestinos().size(); j++) {
                    int d = t.getDestinos().get(j);
                    anadirEtiqueta(etiquetas, t.getOrigen(), d, "λ");
                }
            }
        }
        return etiquetas;
    }

    //Añade un simbolo a la flecha de o a d (si ya habia uno, separado por coma)
    private void anadirEtiqueta(String[][] etiquetas, int o, int d, String simbolo) {
        if (etiquetas[o][d] == null) {
            etiquetas[o][d] = simbolo;
        } else {
            etiquetas[o][d] += "," + simbolo;
        }
    }

    /**
     * true si la flecha de o a d se ha usado en el ultimo paso (para pintarla en rojo):
     * o estaba en el estado anterior, d esta en el actual y hay transicion de o a d
     * con el ultimo simbolo leido.
     *
     * @param o estado origen
     * @param d estado destino
     * @return true si se ha usado
     */
    public boolean usada(int o, int d) {
        if (!hayPaso || !anterior.contains(o) || !actual.contains(d)) {
            return false;
        }
        if (esAFD()) {
            return afd.transicion(o, ultimoSimbolo) == d;
        }
        return afnd.transicion(o, ultimoSimbolo).contains(d);
    }

    /**
     * El automata en el formato del fichero (toString de AFD o AFND).
     *
     * @return el automata como texto
     */
    @Override
    public String toString() {
        if (esAFD()) {
            return afd.toString();
        }
        return afnd.toString();
    }
}
