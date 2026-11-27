package colinealSrc;

import edu.epromero.util.In;
import edu.epromero.util.LienzoStd;
import edu.epromero.util.StdOut;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
/**
 * Clase principal.
 * @author kenne
 */
public final class Rapido {
    /**
     * Coordenada maxima permitida.
     */
    private static final int MAX_COORD = 32768;
    /**
     * Minimo numero de puntos para formar un segmento.
     */
    private static final int MIN_PUNTOS = 4;
    /**
     * Umbral para usar insercion sort en lugar de quicksort.
     */
    private static final int UMBRAL_INSERTION_SORT = 10;
    /**
     * Tolerancia para comparar pendientes.
     */
    private static final double TOLERANCIA_PENDIENTE = 1e-10;
    /**
     * Constructor vacio.
     */
    public Rapido() { }
    /**
     * Metodo principal.
     * @param args the command line arguments
     */
    public static void main(final String[] args) {
        if (args.length < 1) {
            StdOut.println("Error: Se requiere un archivo de entrada");
            return;
        }
        Punto[] puntos = leerPuntos(args[0]);
        if (puntos == null) {
            return;
        }
        configurarLienzo();
        for (Punto p : puntos) {
            p.dibuja();
        }
        List<Linea> segmentosEncontrados = encontrarSegmentosColineales(puntos);
        imprimirSegmentos(segmentosEncontrados);
        dibujarSegmentos(segmentosEncontrados);
    }
    /**
     * Lee puntos desde el archivo.
     * @param filename nombre del archivo
     * @return arreglos de puntos leidos
     */
    private static Punto[] leerPuntos(final String filename) {
        try {
            In archivo = new In(filename);
            int numeroPuntos = archivo.leeInt();
            Punto[] puntos = new Punto[numeroPuntos];
            for (int i = 0; i < numeroPuntos; i++) {
                puntos[i] = new Punto(archivo.leeInt(), archivo.leeInt());
            }
            archivo.cierra();
            return puntos;
        } catch (Exception e) {
            StdOut.println("Error leyendo archivo: " + e.getMessage());
            return null;
        }
    }
    /**
     * Coloca la longitud del Lienzo.
     */
    private static void configurarLienzo() {
        LienzoStd.ponEscalaX(0, MAX_COORD);
        LienzoStd.ponEscalaY(0, MAX_COORD);
    }
    /**
     * Encuentra los segmentos colineales.
     * @param puntos arreglo de puntos
     * @return Lista de segmentos colineales
     */
    private static List<Linea>
        encontrarSegmentosColineales(final Punto[] puntos) {
        Set<Linea> segmentos = new HashSet<>();
        Punto[] temp = new Punto[puntos.length - 1];
        for (int i = 0; i < puntos.length; i++) {
            Punto referencia = puntos[i];
            int idx = 0;
            for (int j = 0; j < puntos.length; j++) {
                if (j != i) {
                    temp[idx++] = puntos[j];
                }
            }
            ordenaRapido(temp, referencia.ordenPendiente());
            encontrarGruposColineales(referencia, temp, segmentos);
        }
        return filtrarSegmentosUnicos(new ArrayList<>(segmentos));
    }
    /**
     * Encontrar grupos de puntos colineales.
     * @param referencia punto de referencia
     * @param puntosOrdenados puntos ordenados en base a la pendiente
     * @param segmentos segmentos encontrados
     */
    private static void encontrarGruposColineales(final Punto referencia,
            final Punto[] puntosOrdenados, final Set<Linea> segmentos) {
        int inicio = 0;
        while (inicio < puntosOrdenados.length - 2) {
            int fin = inicio + 1;
            while (fin < puntosOrdenados.length
                    && mismaPendiente(referencia, puntosOrdenados[inicio],
                            puntosOrdenados[fin])) {
                fin++;
            }
            if (fin - inicio >= MIN_PUNTOS - 1) {
                List<Punto> puntosColineales = new ArrayList<>();
                puntosColineales.add(referencia);
                for (int i = inicio; i < fin; i++) {
                    puntosColineales.add(puntosOrdenados[i]);
                }
                Collections.sort(puntosColineales);
                segmentos.add(new Linea(puntosColineales));
            }
            inicio = fin;
        }
    }
    /**
     * Verifica si dos puntos tienen la misma pendiente.
     * @param ref punto de referencia
     * @param p1 primer punto
     * @param p2 segundo punto
     * @return true si tienen la misma pendiente
     */
    private static boolean mismaPendiente(
            final Punto ref, final Punto p1, final Punto p2) {
        double pend1 = ref.pendienteHasta(p1);
        double pend2 = ref.pendienteHasta(p2);
        if (Double.isInfinite(pend1) && Double.isInfinite(pend2)) {
            return true;
        }
        return Math.abs(pend1 - pend2) < TOLERANCIA_PENDIENTE;
    }
    /**
     * Filtra segmentos duplicados.
     * @param segmentos segmentos
     * @return segmentos unicos
     */
    private static List<Linea>
        filtrarSegmentosUnicos(final List<Linea> segmentos) {
        List<Linea> unicos = new ArrayList<>();
        Set<Set<Punto>> segmentosVistos = new HashSet<>();
        for (Linea linea : segmentos) {
            Set<Punto> conjunto = new HashSet<>(linea.getPuntos());
            if (!segmentosVistos.contains(conjunto)) {
                unicos.add(linea);
                segmentosVistos.add(conjunto);
            }
        }
        Collections.sort(unicos);
        return unicos;
    }
    /**
     * Ordenamiento con quicksort iterativo para evitar StackOverflow.
     * @param arr arreglo a ordenar
     * @param comparador para ordenar
     */
    private static void ordenaRapido(
            final Punto[] arr, final Comparator<Punto> comparador) {
        // Usar ordenamiento por inserción para arreglos pequeños
        if (arr.length <= UMBRAL_INSERTION_SORT) {
            insertionSort(arr, comparador);
            return;
        }
        // Quicksort iterativo para evitar StackOverflow
        List<int[]> pila = new ArrayList<>();
        pila.add(new int[]{0, arr.length - 1});
        while (!pila.isEmpty()) {
            int[] rango = pila.remove(pila.size() - 1);
            int low = rango[0];
            int high = rango[1];
            if (high - low + 1 <= UMBRAL_INSERTION_SORT) {
                insertionSort(arr, low, high, comparador);
                continue;
            }
            int pivote = particion(arr, low, high, comparador);
            if (pivote - 1 > low) {
                pila.add(new int[]{low, pivote - 1});
            }
            if (pivote + 1 < high) {
                pila.add(new int[]{pivote + 1, high});
            }
        }
    }
    /**
     * Ordenamiento por inserción para el arreglo completo.
     * @param arr arreglo a ordenar
     * @param comparador comparador
     */
    private static void insertionSort(
            final Punto[] arr, final Comparator<Punto> comparador) {
        insertionSort(arr, 0, arr.length - 1, comparador);
    }
    /**
     * Ordenamiento por inserción para un rango específico.
     * @param arr arreglo a ordenar
     * @param low límite inferior
     * @param high límite superior
     * @param comparador comparador
     */
    private static void insertionSort(
            final Punto[] arr, final int low, final int high,
            final Comparator<Punto> comparador) {
        for (int i = low + 1; i <= high; i++) {
            Punto llave = arr[i];
            int j = i - 1;
            while (j >= low && comparador.compare(arr[j], llave) > 0) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = llave;
        }
    }
    /**
     * Partición para quicksort.
     * @param arr arreglo a particionar
     * @param low límite inferior
     * @param high límite superior
     * @param comparador comparador
     * @return posición del pivote
     */
    private static int particion(final Punto[] arr, final int low,
            final int high, final Comparator<Punto> comparador) {
        Punto pivote = arr[high];
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (comparador.compare(arr[j], pivote) <= 0) {
                i++;
                intercambiar(arr, i, j);
            }
        }
        intercambiar(arr, i + 1, high);
        return i + 1;
    }
    /**
     * Intercambia dos elementos.
     * @param arr arreglo donde intercambiar
     * @param indiceI primer indice
     * @param indiceJ segundo indice
     */
    private static void intercambiar(final Punto[] arr,
            final int indiceI, final int indiceJ) {
        Punto temp = arr[indiceI];
        arr[indiceI] = arr[indiceJ];
        arr[indiceJ] = temp;
    }
    /**
     * Imprime los segmentos encontrados.
     * @param segmentos los imprimibles
     */
    private static void imprimirSegmentos(final List<Linea> segmentos) {
        Collections.sort(segmentos);
        for (Linea linea : segmentos) {
            StdOut.println(linea);
        }
    }
    /**
     * Dibuja los segmentos en el Lienzo.
     * @param segmentos segmentos a dibujar
     */
    private static void dibujarSegmentos(final List<Linea> segmentos) {
        for (Linea linea : segmentos) {
            List<Punto> puntosLinea = linea.getPuntos();
            if (puntosLinea.size() >= 2) {
                puntosLinea.get(0).dibujaHasta(
                        puntosLinea.get(puntosLinea.size() - 1));
            }
        }
    }
    /**
     * Clase interna para representar una linea de puntos colineales.
     */
    private static class Linea implements Comparable<Linea> {
        /**
         * Los puntos.
         */
        private final List<Punto> puntos;
        /**
         * Constructor de linea.
         * @param puntosLinea puntos colineales
         */
        Linea(final List<Punto> puntosLinea) {
            this.puntos = new ArrayList<>(puntosLinea);
            Collections.sort(this.puntos);
        }
        /**
         * Obtiene los puntos de la linea.
         * @return lista de puntos
         */
        public List<Punto> getPuntos() {
            return new ArrayList<>(puntos);
        }
        /**
         * Representacion en cadena de la linea.
         * @return cadena que representa la linea
         */
        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < puntos.size(); i++) {
                if (i > 0) {
                    sb.append(" -> ");
                }
                sb.append(puntos.get(i));
            }
            return sb.toString();
        }
        /**
         * Verifica si la linea es igual a otra.
         * @param obj objeto a comparar
         * @return true si son iguales
         */
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null || getClass() != obj.getClass()) {
                return false;
            }
            return puntos.equals(((Linea) obj).puntos);
        }
        /**
         * Calcula el codigo hash.
         * @return codigo hash
         */
        @Override
        public int hashCode() {
            return puntos.hashCode();
        }
        /**
         * Compara lineas.
         * @param otra linea a comparar
         * @return resultado de la comparacion
         */
        @Override
        public int compareTo(final Linea otra) {
            if (this.puntos.isEmpty() || otra.puntos.isEmpty()) {
                return 0;
            }
            return this.puntos.get(0).compareTo(otra.puntos.get(0));
        }
    }
}
