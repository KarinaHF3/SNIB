# SNIB

**Programación Avanzada — Semestre 2027-1**  
Posgrado en Ciencia e Ingeniería de la Computación, UNAM.

## Descripción

El proyecto consiste es una aplicación de escritorio desarrollada en Java para consultar y procesar grandes archivos CSV. El proyecto utiliza información del Sistema Nacional de Información sobre Biodiversidad (SNIB), con el propósito de facilitar la selección de registros y variables de interés para su posterior análisis estadístico.

El objetivo computacional es comparar una solución secuencial con una concurrente basada en el patrón Manager–Worker, evaluando el tiempo total de ejecución y el rendimiento al variar el número de hilos.

## Base de datos

Liga a la base de datos original del proyecto:

https://1drv.ms/f/c/f61830beb7358a2f/IgAQae8Mg9ZyR77jaIX19QqOAXRWssR6RA5H6wuL0RfA9bg?e=WEO6SE

Archivo utilizado: `SNIB-ConReino_filtrada.csv`. El conjunto de datos supera los 30 millones de registros y ocupa aproximadamente 6.57 GB. La versión utilizada en las pruebas contiene 14 columnas:

| Núm. | Columna | Núm. | Columna |
|---:|---|---:|---|
| 1 | idejemplar | 8 | especie |
| 2 | institucion | 9 | nom059 |
| 3 | fechacolecta | 10 | exoticainvasora |
| 4 | procedenciaejemplar | 11 | endemismo |
| 5 | reino | 12 | paisoriginal |
| 6 | familia | 13 | estadooriginal |
| 7 | genero | 14 | municipiooriginal |

El CSV no se incluye en el repositorio debido a su tamaño. La aplicación también permite seleccionar otros archivos CSV con encabezados, sin modificar el código.

## Requisitos

- JDK 21 (versión utilizada en las pruebas: OpenJDK 21.0.13.1).
- Entorno gráfico compatible con Java Swing.
- Espacio disponible para los resultados y, en modo concurrente, los fragmentos y archivos intermedios.
- No se requieren bibliotecas externas, Maven ni Gradle.

Se ha probado en Ubuntu Linux. La implementación utiliza las API estándar de Java y no requiere rutas absolutas específicas del equipo para su ejecución.

## Compilación y ejecución

Desde el directorio raíz del proyecto, que contiene `src/`, ejecutar:

```bash
javac -encoding UTF-8 -d bin src/*.java
java -cp bin snib.Main
```

En Windows, si la terminal no expande el comodín de archivos, puede utilizarse PowerShell:

```powershell
$archivos = (Get-ChildItem src -Filter *.java).FullName
javac -encoding UTF-8 -d bin $archivos
java -cp bin snib.Main
```

## Uso de la aplicación

1. Presionar **Examinar** y seleccionar el CSV de entrada.
2. Seleccionar las columnas que se conservarán en el archivo de salida.
3. Elegir una columna para el filtro, un operador y un valor, o seleccionar **Sin filtro**.
4. Elegir el modo secuencial o concurrente. En modo concurrente, indicar el número de trabajadores.
5. Presionar **Procesar** y seleccionar el destino del archivo resultante.
6. Consultar los contadores, tiempos y rutas de los archivos generados en el área de mensajes.

Los encabezados se obtienen del archivo seleccionado. Los índices de columnas mostrados al usuario comienzan en 1.

| Operador | Comparación |
|---|---|
| `=` | Igualdad textual |
| `!=` | Desigualdad textual |
| `<` | Menor que (numérica) |
| `<=` | Menor o igual que (numérica) |
| `>` | Mayor que (numérica) |
| `>=` | Mayor o igual que (numérica) |

Ejemplo de consulta: seleccionar `especie`, `estadooriginal` y `municipiooriginal` como columnas de salida y aplicar `paisoriginal = México`. El resultado contiene únicamente las columnas seleccionadas de los registros que cumplen el criterio, siempre que el valor coincida con el almacenado en el CSV.

## Organización del código

Las clases de producción pertenecen al paquete `snib`.

| Archivo | Responsabilidad |
|---|---|
| `Main.java` | Punto de entrada de la aplicación. |
| `VentanaPrincipal.java` | Interfaz Swing, selección de parámetros y ejecución del procesamiento. |
| `Procesador.java` | Contrato común de los procesadores. |
| `ProcesadorSecuencial.java` | Coordina el procesamiento secuencial. |
| `ProcesadorConcurrente.java` | Manager: división, asignación de tareas, sincronización y consolidación. |
| `Hilo.java` | Worker: procesa un fragmento y devuelve sus métricas. |
| `DividirArchivo.java` | Divide físicamente el CSV en fragmentos. |
| `UnirArchivos.java` | Consolida los archivos parciales. |
| `IArchivo.java` | Operaciones comunes relacionadas con archivos y directorios. |
| `LectorCSV.java` | Lectura de registros CSV e interpretación de campos. |
| `Encabezado.java` | Identificación y organización de las columnas. |
| `Proyeccion.java` | Obtención de los índices de las columnas solicitadas. |
| `InterpreteCriterio.java` | Interpretación del criterio de búsqueda. |
| `CondicionFila.java` | Contrato para evaluar una condición sobre un registro. |
| `CondicionSimple.java` | Implementación de las comparaciones admitidas. |
| `FiltroLinea.java` | Evaluación del criterio y construcción del registro proyectado. |
| `Filtro.java` | Lectura, filtrado, escritura y conteo de registros. |
| `Resultado.java` | Representación de las métricas y archivos resultantes. |

Estructura de trabajo:

```text
SNIB/
├── src/                     Código fuente
├── bin/                     Clases compiladas
├── pruebas/                 Pruebas funcionales
├── resultados_pruebas/      Resultados de pruebas funcionales
├── muestras_snib/           Muestras para experimentación
├── resultados_rendimiento/  Resultados experimentales
└── README.md
```

Los directorios de pruebas y resultados son auxiliares y no son necesarios para iniciar la aplicación.

## Arquitectura y funcionamiento

### Procesamiento secuencial

El procesador lee el archivo progresivamente y aplica el criterio de búsqueda y la proyección a cada registro. Los registros aceptados se escriben en el resultado; los registros que no pueden procesarse se contabilizan y se registran cuando es posible continuar.

### Procesamiento concurrente: Manager–Worker

```text
CSV de entrada
      |
Manager (ProcesadorConcurrente)
      |
DividirArchivo
      |
Fragmentos temporales
      |
ExecutorService (pool de trabajadores)
      |
  +---+---------+---+
  |             |   |
Worker 0    Worker 1 ... Worker n-1
  |             |   |
Resultados y logs independientes
      |
Future.get() / sincronización
      |
UnirArchivos (orden de los fragmentos)
      |
CSV final + log de errores
      |
Limpieza de temporales
```

El número de fragmentos depende del número de trabajadores seleccionado, tomando como referencia los procesadores lógicos disponibles. La división respeta los límites de los registros CSV, incluidos los campos entrecomillados con saltos de línea.

Cada trabajador utiliza archivos de salida independientes, evitando escrituras simultáneas sobre un mismo archivo. El Manager espera los resultados mediante `Future.get()`, agrega los contadores y consolida los archivos en el orden original de los fragmentos. El encabezado se escribe una sola vez.

Ambos procesadores comparten la lógica de filtrado, lo que permite comparar las estrategias de ejecución sin introducir criterios de selección distintos.

### Programación orientada a objetos

La aplicación separa las responsabilidades de lectura, filtrado, coordinación, escritura e interacción con el usuario. El encapsulamiento se utiliza para administrar el estado de los objetos; las interfaces `Procesador` y `CondicionFila` permiten abstraer operaciones y utilizar polimorfismo mediante sus implementaciones. La composición permite reutilizar el motor de filtrado en ambas estrategias.

### Entrada y salida, concurrencia y excepciones

Se utilizan las API estándar `java.io`, `java.util.concurrent` y Swing. La lectura y escritura se realizan mediante flujos con búfer y codificación UTF-8, sin cargar el conjunto completo en memoria. La interfaz utiliza `SwingWorker` para ejecutar el procesamiento fuera del hilo de eventos.

Los errores recuperables de registros se contabilizan y se escriben en el log. Los errores fatales de I/O o de tamaño máximo de registro interrumpen la ejecución y se comunican a la interfaz. Se utilizan archivos temporales para evitar publicar resultados parciales ante fallos de filtrado y se realiza su limpieza al finalizar.

## Archivos generados

| Archivo | Contenido |
|---|---|
| `<salida>.csv` | Encabezados seleccionados y registros aceptados. |
| `<salida>.csv.errores.csv` | Registro original y descripción del error recuperable. |
| `metricas.csv` | Historial de ejecuciones exitosas en el directorio de salida. |

El log contiene las columnas `registro,error`. Si no existen errores recuperables, únicamente contiene el encabezado.

Las métricas incluyen fecha y hora, archivo de entrada, modo, hilos, columnas, criterio, registros leídos, aceptados, rechazados, errores, tiempo en segundos y registros por segundo.

En una ejecución exitosa se cumple:

```text
leídos = aceptados + rechazados + errores
registros por segundo = leídos / tiempo total en segundos
```

El tiempo total incluye las operaciones de procesamiento y, cuando corresponde, división, consolidación y limpieza de temporales.

## Pruebas y evaluación de rendimiento

Se realizan pruebas funcionales con archivos pequeños y pruebas de escalabilidad con muestras crecientes del SNIB. Se comprueban los contadores, la selección de columnas, los criterios, los registros multilínea, el manejo de errores y la equivalencia de los archivos generados.

Para comparar los procesadores se utilizan los mismos archivos de entrada, columnas y criterios. En Linux se puede comprobar la igualdad de las salidas con:

```bash
cmp salida_secuencial.csv salida_concurrente.csv
```

La evaluación experimental considera el tiempo total y los registros por segundo, además de la aceleración (`T_secuencial / T_concurrente`) y la eficiencia relativa (`aceleración / número de trabajadores`). Se propone repetir las mediciones con diferentes cantidades de hilos para determinar la configuración más conveniente.

Los resultados filtrados pueden utilizarse en herramientas externas para realizar conteos, frecuencias, agrupaciones y representaciones gráficas de biodiversidad. El análisis estadístico y su interpretación corresponden al reporte del proyecto.

## Consideraciones y limitaciones

- El CSV debe tener encabezados y utilizar comas como separadores.
- Se admiten campos entrecomillados, comillas escapadas y registros multilínea.
- Las comparaciones de orden requieren valores numéricos; la proyección puede eliminar espacios al inicio y al final de los campos.
- Una comilla sin cerrar puede impedir identificar los límites de los registros posteriores. Existe un límite de tamaño para evitar una acumulación indefinida de caracteres; si se supera, se cancela la ejecución.
- La publicación de los dos archivos finales no constituye una transacción atómica conjunta.
- El modo concurrente requiere espacio adicional en disco y no garantiza una aceleración para todos los tamaños de entrada.

