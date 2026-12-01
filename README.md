# Detección de Segmentos Colineales en el Plano

Aplicación en Java dentro del paquete `colinealSrc` que lee un conjunto de puntos desde un archivo de texto, los dibuja en un lienzo (`LienzoStd`), detecta conjuntos de al menos 4 puntos colineales ordenando por pendiente respecto a cada punto de referencia y grafica los segmentos resultantes.

## Tecnologías
- Java (`java.util.*`)
- Librería auxiliar `edu.epromero.util` (`In`, `LienzoStd`, `StdOut`)

## Estructura del proyecto
```text
├── colinealSrc/
│   ├── Punto.java: Representa una coordenada inmutable (x, y) comparable (compareTo por y y luego por x), calcula pendientes (pendienteHasta, manejando puntos idénticos con -Infinity, rectas verticales con +Infinity y horizontales con 0.0), expone un comparador por pendiente (ordenPendiente()) y dibuja puntos o líneas en LienzoStd.
│   └── Rapido.java: Lee el número de puntos y sus coordenadas desde un archivo, ordena los puntos restantes según su pendiente respecto a cada punto de referencia usando un quicksort iterativo con umbral de cambio a insertion sort (UMBRAL_INSERTION_SORT = 10), agrupa puntos con pendientes dentro de TOLERANCIA_PENDIENTE, filtra segmentos duplicados e imprime y dibuja los segmentos encontrados.
└── README.md
```

## Funcionamiento
- Estructura interna: Utiliza nodos privados (Nodo) con apuntadores anterior y siguiente, manteniendo referencias a inicio, fin y el contador tamanio en tiempo $O(1)$ para inserciones y eliminaciones en ambos extremos.
- Operaciones principales
      - estaVacia() y tamanyo(): Consultan si la estructura está vacía o cuántos elementos contiene.
      - insertaInicio(Item) e insertaFinal(Item): Agregan un elemento no nulo al frente o al final, lanzando NullPointerException si se recibe null.
      - suprimeInicio() y suprimeFinal(): Eliminan y retornan el elemento del inicio o del final, lanzando NoSuchElementException si la cola está vacía.
- Iteración: Provee un iterador que recorre los elementos desde inicio hasta fin.

## Ejecución
- Clona o descarga el repositorio.
- Coloca Punto.java y Rapido.java dentro de una carpeta llamada colinealSrc.

## Autor
Angel Kenneth Sánchez Sandoval
