/*
HILOS
Funciones auxiliares para el manejo de hilos
*/
package snib;

import java.io.*;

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
    
    default File crearCarpeta(File ruta) throws IOException{
        // Crea la carpeta y los directorios padres que sean necesarios.
        if (!ruta.isDirectory() && !ruta.mkdirs()) {
            throw new IOException("Error. No se pudo crear la carpeta temporal: " + ruta);
        }

        return ruta;
    }
    
    default void borrarCarpeta(File carpeta) throws IOException{
        if (!carpeta.exists()) { // Si no existe regresamos
            return;
        }

        // Recorre las carpetas y su contenido.
        if (carpeta.isDirectory()) {
            File[] archivos = carpeta.listFiles();

            if (archivos == null) {
                throw new IOException("No se pudo leer el contenido de la carpeta: " + carpeta);
            }

            // Elimina el contenido antes de eliminar la carpeta.
            for (File archivo : archivos) {
                borrarCarpeta(archivo);
            }
        }

        if (!carpeta.delete()) {
            throw new IOException("No se pudo eliminar: " + carpeta);
        }
    }
}