/*
HILOS
Representa un Worker encargado de procesar un fragmento del CSV.
Aplica el criterio de filtrado y devuelve las métricas obtenidas
durante el procesamiento del fragmento.
*/

import java.nio.file.Path;
import java.io.IOException;
import java.util.concurrent.Callable;

public class Hilo implements Callable<Resultado> {

    private final Path entrada;
    private final Path salida;
    private final Path log;
    private final String criterio;
    private final String columnasPedidas;
    private final Encabezado encabezado;
    private final boolean tieneEncabezado;

    // Inicializa los parámetros de procesamiento del fragmento.
    public Hilo(Path entrada, Path salida, Path log,
                String criterio, String columnasPedidas,
                Encabezado encabezado, boolean tieneEncabezado) {

        this.entrada = entrada;
        this.salida = salida;
        this.log = log;
        this.columnasPedidas = columnasPedidas;
        this.criterio = criterio;
        this.encabezado = encabezado;
        this.tieneEncabezado = tieneEncabezado;
    }

    // Procesa el fragmento asignado y devuelve sus métricas.
    @Override
    public Resultado call() throws IOException {

        Filtro f = new Filtro();

        return f.filtrar(
            entrada,
            salida,
            log,
            criterio,
            columnasPedidas,
            encabezado,
            tieneEncabezado
        );
    }
}