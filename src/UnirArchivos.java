
package snib;


import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;


public class UnirArchivos implements IArchivo {
    
    private File objetoFile_archivoOrigen = null;
    private File objetoFile_archivoDestino = null;
    private FileReader archivoOrigen = null;
    private FileWriter archivoDestino = null;
    private int bloqueBytes =0; 
        
   
    public void copiar(Path origen, Path destino,int columnas[],Encabezado encabezado,boolean encabezadoAct){  
        
	objetoFile_archivoOrigen = origen.toFile();
	
	if(!verificarExistencia(objetoFile_archivoOrigen)){ 
	    System.out.printf(" El archivo de origen no Existe \n");
	    return;
	}        
     
	objetoFile_archivoDestino = destino.toFile();
	
	try {
            archivoOrigen = new FileReader(objetoFile_archivoOrigen);
            archivoDestino = new FileWriter(objetoFile_archivoDestino,true); // con true para que empiece a escribir desde el final
            
            if(encabezadoAct){
                String[] titulos = encabezado.getEncabezados(); 
                int n = columnas.length;
                for(int i = 0; i < n-1; i++){
                    archivoDestino.write(titulos[columnas[i]]+",");
                }
                archivoDestino.write(titulos[columnas[n-1]]+"\n"); 
            }
            
            /* Lee el contenido del archivoOrigen  y lo escribe en archivoDestino */
            while ((bloqueBytes = archivoOrigen.read()) != -1) {
                archivoDestino.write(bloqueBytes);
            }
            
            archivoOrigen.close();
            archivoDestino.close();              
            
        } catch (IOException e) {
            System.err.println(e);
        } 
    }

}