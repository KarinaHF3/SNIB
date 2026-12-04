/*
HILOS
Divide el archivo en la cantidad de numero de archivos seleccionada
*/
package snib;

import java.io.*;
import java.io.IOException;
import java.nio.file.Path;

public class DividirArchivo implements IArchivo {
    
    private String nombreArchivoOrigen = null;
    private String nombreArchivoDestino = null;
    private File objetoFile_archivoOrigen = null; // File: representacion de la ruta a un archivo o directorio, no abre ni lee contenido, sirve para consultar,crear,renombrar,eliminar
    private File objetoFile_archivoDestino = null;
    private File objetoFile_carpetaTemporal = null;
    private BufferedInputStream archivoOrigen = null; // Flujo de entrada decorador que lee bytes en bloques (buffer) 
    private BufferedOutputStream archivoDestino = null;  // Flujo de salida decorador que escribe bytes en bloques (buffer) 
    private int bloqueBytes = 0;
    
   
    public void Dividir(Path entrada, Path carpetaTemporal, int numArchivos){
        
        nombreArchivoOrigen = entrada.getFileName().toString();
        objetoFile_archivoOrigen = entrada.toFile();
        objetoFile_carpetaTemporal = carpetaTemporal.toFile();       
               
        long bytes = objetoFile_archivoOrigen.length(); // El tamaño en bytes del archivo Original
        long tamPaso = (long)Math.ceil((double) bytes / numArchivos); // Calcular cuanto guardaremos en cada archivo. Techo para no perder información.
        
        if(!verificarExistencia(objetoFile_archivoOrigen)){
            System.out.println("ATENCIÓN: EL SIGUIENTE ARCHIVO NO EXISTE");
            System.out.printf(" %s \n", nombreArchivoOrigen);
            return;
        }
         
        try{
            archivoOrigen = new BufferedInputStream(new FileInputStream(objetoFile_archivoOrigen)); //FileInputStream lee bytes crudos directamente desde el archivo
            
            for (int i=0;i<numArchivos;i++){
                nombreArchivoDestino = "copia_"+i+"_"+nombreArchivoOrigen;
                objetoFile_archivoDestino = new File(objetoFile_carpetaTemporal, nombreArchivoDestino);
                archivoDestino = new BufferedOutputStream(new FileOutputStream(objetoFile_archivoDestino));
                
                for(int j=0;j<tamPaso;j++){ // Escribir solo el bloque de bytes que nos indica el tamaño de paso
                    if((bloqueBytes = archivoOrigen.read()) != -1){
                        archivoDestino.write(bloqueBytes);
                    }
                }                

                
                while ((bloqueBytes = archivoOrigen.read()) != -1) { // Terminar de escribir la linea en la que nos quedamos (para mantener el orden)
                    archivoDestino.write(bloqueBytes);
                    if (bloqueBytes == 10) { // En cuanto encuentre el salto de linea sale, pero también lo escribe (por la linea de arriba)
                        break;
                    }
                }          
                
                archivoDestino.close();
            }            
            
            archivoOrigen.close();            
            
        } catch (IOException e){
            System.err.println(e);
        }  
    }
}