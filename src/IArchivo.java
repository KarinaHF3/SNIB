/*
HILOS
Funciones auxiliares para el manejo de hilos
*/
package snib;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public interface IArchivo {
    String SEPARADOR_COLUMNA_DEFAULT = ",";
    
    
    default boolean verificarExistencia(File objetoFile){
        String nombreArchivo = objetoFile.getName();
        boolean existeArchivo = true;
        if(!objetoFile.exists()){
            System.out.println("ATENCIÓN: El archivo de origen no existe.: " + nombreArchivo);
            existeArchivo = false;
        }
        return existeArchivo;
    }
    
    default Path crearCarpeta(Path ruta){
        try{
            return Files.createDirectories(ruta);
        }catch(IOException e){
            System.err.println("Error. No se pudo crear la carpeta temporal: "+e.getMessage());
            return null;
        }
    }
    
    default void borrarCarpeta(Path carpeta) throws IOException{
        if (!Files.exists(carpeta)) { // Si no existe regresamos
            return;
        }

        List<Path> rutas = Collections.emptyList();
        Stream<Path> walk = null;

        try {
            walk = Files.walk(carpeta); // Recorre las carpetas y su contenido
            rutas = walk.sorted(Comparator.reverseOrder()).collect(Collectors.toList());// Lee los elementos de walk y los guarda en una lista ordenada
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            if (walk != null) {
                walk.close();
            }
        }

        for (Path p : rutas) {
            try {
                Files.delete(p);
            } catch (IOException e) {
                System.err.println(e);
            }
        }
    }
}
