/*
PROCESADOR
Define el contrato común para las implementaciones secuencial
y concurrente del procesamiento de archivos CSV.
*/

import java.nio.file.Path;
import java.util.List;
import java.io.IOException;

public interface Procesador {

    /*
    Procesa un archivo CSV de acuerdo con las columnas seleccionadas
    y el criterio de filtrado.
    
    Los índices de las columnas comienzan en cero.
    El número de hilos determina los recursos del modo concurrente.
    
    Devuelve las métricas del procesamiento y las rutas de los
    archivos generados.
    */
    Resultado procesar(Path entrada, Path salida, Path log,
                        List<Integer> columnas, int columnaFiltro,
                        String operador, String valorFiltro, int hilos)
            throws IOException, InterruptedException;
}