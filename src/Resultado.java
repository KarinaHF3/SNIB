/*
RESULTADO
Almacena las métricas obtenidas durante el procesamiento de un CSV,
los tiempos de ejecución y las rutas de los archivos generados.
*/

import java.nio.file.Path;

public class Resultado {

    // Contadores de registros.
    private final long leidos, aceptados, rechazados, errores;

    // Tiempos de procesamiento expresados en nanosegundos.
    private final long tiempoNanos;
    private final long tiempoFiltradoNanos;

    // Rutas de los archivos generados.
    private final Path salida, log;

    // Constructor para el procesamiento de un archivo o fragmento.
    public Resultado(long leidos, long aceptados, long rechazados,
                     long errores, long tiempoNanos, Path salida, Path log) {

        this(leidos, aceptados, rechazados, errores,
             tiempoNanos, tiempoNanos, salida, log);
    }

    // Constructor con mediciones independientes de tiempo.
    public Resultado(long leidos, long aceptados, long rechazados,
                     long errores, long tiempoNanos,
                     long tiempoFiltradoNanos, Path salida, Path log) {

        this.leidos = leidos;
        this.aceptados = aceptados;
        this.rechazados = rechazados;
        this.errores = errores;
        this.tiempoNanos = tiempoNanos;
        this.tiempoFiltradoNanos = tiempoFiltradoNanos;
        this.salida = salida;
        this.log = log;
    }

    // Métodos de acceso a los contadores.
    public long getLeidos() {
        return leidos;
    }

    public long getAceptados() {
        return aceptados;
    }

    public long getRechazados() {
        return rechazados;
    }

    public long getErrores() {
        return errores;
    }

    // Métodos de acceso a los tiempos de procesamiento.
    public long getTiempoNanos() {
        return tiempoNanos;
    }

    public long getTiempoFiltradoNanos() {
        return tiempoFiltradoNanos;
    }

    // Métodos de acceso a las rutas de los archivos generados.
    public Path getSalida() {
        return salida;
    }

    public Path getLog() {
        return log;
    }

    // Convierte el tiempo total de procesamiento a segundos.
    public double getTiempoSegundos() {
        return tiempoNanos / 1_000_000_000.0;
    }

    // Convierte el tiempo de filtrado a segundos.
    public double getTiempoFiltradoSegundos() {
        return tiempoFiltradoNanos / 1_000_000_000.0;
    }

    // Calcula la cantidad de registros procesados por segundo.
    public double getRegistrosPorSegundo() {
        return tiempoNanos > 0 ? leidos / getTiempoSegundos() : 0;
    }
}