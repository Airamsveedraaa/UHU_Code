package practica1a;

import java.util.ArrayList;

/**
 *
 * @author Airam
 * @author Laura
 */
public class Algoritmos {

    public static ParPuntos exhaustivo(ArrayList<Punto> puntos) {
        if (puntos == null || puntos.size() < 2) {
            return null;
        }

        //Distancia minima inicial a max para que se cumpla condicion
        double distanciaMin = Double.MAX_VALUE;
        //Suponemos 0 y 1 los mas cercanos inicialmente
        ParPuntos minimos = new ParPuntos(puntos.get(0), puntos.get(1));
        for (int i = 0; i < puntos.size() - 1; i++) {
            for (int j = i + 1; j < puntos.size(); j++) {
                double distanciaActual = puntos.get(i).distancia(puntos.get(j));
                if (distanciaActual < distanciaMin) {
                    distanciaMin = distanciaActual;
                    minimos.setP1(puntos.get(i));
                    minimos.setP2(puntos.get(j));
                }
            }

        }

        return minimos;
    }

    public static ParPuntos exhaustivoMejorado(ArrayList<Punto> puntos) {

        if (puntos == null || puntos.size() < 2) {
            return null;
        }
        //poda cuando la distancia es mayor
        double distanciaMin = Double.MAX_VALUE;
        ParPuntos minimos = new ParPuntos(puntos.get(0), puntos.get(1));
        heapSort(puntos);
        for (int i = 0; i < puntos.size() - 1; i++) {
            int j = i + 1;

            //continua solo si la distancia es menor a la minima q tengo en ese momento
            while (j < puntos.size() && (puntos.get(j).getX() - puntos.get(i).getX() < distanciaMin)) {

                double distanciaActual = puntos.get(i).distancia(puntos.get(j));
                if (distanciaActual < distanciaMin) {
                    distanciaMin = distanciaActual;
                    minimos.setP1(puntos.get(i));
                    minimos.setP2(puntos.get(j));
                }
                j++;
            }

        }
        return minimos;
    }

    public static ParPuntos DivideYVenceras(ArrayList<Punto> puntos) {

        //Si tiene menos de 2 puntos o ningún punto devuelve null
        if (puntos == null || puntos.size() < 2) {
            return null;
        }

        //Ordenar por coordenada X
        heapSort(puntos);

        return DivideYVencerasRecursivo(puntos);
    }

    private static ParPuntos DivideYVencerasRecursivo(ArrayList<Punto> puntos) {

        ParPuntos minimos = null;

        //Caso base, 3 puntos o menos, resolver por fuerza bruta
        if (puntos.size() <= 3) {
            return exhaustivo(puntos);
        } else {

            //Si no entra, pasar a subdivisiones
            int mitad = puntos.size() / 2;
            ArrayList<Punto> izq = new ArrayList<Punto>();
            ArrayList<Punto> der = new ArrayList<Punto>();

            //Rellenar arrays de subdivisiones
            for (int i = 0; i < mitad; i++) {
                izq.add(puntos.get(i));
            }
            for (int i = mitad; i < puntos.size(); i++) {
                der.add(puntos.get(i));
            }

            //Llamadas recursivas de las divisiones para obtener par minimo de ambos lados
            ParPuntos minIzq = DivideYVencerasRecursivo(izq);
            ParPuntos minDer = DivideYVencerasRecursivo(der);

            //Quedarnos con la distancia minima de los 2 lados
            ParPuntos minIzqDer = MenorDist(minIzq, minDer);
            double dmin = minIzqDer.getP1().distancia(minIzqDer.getP2());

            //Obtener punto medio para calculos
            Punto medio = puntos.get(mitad);

            //Construir ArrayList de los puntos de la franja
            ArrayList<Punto> franja = new ArrayList<Punto>();
            for (int i = 0; i < puntos.size(); i++) {
                if (Math.abs(puntos.get(i).getX() - medio.getX()) < dmin) {
                    franja.add(puntos.get(i));
                }

            }

            //Resolver la franja recurriendo a la estrategia del exhaustivo mejorado
            double distanciaMin = dmin;
            ParPuntos minFranja = null;
            for (int i = 0; i < franja.size() - 1; i++) {
                int j = i + 1;

                //continua solo si la distancia es menor a la minima q tengo en ese momento
                while (j < franja.size() && (franja.get(j).getX() - franja.get(i).getX() < distanciaMin)) {

                    double distanciaActual = franja.get(i).distancia(franja.get(j));
                    if (distanciaActual < distanciaMin) {
                        distanciaMin = distanciaActual;
                        minFranja = new ParPuntos(franja.get(i), franja.get(j));
                    }
                    j++;
                }

            }

            if (minFranja != null) {
                minimos = minFranja;
            } else {
                minimos = minIzqDer;
            }

            return minimos;
        }
    }
    
    public static ParPuntos DivideYVencerasMejorado(ArrayList<Punto> puntos) {

        //Si tiene menos de 2 puntos o ningún punto devuelve null
        if (puntos == null || puntos.size() < 2) {
            return null;
        }

        //Ordenar por coordenada X
        heapSort(puntos);

        return DivideYVencerasRecursivoMejorado(puntos);
    }

    private static ParPuntos DivideYVencerasRecursivoMejorado(ArrayList<Punto> puntos) {

        ParPuntos minimos = null;

        //Caso base, 3 puntos o menos, resolver por fuerza bruta
        if (puntos.size() <= 3) {
            return exhaustivo(puntos);
        } else {

            //Si no entra, pasar a subdivisiones
            int mitad = puntos.size() / 2;
            ArrayList<Punto> izq = new ArrayList<Punto>();
            ArrayList<Punto> der = new ArrayList<Punto>();

            //Rellenar arrays de subdivisiones
            for (int i = 0; i < mitad; i++) {
                izq.add(puntos.get(i));
            }
            for (int i = mitad; i < puntos.size(); i++) {
                der.add(puntos.get(i));
            }

            //Llamadas recursivas de las divisiones para obtener par minimo de ambos lados
            ParPuntos minIzq = DivideYVencerasRecursivoMejorado(izq);
            ParPuntos minDer = DivideYVencerasRecursivoMejorado(der);

            //Quedarnos con la distancia minima de los 2 lados
            ParPuntos minIzqDer = MenorDist(minIzq, minDer);
            double dmin = minIzqDer.getP1().distancia(minIzqDer.getP2());

            //Obtener punto medio para calculos
            Punto medio = puntos.get(mitad);

            //Construir ArrayList de los puntos de la franja
            ArrayList<Punto> franja = new ArrayList<Punto>();
            for (int i = 0; i < puntos.size(); i++) {
                if (Math.abs(puntos.get(i).getX() - medio.getX()) < dmin) {
                    franja.add(puntos.get(i));
                }
            }

            heapSortY(franja);

            //Resolver la franja recurriendo a la estrategia del exhaustivo mejorado
            double distanciaMin = dmin;
            ParPuntos minFranja = null;
            for (int i = 0; i < franja.size() - 1; i++) {
                int j = i + 1;

                //continua solo si la distancia es menor a la minima q tengo en ese momento
                while (j < franja.size() && (franja.get(j).getY() - franja.get(i).getY() < distanciaMin)) {

                    double distanciaActual = franja.get(i).distancia(franja.get(j));
                    if (distanciaActual < distanciaMin) {
                        distanciaMin = distanciaActual;
                        minFranja = new ParPuntos(franja.get(i), franja.get(j));
                    }
                    j++;
                }

            }

            if (minFranja != null) {
                minimos = minFranja;
            } else {
                minimos = minIzqDer;
            }

            return minimos;
        }
    }

    private static ParPuntos MenorDist(ParPuntos p1, ParPuntos p2) {

        double dist1 = p1.getP1().distancia(p1.getP2());
        double dist2 = p2.getP1().distancia(p2.getP2());

        return dist1 < dist2 ? p1 : p2;
    }

    public static void heapSort(ArrayList<Punto> puntos) {
        int n = puntos.size();

        // Fase 1: construir el montículo de máximos
        for (int i = n / 2 - 1; i >= 0; i--) {
            hundir(puntos, i, n);
        }

        // Fase 2: sacar el mayor al final y encoger el montículo
        for (int fin = n - 1; fin > 0; fin--) {
            intercambiar(puntos, 0, fin);
            hundir(puntos, 0, fin);
        }
    }

        public static void heapSortY(ArrayList<Punto> puntos) {
        int n = puntos.size();

        // Fase 1: construir el montículo de máximos
        for (int i = n / 2 - 1; i >= 0; i--) {
            hundirY(puntos, i, n);
        }

        // Fase 2: sacar el mayor al final y encoger el montículo
        for (int fin = n - 1; fin > 0; fin--) {
            intercambiar(puntos, 0, fin);
            hundirY(puntos, 0, fin);
        }
    }
    private static void hundir(ArrayList<Punto> puntos, int i, int tam) {
        while (true) {
            int izq = 2 * i + 1;
            int der = 2 * i + 2;
            int mayor = i;

            if (izq < tam && puntos.get(izq).getX() > puntos.get(mayor).getX()) {
                mayor = izq;
            }
            if (der < tam && puntos.get(der).getX() > puntos.get(mayor).getX()) {
                mayor = der;
            }
            if (mayor == i) {
                return;
            }
            intercambiar(puntos, i, mayor);
            i = mayor;
        }
    }
    
        private static void hundirY(ArrayList<Punto> puntos, int i, int tam) {
        while (true) {
            int izq = 2 * i + 1;
            int der = 2 * i + 2;
            int mayor = i;

            if (izq < tam && puntos.get(izq).getY() > puntos.get(mayor).getY()) {
                mayor = izq;
            }
            if (der < tam && puntos.get(der).getY() > puntos.get(mayor).getY()) {
                mayor = der;
            }
            if (mayor == i) {
                return;
            }
            intercambiar(puntos, i, mayor);
            i = mayor;
        }
    }

    private static void intercambiar(ArrayList<Punto> puntos, int a, int b) {
        Punto aux = puntos.get(a);
        puntos.set(a, puntos.get(b));
        puntos.set(b, aux);
    }

}


