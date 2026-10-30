package practica1a;

import java.util.ArrayList;

/**
 * Opciones 3, 4 y 5 del enunciado. Devuelve el texto de
 * las tablas y lo usan igual el menu de consola (MenuTexto) y la ventana (VentanaPrincipal)
 *
 * @author Airam
 * @author Laura
 */
public class Estrategias {

    //Nombres de las estrategias en el mismo orden que en ejecutar(). Tambien son los nombres de los ficheros
    //static final: constantes que no cambian y se comparten con MenuTexto, VentanaPrincipal y PanelGrafica
    public static final String[] NOMBRES = {"Exhaustivo", "ExhaustivoPoda", "DivideVenceras", "DyVMejorado"};

    //Tallas de las opciones 4 y 5 y cuantos datasets se prueban de cada talla (minimo 10)
    public static final int[] TALLAS = {200, 500, 1000, 1500, 2000, 3000, 4000, 5000};
    public static final int EXPERIMENTOS = 10;

    //Ejecuta la estrategia numero e (0 a 3) sobre la lista que recibe
    public static ParPuntos ejecutar(int e, ArrayList<Punto> puntos) {
        switch (e) {
            case 0:
                return Algoritmos.exhaustivo(puntos);
            case 1:
                return Algoritmos.exhaustivoMejorado(puntos);
            case 2:
                return Algoritmos.DivideYVenceras(puntos);
            default:
                return Algoritmos.DivideYVencerasMejorado(puntos);
        }
    }

    //Opcion 3: las 4 estrategias sobre el dataset cargado. Devuelve la tabla y guarda los 4 ficheros
    public static String comprobar(ArrayList<Punto> datos, String nombreDataset) {
        //%-16s = texto ocupando 16 huecos alineado a la izquierda, para que las columnas cuadren
        //La tabla se va construyendo en un String y se devuelve: MenuTexto la imprime y la ventana la pone en el cuadro
        String texto = nombreDataset + "\n";
        texto += String.format("%-16s%-36s%-36s%-14s%-12s%s\n",
                "Estrategia", "Punto1", "Punto2", "distancia", "calculadas", "tiempo(mseg)");

        for (int e = 0; e < 4; e++) {
            //Cada estrategia trabaja con su copia para que todas partan del dataset original
            ArrayList<Punto> copia = new ArrayList<>(datos);

            //Contador a 0 para contar solo las distancias de esta estrategia
            Punto.contadorDistancias = 0;
            long inicio = System.nanoTime();
            ParPuntos sol = ejecutar(e, copia);
            double tiempo = (System.nanoTime() - inicio) / 1000000.0; //lo q tarda

            //Se guarda antes de calcular la distancia de abajo, que tambien sumaria 1 al contador
            long calculadas = Punto.contadorDistancias;
            double distancia = sol.getP1().distancia(sol.getP2());

            texto += String.format("%-16s%-36s%-36s%-14.8f%-12d%.4f\n", NOMBRES[e],
                    textoPunto(sol.getP1()), textoPunto(sol.getP2()), distancia, calculadas, tiempo);

            //Fichero con el dataset tal como queda despues de la estrategia (ordenado por x salvo el exhaustivo)
            try {
                FicheroTSP.escribir(NOMBRES[e] + ".tsp", nombreDataset.replace(".tsp", ""), copia);
            } catch (Exception ex) {
                texto += "No se ha podido guardar " + NOMBRES[e] + ".tsp\n";
            }
        }
        return texto;
    }

    //Opcion 4: tiempo medio de cada estrategia para cada talla. tiempos[talla][estrategia]
    public static double[][] medirTiempos(boolean peorCaso) {
        //Matriz con una fila por talla y una columna por estrategia; empieza a 0 y se van sumando los tiempos
        double[][] tiempos = new double[TALLAS.length][4];

        for (int t = 0; t < TALLAS.length; t++) {
            for (int exp = 0; exp < EXPERIMENTOS; exp++) {
                //Un dataset nuevo por experimento y las 4 estrategias con copias de ese mismo dataset
                ArrayList<Punto> dataset = GeneradorPuntos.rellenarPuntos(TALLAS[t], peorCaso);
                for (int e = 0; e < 4; e++) {
                    //Copia porque las estrategias 2, 3 y 4 ordenan la lista y la siguiente la recibiria ya ordenada
                    ArrayList<Punto> copia = new ArrayList<>(dataset);
                    long inicio = System.nanoTime();
                    ejecutar(e, copia);
                    tiempos[t][e] += (System.nanoTime() - inicio) / 1000000.0;
                }
            }
            //Tiempo medio = total entre el numero de experimentos
            for (int e = 0; e < 4; e++) {
                tiempos[t][e] = tiempos[t][e] / EXPERIMENTOS;
            }
        }
        return tiempos;
    }

    //Va separada de medirTiempos para que la ventana use los mismos tiempos para dibujar la grafica
    //Tabla de la opcion 4 a partir de los tiempos medidos
    public static String tablaTiempos(double[][] tiempos, boolean peorCaso) {
        String texto = "";
        if (peorCaso) {
            texto = "PEOR CASO\n";
        }
        //Cabecera: cada columna lleva el nombre de su estrategia y la unidad
        texto += String.format("%-10s%-24s%-24s%-24s%-24s\n", "Talla",
                NOMBRES[0] + "(mseg)", NOMBRES[1] + "(mseg)", NOMBRES[2] + "(mseg)", NOMBRES[3] + "(mseg)");

        for (int t = 0; t < TALLAS.length; t++) {
            texto += String.format("%-10d", TALLAS[t]);
            for (int e = 0; e < 4; e++) {
                texto += String.format("%-24.6f", tiempos[t][e]);
            }
            texto += "\n";
        }
        return texto;
    }

    //Opcion 5: tiempo medio y distancias medias de 2 estrategias (e1 y e2 de 0 a 3)
    public static String compararDos(int e1, int e2, boolean peorCaso) {
        String texto = "";
        if (peorCaso) {
            texto = "PEOR CASO\n";
        }
        //Cabecera: cada columna lleva el nombre de su estrategia; mseg = tiempo, dist = distancias calculadas
        texto += String.format("%-10s%-24s%-24s%-24s%-24s\n", "Talla",
                NOMBRES[e1] + "(mseg)", NOMBRES[e2] + "(mseg)", NOMBRES[e1] + "(dist)", NOMBRES[e2] + "(dist)");

        for (int t = 0; t < TALLAS.length; t++) {
            //Totales de esta talla; al final se dividen entre EXPERIMENTOS para sacar la media
            double tiempo1 = 0;
            double tiempo2 = 0;
            long distancias1 = 0;
            long distancias2 = 0;

            for (int exp = 0; exp < EXPERIMENTOS; exp++) {
                ArrayList<Punto> dataset = GeneradorPuntos.rellenarPuntos(TALLAS[t], peorCaso);

                //Primera estrategia con su copia
                ArrayList<Punto> copia1 = new ArrayList<>(dataset);
                Punto.contadorDistancias = 0;
                long inicio = System.nanoTime();
                ejecutar(e1, copia1);
                tiempo1 += (System.nanoTime() - inicio) / 1000000.0;
                distancias1 += Punto.contadorDistancias;

                //Segunda estrategia con otra copia del mismo dataset
                ArrayList<Punto> copia2 = new ArrayList<>(dataset);
                Punto.contadorDistancias = 0;
                inicio = System.nanoTime();
                ejecutar(e2, copia2);
                tiempo2 += (System.nanoTime() - inicio) / 1000000.0;
                distancias2 += Punto.contadorDistancias;
            }

            //Medias de los experimentos
            texto += String.format("%-10d%-24.6f%-24.6f%-24d%-24d\n", TALLAS[t],
                    tiempo1 / EXPERIMENTOS, tiempo2 / EXPERIMENTOS,
                    distancias1 / EXPERIMENTOS, distancias2 / EXPERIMENTOS);
        }
        return texto;
    }

    //Punto con el formato del enunciado: id (x, y)
    public static String textoPunto(Punto p) {
        return p.getId() + " (" + p.getX() + ", " + p.getY() + ")";
    }
}
