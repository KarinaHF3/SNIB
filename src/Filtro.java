/*
FILTRO
Recorre un archivo CSV registro por registro, aplica el criterio
de filtrado y escribe las columnas seleccionadas en el archivo
de salida. Los registros malformados se almacenan en un archivo
de errores.

Devuelve las métricas obtenidas durante el procesamiento.
*/

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

public class Filtro implements IArchivo {

    public Resultado filtrar(
            Path entrada,
            Path salida,
            Path log,
            String criterio,
            String columnasPedidas,
            Encabezado encabezado,
            boolean tieneEncabezado) throws IOException {

        // Contadores de registros procesados.
        long leidos = 0;
        long aceptados = 0;
        long rechazados = 0;
        long errores = 0;

        long tiempoInicio = System.nanoTime();

        // Verifica la existencia del archivo de entrada.
        if (!Files.isRegularFile(entrada)) {
            throw new IOException(
                "No existe el archivo de origen: " + entrada
            );
        }

        // Inicializa el criterio de filtrado y la proyección de columnas.
        FiltroLinea filtro = new FiltroLinea(
            criterio, columnasPedidas, encabezado
        );

        // Apertura y cierre automático de los archivos.
        try (
            BufferedReader archivoOrigen = Files.newBufferedReader(
                entrada, StandardCharsets.UTF_8
            );

            BufferedWriter archivoDestino = Files.newBufferedWriter(
                salida, StandardCharsets.UTF_8
            );

            BufferedWriter archivoErrores = Files.newBufferedWriter(
                log, StandardCharsets.UTF_8
            )
        ) {

            String linea;
            String resultado;

            // Omite el encabezado cuando está presente en el archivo.
            if (tieneEncabezado) {
                archivoOrigen.readLine();
            }

            // Procesa los registros sin cargar el archivo completo en memoria.
            while ((linea = archivoOrigen.readLine()) != null) {

                leidos++;

                try {
                    resultado = filtro.procesar(
                        LectorCSV.parsearLinea(linea)
                    );

                } catch (RuntimeException e) {

                    // Conserva el registro original y la causa del error.
                    archivoErrores.write(linea + "," + e.getMessage());
                    archivoErrores.newLine();

                    errores++;
                    continue;
                }

                if (resultado != null) {

                    // Escribe los registros que cumplen el criterio.
                    archivoDestino.write(resultado);
                    archivoDestino.newLine();
                    aceptados++;

                } else {

                    // Contabiliza los registros válidos que no cumplen el filtro.
                    rechazados++;
                }
            }
        }

        // Tiempo total de lectura, filtrado y escritura.
        long tiempoFin = System.nanoTime();
        long tiempoTotal = tiempoFin - tiempoInicio;

        return new Resultado(
            leidos,
            aceptados,
            rechazados,
            errores,
            tiempoTotal,
            salida,
            log
        );
    }
}