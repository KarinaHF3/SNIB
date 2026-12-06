package snib;

import java.io.File;

/** Métricas de una ejecución completa. */
public class Resultado {
    private final long leidos, aceptados, rechazados, errores, tiempoNanos;
    private final File salida, log;

    public Resultado(long leidos, long aceptados, long rechazados, long errores, long tiempoNanos, File salida, File log) {
        this.leidos = leidos;
        this.aceptados = aceptados;
        this.rechazados = rechazados;
        this.errores = errores;
        this.tiempoNanos = tiempoNanos;
        this.salida = salida;
        this.log = log;
    }
    public long getLeidos() { return leidos; }
    public long getAceptados() { return aceptados; }
    public long getRechazados() { return rechazados; }
    public long getErrores() { return errores; }
    public long getTiempoNanos() { return tiempoNanos; }
    public File getSalida() { return salida; }
    public File getLog() { return log; }

    // Convierte el tiempo de ejecución de nanosegundos a segundos.
    public double getTiempoSegundos() { return tiempoNanos / 1_000_000_000.0; }

    // Calcula la cantidad de registros procesados por segundo.
    public double getRegistrosPorSegundo() {
        return tiempoNanos > 0 ? leidos / getTiempoSegundos() : 0;
    }
}