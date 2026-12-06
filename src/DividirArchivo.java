/*
DIVIDIR ARCHIVO
Divide un archivo CSV en fragmentos de tamaño aproximado,
respetando los límites de las líneas y el orden de los registros.
*/

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class DividirArchivo implements IArchivo {

    // Divide el archivo original en la cantidad de fragmentos solicitada.
    public void Dividir(Path entrada, Path carpetaTemporal, int numArchivos)
            throws IOException {

        // Verifica que la cantidad de fragmentos sea válida.
        if (numArchivos <= 0) {
            throw new IllegalArgumentException(
                "El número de archivos debe ser mayor que cero."
            );
        }

        // Verifica la existencia del archivo original.
        if (!Files.isRegularFile(entrada)) {
            throw new IOException(
                "No existe el archivo de origen: " + entrada
            );
        }

        String nombreArchivoOrigen = entrada.getFileName().toString();

        // Obtiene el tamaño del archivo original en bytes.
        long bytes = Files.size(entrada);

        // Calcula el tamaño aproximado de cada fragmento, redondeando hacia arriba.
        long tamPaso = bytes / numArchivos
                     + (bytes % numArchivos == 0 ? 0 : 1);

        // Abre el flujo de lectura del archivo original.
        try (BufferedInputStream archivoOrigen =
                new BufferedInputStream(Files.newInputStream(entrada))) {

            for (int i = 0; i < numArchivos; i++) {

                String nombreArchivoDestino =
                    "copia_" + i + "_" + nombreArchivoOrigen;

                Path destino = carpetaTemporal.resolve(nombreArchivoDestino);

                // Abre el flujo de escritura del fragmento.
                try (BufferedOutputStream archivoDestino =
                        new BufferedOutputStream(Files.newOutputStream(destino))) {

                    long escritos = 0;
                    int bloqueBytes;

                    // Copia los bytes del archivo original al fragmento.
                    while ((bloqueBytes = archivoOrigen.read()) != -1) {

                        archivoDestino.write(bloqueBytes);
                        escritos++;

                        // Completa la línea antes de comenzar el siguiente fragmento.
                        if (i < numArchivos - 1
                                && escritos >= tamPaso
                                && bloqueBytes == '\n') {
                            break;
                        }
                    }
                }
            }
        }
    }
}