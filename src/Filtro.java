/*
FILTRO
Dado un archivo lo recorre linea con linea aplicando FiltroLinea en cada una de ellas, escribiendo un nuevo archivo ya filtrado.
*/

package snib;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;

public class Filtro implements IArchivo {
    
    private File objetoFile_archivoOrigen = null;
    private File objetoFile_archivoDestino = null;
    private File objetoFile_archivoErrores = null;   
    private String resultado;
    private String linea = null;
    
    
    public void filtrar(Path entrada, Path salida, Path log, String criterio, String columnasPedidas, Encabezado encabezado){  
        
	objetoFile_archivoOrigen = entrada.toFile();
        objetoFile_archivoDestino = salida.toFile();
        objetoFile_archivoErrores = log.toFile();
	
	if(!verificarExistencia(objetoFile_archivoOrigen)){ 
	    System.out.println(" No existe el archivo de origen");
	    return;
	}    
        // try-with-resources para que cierre los archivo automaticamente
	try (
        BufferedReader archivoOrigen = new BufferedReader(new FileReader(objetoFile_archivoOrigen));
        BufferedWriter archivoDestino = new BufferedWriter(new FileWriter(objetoFile_archivoDestino));
        BufferedWriter archivoErrores = new BufferedWriter(new FileWriter(objetoFile_archivoErrores))
        ) {
            
            FiltroLinea filtro = new FiltroLinea(criterio,columnasPedidas,encabezado);
            
            try {      
                    while((linea=archivoOrigen.readLine())!=null){
                        try {
                            resultado = filtro.procesar(LectorCSV.parsearLinea(linea));
                            if (resultado != null ) {
                                archivoDestino.write(resultado + "\n"); 
                            }
                        } catch (RuntimeException e) {
                            archivoErrores.write(linea+","+ e.getMessage() + "\n"); 
                        }
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("   ERROR: " + e.getMessage());
                }            
        } catch (IOException e) {
            System.err.println(e);
        } 
    
    }
}
