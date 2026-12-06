/*
PROCESADOR SECUENCIAL
Coordina el procesamiento secuencial del archivo CSV.
*/
package snib;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class ProcesadorSecuencial implements Procesador {

    @Override
    public Resultado procesar(File entrada, File salida, File log,
                              String criterio, String columnasPedidas,
                              Encabezado encabezado, int hilos)
            throws IOException {

        long inicio = System.nanoTime();

        Filtro filtro = new Filtro();

        File salidaTemporal = null;
        File logTemporal = null;

        Resultado resultado;

        try {
            // Crea los archivos temporales en los directorios de destino.
            salidaTemporal = File.createTempFile(
                    "filtrado_", ".tmp", salida.getAbsoluteFile().getParentFile());

            logTemporal = File.createTempFile(
                    "errores_", ".tmp", log.getAbsoluteFile().getParentFile());

            // Procesa el archivo original y escribe directamente los archivos temporales.
            resultado = filtro.filtrar(
                    entrada, salidaTemporal, logTemporal,
                    criterio, columnasPedidas, encabezado, true);

            // Publica los archivos definitivos después de completar el filtrado.
            Files.move(salidaTemporal.toPath(), salida.toPath(),
                    StandardCopyOption.REPLACE_EXISTING);

            Files.move(logTemporal.toPath(), log.toPath(),
                    StandardCopyOption.REPLACE_EXISTING);

        } finally {
            // Elimina los archivos temporales que permanezcan después del procesamiento.
            if (salidaTemporal != null) {
                try {
                    Files.deleteIfExists(salidaTemporal.toPath());
                } catch (IOException e) {
                    System.err.println("No se pudo eliminar: " + salidaTemporal);
                }
            }

            if (logTemporal != null) {
                try {
                    Files.deleteIfExists(logTemporal.toPath());
                } catch (IOException e) {
                    System.err.println("No se pudo eliminar: " + logTemporal);
                }
            }
        }

        // Calcula el tiempo total después de la limpieza de los archivos temporales.
        long tiempoTotal = System.nanoTime() - inicio;

        // Devuelve las métricas y las ubicaciones definitivas de los archivos.
        return new Resultado(
                resultado.getLeidos(),
                resultado.getAceptados(),
                resultado.getRechazados(),
                resultado.getErrores(),
                tiempoTotal,
                salida,
                log);
    }
}