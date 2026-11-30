
package snib;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProcesadorConcurrente implements IArchivo{
        
    private final String CARPETA_TEMP = "temp"; //nombre carpeta temporal
    private final String FILTRADO_TEMP = "filtrado"; // nombre carpeta temporal resultado
    
    
    public void procesar(Path entrada, Path salida, Path log, List<Integer> columnas, int columnaFiltro,String valorFiltro, int hilos)throws IOException, InterruptedException{
      
        Path dirTemp = crearCarpeta(salida,CARPETA_TEMP); 
        Path dirFiltrado = crearCarpeta(dirTemp,FILTRADO_TEMP);
        
        DividirArchivo d = new DividirArchivo();        
        d.Dividir(entrada, dirTemp, hilos);   
        
        ejecutarHilos(entrada, dirTemp, dirFiltrado,log, columnas, columnaFiltro, valorFiltro,hilos);
        
        unir(entrada,dirFiltrado,salida,hilos);   
        
        borrarCarpeta(dirTemp);
        borrarCarpeta(dirFiltrado);
      
    }
    
    public void ejecutarHilos(Path entrada, Path dirTemp, Path salida, Path log, List<Integer> columnas, int columnaFiltro,String valorFiltro, int hilos)throws IOException, InterruptedException{

        ExecutorService poolHilos = Executors.newFixedThreadPool(hilos);
        
        String nombreArchivoOrigen = entrada.getFileName().toString();
        String nombreArchivoFiltrado;
        String nombreArchivoFiltrar;
        Path archivoFiltrar;        
        Path archivoFiltrado;
        
        for(int i = 0; i < hilos; i++){
                nombreArchivoFiltrado = "filtrado_"+i+"_"+nombreArchivoOrigen; 
                nombreArchivoFiltrar= "copia_"+i+"_"+nombreArchivoOrigen; 
                archivoFiltrar = dirTemp.resolve(nombreArchivoFiltrar);     
                archivoFiltrado = dirTemp.resolve(nombreArchivoFiltrado);     
                poolHilos.execute(new Hilo(archivoFiltrar,archivoFiltrado,log, columnas, columnaFiltro, valorFiltro));
        } 
        
        poolHilos.shutdown(); // Le decimos al pool que ya no acepte nuevas tarea pero que si termine las que estan en cola       
        try{
            poolHilos.awaitTermination(1, java.util.concurrent.TimeUnit.HOURS); // Bloquea el hilo actual para esperar a que terminen los que estan en el pool. Espera 1 hora, sino han terminado sigue adelante
        } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // Pone señal de que este hilo se interrumpió
                System.out.println("Error esperando hilos: " + e.getMessage());
        } 
        
    }

    public void unir(Path entrada, Path filtrado, Path salida, int hilos)throws IOException{
        
        Files.write(salida, new byte[0], StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);// Crear el archivo salida, si ya existe truncarlo a 0 bytes
        
        String nombreArchivoOrigen = entrada.getFileName().toString();
        String nombreArchivoFiltrado;
        UnirArchivos u = new UnirArchivos();
        
        for(int i = 0; i < hilos; i++){
                nombreArchivoFiltrado = "filtrado_"+i+"_"+nombreArchivoOrigen;  
                u.copiar(filtrado.resolve(nombreArchivoFiltrado),salida);
        } 
       
    }
     
}
   

