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
            texto += " (con lambda-clausura";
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
            return "Termina en " + nombres(actual) + " -> cadena aceptada";
        } else {
            return "Termina en " + nombres(actual) + " -> cadena rechazada";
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
        texto += "reconocer(\"" + cadena + "\") =" + reconocida;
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
                if (afnd.transicion(anterior, ultimoSimbolo).contains(d)) {
                    conSimbolo = true;
                }
            }
            if (!conSimbolo) {
                return true;
            }
        }
        return false;
    }

    private Object getAlfabeto() {
        if (esAFD()) {
            return afd.getAlfabeto();
        }
        return afnd.getAlfabeto();
    }

    private String descripcion() {
        String texto;
         if (esAFD()) {
            texto = "AFD M = (Q, Sigma, f, q0, F)\n";
        } else {
            texto = "AFND M = (Q, Sigma, f, q0, F)\n";
        }
         
         
         
         
         
         
         
         
         
        return texto;
    }

}
