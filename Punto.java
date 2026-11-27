package colinealSrc;

import edu.epromero.util.LienzoStd;
import static java.lang.Double.NEGATIVE_INFINITY;
import static java.lang.Double.POSITIVE_INFINITY;
import java.util.Comparator;
/**
 * Representa un punto en el plano.
 * @author kenne
 */
public class Punto implements Comparable<Punto> {
    /**
     * Numero primo usando para calcular hash code.
     */
    private static final int NUMERO_PRIMO_HASH = 31;
    /**
     * Coordenada x del punto.
     */
    private final int x;
    /**
     * Coordenada y del punto.
     */
    private final int y;
    /**
     * Constructor de Punto.
     * @param otraX coordenada x
     * @param otraY coordenada y
     */
    public Punto(final int otraX, final int otraY) {
        x = otraX;
        y = otraY;
    }
    /**
     * Dibuja el punto en el Lienzo.
     */
    public void dibuja() {
        LienzoStd.punto(x, y);
    }
    /**
     * Dibuja una linea para unir puntos.
     * @param aquel punto a llegar
     */
    public void dibujaHasta(final Punto aquel) {
        LienzoStd.linea(x, y, aquel.x, aquel.y);
    }
    /**
     * Calcula la pendiente entre los puntos.
     * @param aquel punto a llegar
     * @return la pendiente
     */
    public double pendienteHasta(final Punto aquel) {
        if (x == aquel.x && y == aquel.y) {
            return NEGATIVE_INFINITY;
        } else if (x == aquel.x) {
            return POSITIVE_INFINITY;
        } else if (y == aquel.y) {
            return 0.0;
        } else {
            return (double) (y - aquel.y) / (x - aquel.x);
        }
    }
    /**
     * Comparacion entre puntos.
     * @param aquel punto a comparar
     * @return resultado de comparacion
     */
    public int compareTo(final Punto aquel) {
        if (y != aquel.y) {
            return Integer.compare(y, aquel.y);
        }
        return Integer.compare(x, aquel.x);
    }
    /**
     * Formato del resultado.
     * @return formato
     */
    public String toString() {
        return "(" + x + "," + y + ")";
    }
    /**
     * Obtiene un comparador por pendiente para este punto.
     * @return comparador por pendiente
     */
    public Comparator<Punto> ordenPendiente() {
        return new PorPendiente();
    }
    /**
     * Verifica si el punto es igual a otro objeto.
     * @param obj objeto a comparar
     * @return true si son iguales, false si no
     */
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Punto punto = (Punto) obj;
        return x == punto.x && y == punto.y;
    }
    /**
     * Calcula codigo hash del punto.
     * @return codigo hash
     */
    @Override
    public int hashCode() {
        return NUMERO_PRIMO_HASH * x + y;
    }
    /**
     * Comparador para ordenar por pendiente.
     */
    private class PorPendiente implements Comparator<Punto> {
        /**
         * Compara las pendientes de acuerdo al punto actual.
         * @param punto1 primer punto a comparar
         * @param punto2 segundo punto a comparar
         * @return resultado de comparacion
         */
        public int compare(final Punto punto1, final Punto punto2) {
            double pendiente1 = pendienteHasta(punto1);
            double pendiente2 = pendienteHasta(punto2);

            if (Double.isInfinite(pendiente1)
                    && Double.isInfinite(pendiente2)) {
                return punto1.compareTo(punto2);
            } else if (pendiente1 == POSITIVE_INFINITY) {
                return 1;
            } else if (pendiente2 == POSITIVE_INFINITY) {
                return -1;
            } else if (pendiente1 == NEGATIVE_INFINITY) {
                return -1;
            } else if (pendiente2 == NEGATIVE_INFINITY) {
                return 1;
            } else {
                int comparacion = Double.compare(pendiente1, pendiente2);
                if (comparacion == 0) {
                    return punto1.compareTo(punto2);
                }
                return comparacion;
            }
        }
    }
}
