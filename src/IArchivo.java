/*
IARCHIVO
Funciones auxiliares para la administración de archivos
y directorios durante el procesamiento de archivos CSV.
*/

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public interface IArchivo {

    String SEPARADOR_COLUMNA_DEFAULT = ",";

    // Verifica la existencia de un archivo o directorio.
    default boolean verificarExistencia(Path ruta) {
        return Files.exists(ruta);
    }

    // Crea un directorio y los directorios superiores necesarios.
    default Path crearCarpeta(Path ruta) throws IOException {
        return Files.createDirectories(ruta);
    }

    /*
    Elimina un directorio y su contenido de forma recursiva.
    Los archivos y subdirectorios se eliminan antes que
    sus directorios superiores.
    */
    default void borrarCarpeta(Path carpeta) throws IOException {

        if (!Files.exists(carpeta)) {
            return;
        }

        List<Path> rutas;

        // Obtiene las rutas en orden inverso para eliminar primero el contenido.
        try (Stream<Path> walk = Files.walk(carpeta)) {
            rutas = walk.sorted(Comparator.reverseOrder()).toList();
        }

        // Elimina los archivos y directorios.
        for (Path p : rutas) {
            Files.delete(p);
        }
    }
}