package practica1a;

import java.util.ArrayList;

/**
 *
 * @author Airam
 * @author Laura
 */
public class Algoritmos {

    // ESTRATEGIA 1: EXHAUSTIVO
    // Compara todos los pares (i, j) con j > i: siempre n(n-1)/2 distancias (ch130 -> 8385).
    // Complejidad O(n^2) en mejor, medio y peor caso. No ordena ni modifica la lista.
    public static ParPuntos exhaustivo(ArrayList<Punto> puntos) {
        if (puntos == null || puntos.size() < 2) {
            return null;
        }

        //Distancia minima inicial a max para que se cumpla condicion
        double distanciaMin = Double.MAX_VALUE;
        //Suponemos 0 y 1 los mas cercanos inicialmente
        ParPuntos minimos = new ParPuntos(puntos.get(0), puntos.get(1));
        // j empieza en i+1: cada par se compara una sola vez y nunca un punto consigo mismo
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

    // ESTRATEGIA 2: EXHAUSTIVO CON PODA
    // 1) Ordena por x con heapSort: O(n log n). OJO: ordena la lista recibida -> pasarle una copia
    // 2) Para cada i recorre los siguientes MIENTRAS la diferencia en x sea < distanciaMin.
    // Poda valida: la distancia real >= |xj - xi|. Como esta ordenada por x, si j ya esta
    // demasiado lejos en x, todos los que vienen detras tambien -> se descartan sin calcular.
    // Mejor/medio caso O(n log n). Peor caso (todos con la misma x) O(n^2): nunca poda.
    // Restar x NO cuenta como distancia calculada; solo las llamadas a distancia() (ch130 -> 48)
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

    // ESTRATEGIA 3: DIVIDE Y VENCERAS
    // Metodo publico: ordena por x UNA sola vez y lanza la recursion.
    // T(n) = 2T(n/2) + O(n) -> O(n log n) en caso medio (en la franja caen ~sqrt(n) puntos).
    // Peor caso (misma x): todos los puntos caen en la franja y la poda por x no descarta
    // nada -> O(n^2), incluso mas lento que el exhaustivo por el coste extra de la recursion.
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
        // Con <= 3 puntos nunca se llega a una mitad con un solo punto (sin pares que comparar)
        if (puntos.size() <= 3) {
            return exhaustivo(puntos);
        } else {

            //Si no entra, pasar a subdivisiones
            // DIVIDIR: como la lista esta ordenada por x, toda la izquierda tiene x <= que la derecha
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
            // MenorDist y esta linea recalculan distancias: devolver la distancia junto al par lo ahorraria
            double dmin = minIzqDer.getP1().distancia(minIzqDer.getP2());

            //Obtener punto medio para calculos
            // COMBINAR: el par minimo puede tener un punto a cada lado de la linea x = medio.getX().
            // Esos puntos solo pueden estar a menos de dmin de la linea -> franja de anchura 2*dmin
            Punto medio = puntos.get(mitad);

            //Construir ArrayList de los puntos de la franja
            ArrayList<Punto> franja = new ArrayList<Punto>();
            for (int i = 0; i < puntos.size(); i++) {
                if (Math.abs(puntos.get(i).getX() - medio.getX()) < dmin) {
                    franja.add(puntos.get(i));
                }

            }

            // La franja sigue ordenada por x, asi que vale la misma poda por x que en el exhaustivo con poda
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

            // Si la franja mejora dmin gana su par; si no, el mejor de los dos lados
            if (minFranja != null) {
                minimos = minFranja;
            } else {
                minimos = minIzqDer;
            }

            return minimos;
        }
    }
    
    // ESTRATEGIA 4: DIVIDE Y VENCERAS MEJORADO
    // Igual que el DyV salvo la busqueda en la franja: se ordena por y y se poda por y.
    // Asi cada punto se compara como mucho con sus 11 siguientes (ver comentario de la franja),
    // por lo que la franja cuesta O(n) aunque todos los puntos caigan en ella (peor caso).
    // Al reordenar la franja en cada llamada: T(n) = 2T(n/2) + O(n log n) -> O(n log^2 n).
    // (La version teorica O(n log n) ordena por y una sola vez y mezcla en la recursion, como mergesort)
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

            // La franja es una lista NUEVA: ordenarla por y no estropea el orden por x de "puntos",
            // que es el que necesita la recursion
            heapSortY(franja);

            //Resolver la franja recurriendo a la estrategia del exhaustivo mejorado
            double distanciaMin = dmin;
            ParPuntos minFranja = null;
            for (int i = 0; i < franja.size() - 1; i++) {
                int j = i + 1;

                // Ordenada por y, la poda va por y: si j esta a >= distanciaMin en vertical, los siguientes tambien.
                // Por que como mucho 11: dividiendo la franja (2*dmin de ancho) en cuadrados de dmin/2 x dmin/2
                //  - en cada cuadrado cabe 1 punto como maximo (diagonal 0,707*dmin < dmin y serian del mismo lado)
                //  - solo cuentan la fila del punto y las 2 siguientes: 3 filas x 4 columnas = 12 cuadrados
                //  - quitando el del propio punto quedan 11 -> como mucho 11 comparaciones por punto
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

    // Devuelve el par con menor distancia (calcula 2 distancias en cada llamada)
    private static ParPuntos MenorDist(ParPuntos p1, ParPuntos p2) {

        double dist1 = p1.getP1().distancia(p1.getP2());
        double dist2 = p2.getP1().distancia(p2.getP2());

        return dist1 < dist2 ? p1 : p2;
    }

    // HEAPSORT (ordenacion obligatoria: HeapSort o QuickSort). Ordena por x, en el propio array.
    // O(n log n) en mejor, medio y peor caso. Mejor que QuickSort aqui porque este puede degenerar
    // a O(n^2) con muchas claves iguales, justo el peor caso de la practica (todas las x iguales).
    // Monticulo de maximos guardado en el array: los hijos de i estan en 2i+1 y 2i+2.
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

        // Igual que heapSort pero ordenando por y (usa hundirY). Se usa para la franja del DyV mejorado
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
    // Baja el elemento de la posicion i intercambiandolo con su hijo mayor hasta que es mayor
    // que sus dos hijos. tam = tamano actual del monticulo. Coste O(log n)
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
    
        // Igual que hundir pero comparando la coordenada y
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


