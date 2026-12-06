/*
UNIR ARCHIVOS
Consolida los archivos generados durante el procesamiento concurrente.
Añade el contenido de cada fragmento al archivo de destino y permite
incorporar el encabezado de las columnas seleccionadas.
*/

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.nio.charset.StandardCharsets;

public class UnirArchivos implements IArchivo {

    /*
    Copia el contenido del archivo de origen al final del archivo
    de destino. El encabezado se incorpora cuando encabezadoAct
    tiene el valor true.
    */
    public void copiar(Path origen, Path destino, int[] columnas,
                       Encabezado encabezado, boolean encabezadoAct)
            throws IOException {

        // Verifica la existencia del archivo de origen.
        if (!Files.isRegularFile(origen)) {
            throw new IOException(
                "No existe el archivo de origen: " + origen
            );
        }

        // Apertura de los archivos en modo lectura y escritura acumulativa.
        try (
            BufferedReader archivoOrigen = Files.newBufferedReader(
                origen, StandardCharsets.UTF_8
            );

            BufferedWriter archivoDestino = Files.newBufferedWriter(
                destino,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
            )
        ) {

            // Escribe los encabezados de las columnas seleccionadas.
            if (encabezadoAct) {

                String[] titulos = encabezado.getEncabezados();
                int n = columnas.length;

                for (int i = 0; i < n; i++) {

                    String titulo = titulos[columnas[i]];

                    // Escapa los caracteres especiales del formato CSV.
                    if (titulo.contains(",") || titulo.contains("\"")
                            || titulo.contains("\n") || titulo.contains("\r")) {

                        titulo = "\"" + titulo.replace("\"", "\"\"") + "\"";
                    }

                    archivoDestino.write(titulo);

                    if (i < n - 1) {
                        archivoDestino.write(SEPARADOR_COLUMNA_DEFAULT);
                    }
                }

                archivoDestino.newLine();
            }

            // Copia el contenido del archivo mediante bloques de caracteres.
            char[] buffer = new char[8192];
            int caracteresLeidos;

            while ((caracteresLeidos = archivoOrigen.read(buffer)) != -1) {
                archivoDestino.write(buffer, 0, caracteresLeidos);
            }
        }
    }
}