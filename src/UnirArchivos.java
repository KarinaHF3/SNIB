package snib;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;


public class UnirArchivos implements IArchivo {
    
    private File objetoFile_archivoOrigen = null;
    private File objetoFile_archivoDestino = null;
    private BufferedReader archivoOrigen = null;
    private BufferedWriter archivoDestino = null;
    private int bloqueBytes = 0; 
        
   
    public void copiar(File origen, File destino, int columnas[],
                       Encabezado encabezado, boolean encabezadoAct) throws IOException {  
        
        objetoFile_archivoOrigen = origen;
    
        if(!verificarExistencia(objetoFile_archivoOrigen)){ 
            System.out.printf(" El archivo de origen no Existe \n");
            throw new IOException("No existe el archivo de origen: " + origen);
        }        
     
        objetoFile_archivoDestino = destino;
    
        try (
            BufferedReader flujoEntrada = new BufferedReader(
                    new FileReader(objetoFile_archivoOrigen, StandardCharsets.UTF_8));
            BufferedWriter flujoSalida = new BufferedWriter(
                    new FileWriter(objetoFile_archivoDestino, StandardCharsets.UTF_8, true))
        ) {
            archivoOrigen = flujoEntrada;
            archivoDestino = flujoSalida; // con true para que empiece a escribir desde el final
            
            if(encabezadoAct){
                String[] titulos = encabezado.getEncabezados(); 
                int n = columnas.length;

                for(int i = 0; i < n; i++){
                    String titulo = titulos[columnas[i]];

                    // Protege los nombres de columnas que contienen caracteres especiales del CSV.
                    if (titulo.contains(",") || titulo.contains("\"")
                            || titulo.contains("\n") || titulo.contains("\r")) {
                        titulo = "\"" + titulo.replace("\"", "\"\"") + "\"";
                    }

                    archivoDestino.write(titulo);

                    if (i < n - 1) {
                        archivoDestino.write(",");
                    }
                }

                archivoDestino.write("\n");
            }
            
            /* Lee el contenido del archivoOrigen  y lo escribe en archivoDestino */
            while ((bloqueBytes = archivoOrigen.read()) != -1) {
                archivoDestino.write(bloqueBytes);
            }
        }
    }

}