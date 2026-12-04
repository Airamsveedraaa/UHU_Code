package practica2;

import java.util.ArrayList;

/**
 *
 * @author Laura
 */
  

    public class Simulacion {

        private AFD afd = null;
        private AFND afnd = null;

        private String cadena = "";
        private int posicion = 0; //cuantos simbolos se han leido ya

        private ArrayList<Integer> actual = new ArrayList<>();
        private ArrayList<Integer> anterior = new ArrayList<>();
        private char ultimoSimbolo;
        private boolean hayPaso = false;

        public Simulacion(AFD afd) {
            this.afd = afd;
        }

        public Simulacion(AFND afnd) {
            this.afnd = afnd;
        }

        boolean esAFD() {
            return afd != null;
        }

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

        public boolean terminada() {
            return posicion >= cadena.length();
        }

        public String paso() {
            char c = cadena.charAt(posicion);
            anterior = actual;
            if (esAFD()) {
                actual = new ArrayList<>();
                if (!anterior.isEmpty()) {
                    int destino = afd.transicion(anterior.get(0), c);
                    if (destino != -1) {
                        actual.add(destino);
                    }
                }
            } else {
                actual = afnd.transicion(anterior, c);
            }
            ultimoSimbolo = c;
            hayPaso = true;
            posicion++;

            String texto = "Paso " + posicion + ": " + nombres(anterior) + " --"
                    + LectorAutomata.textoSimbolo(c) + "--> " + nombres(actual);

            if (!esAFD() && hayLambdas()) {
                texto += " (con lambda-clausura)";
            }

            if (!getAlfabeto().contains(c)) {
                texto += " (" + LectorAutomata.textoSimbolo(c) + " no pertenece al alfabeto)";
            }
            return texto;
        }

        public boolean aceptada() {
            if (esAFD()) {
                return !actual.isEmpty() && afd.esFinal(actual.get(0));
            } else {
                return afnd.esFinal(actual);
            }
        }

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

        public String textoResultado() {
            if (aceptada()) {
                return "Termina en " + nombres(actual) + " -> cadena ACEPTADA";
            } else {
                return "Termina en " + nombres(actual) + " -> cadena RECHAZADA";
            }
        }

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

        public ArrayList<Character> getAlfabeto() {
            if (esAFD()) {
                return afd.getAlfabeto();
            }
            return afnd.getAlfabeto();
        }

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

    public ArrayList<String> getEstados() {
        if (esAFD()) {
            return afd.getEstados();
        }
        return afnd.getEstados();
    }

    public int getInicial() {
        if (esAFD()) {
            return afd.getInicial();
        }
        return afnd.getInicial();
    }

    public boolean esFinal(int estado) {
        if (esAFD()) {
            return afd.esFinal(estado);
        }
        return afnd.esFinal(estado);
    }

    public ArrayList<Integer> getActual() {
        return actual;
    }

    public String getCadena() {
        return cadena;
    }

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

    private void anadirEtiqueta(String[][] etiquetas, int o, int d, String simbolo) {
        if (etiquetas[o][d] == null) {
            etiquetas[o][d] = simbolo;
        } else {
            etiquetas[o][d] += "," + simbolo;
        }
    }

    //true si la flecha de o a d se ha usado en el ultimo paso (para pintarla en rojo).
    public boolean usada(int o, int d) {
        if (!hayPaso || !anterior.contains(o) || !actual.contains(d)) {
            return false;
        }
        if (esAFD()) {
            return afd.transicion(o, ultimoSimbolo) == d;
        }
        return afnd.transicion(o, ultimoSimbolo).contains(d);
    }

    @Override
    public String toString() {
        if (esAFD()) {
            return afd.toString();
        }
        return afnd.toString();
    }
}
