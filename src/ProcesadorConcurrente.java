
package snib;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProcesadorConcurrente implements IArchivo{
        
    private final String CARPETA_TEMP = "temp"; //nombre carpeta temporal
    private final String FILTRADO_TEMP = "filtrado"; // nombre carpeta temporal resultado
    private final String ERRORES_TEMP = "errores"; // nombre carpeta temproal errores
    
    private double tiempoInicioFiltrado, tiempoFinFiltrado,tiempoFiltrado;
    
    private double tiempoInicioCompleto, tiempoFinCompleto,tiempoCompleto;
    
    // entrada,salida,log son Path que contemplan que vengan con el nombre del archivo
    public void procesar(Path entrada, Path salida, Path log, String criterio, String columnasPedidas, Encabezado encabezado, int hilos)throws IOException, InterruptedException{
        
        tiempoInicioCompleto = System.nanoTime();
        // Crear los directorio temporales, se crean en donde se guardará el archivo salida
        Path baseDir = salida.getParent();
        Path dirTemp = crearCarpeta(baseDir.resolve(CARPETA_TEMP));
        Path dirFiltrado = crearCarpeta(dirTemp.resolve(FILTRADO_TEMP));
        Path dirErrores = crearCarpeta(dirTemp.resolve(ERRORES_TEMP));
        
        // Dividir Archivo
        DividirArchivo d = new DividirArchivo();        
        d.Dividir(entrada, dirTemp, hilos);   
        
        //Ejecutar Hilos
        tiempoInicioFiltrado = System.nanoTime();        
        ejecutarHilos(entrada, dirTemp, dirFiltrado,dirErrores, criterio, columnasPedidas, encabezado,hilos);
        tiempoFinFiltrado = System.nanoTime();
        tiempoFiltrado = (tiempoFinFiltrado- tiempoInicioFiltrado)/ 1E6;
        
        //Unir resultados de hilos
        unir(entrada,dirFiltrado,salida,hilos,"filtrado_",columnasPedidas, encabezado);   
        unir(entrada,dirErrores,log,hilos,"errores_",columnasPedidas,encabezado);  
        
        //Borrar la carpeta temporal
        borrarCarpeta(dirTemp);
        
        //Imprimir resutlados
        tiempoFinCompleto = System.nanoTime();
        tiempoCompleto = (tiempoFinCompleto- tiempoInicioCompleto)/ 1E6;
        System.out.printf("El tiempo que llevo el proceso concurrente completo fue:  %.4f milisegundos \n",tiempoCompleto);
        System.out.printf("El tiempo que llevo solo el filtrado del proceso concurrente fue:  %.4f milisegundos \n",tiempoFiltrado);

    }
    
    public void ejecutarHilos(Path entrada, Path dirTemp, Path dirFiltrado, Path dirErrores, String criterio, String columnasPedidas, Encabezado encabezado, int hilos)throws IOException, InterruptedException{
        
        //Inicializar hilos
        ExecutorService poolHilos = Executors.newFixedThreadPool(hilos);
        
        String nombreArchivoOrigen = entrada.getFileName().toString();
        String nombreArchivoFiltrado;
        String nombreArchivoFiltrar;
        String nombreArchivoErrores;
        Path archivoFiltrar;        
        Path archivoFiltrado;
        Path archivoErrores;
        
        for(int i = 0; i < hilos; i++){
                // Recrear el nombre de la copia y crear el nombre del resultado y de los errores
                nombreArchivoFiltrado = "filtrado_"+i+"_"+nombreArchivoOrigen; 
                nombreArchivoFiltrar= "copia_"+i+"_"+nombreArchivoOrigen; 
                nombreArchivoErrores = "errores_"+i+"_"+nombreArchivoOrigen;
                
                //Obtener las rutas completas
                archivoFiltrar = dirTemp.resolve(nombreArchivoFiltrar);   // Combina dirTemp con nombreArchivoFiltrar  
                archivoFiltrado = dirFiltrado.resolve(nombreArchivoFiltrado); 
                archivoErrores = dirErrores.resolve(nombreArchivoErrores); 
                
                //Mandar un hilo
                poolHilos.execute(new Hilo(archivoFiltrar,archivoFiltrado,archivoErrores, criterio, columnasPedidas, encabezado));
        } 
        
        poolHilos.shutdown(); // Le decimos al pool que ya no acepte nuevas tarea pero que si termine las que estan en cola       
        try{
            poolHilos.awaitTermination(1, java.util.concurrent.TimeUnit.HOURS); // Bloquea el hilo actual para esperar a que terminen los que estan en el pool. Espera 1 hora, sino han terminado sigue adelante
        } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // Pone señal de que este hilo se interrumpió
                System.out.println("Error esperando hilos: " + e.getMessage());
        } 
        
    }

    public void unir(Path entrada, Path resultado, Path salida, int hilos,String prefijo, String columnasPedidas,Encabezado encabezado)throws IOException{
        
        Files.write(salida, new byte[0], StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);// Crear el archivo salida, si ya existe truncarlo a 0 bytes
        
        //Definir el nombre de salida
        String nombreArchivoOrigen = entrada.getFileName().toString();
        String nombreArchivoResultado;
        nombreArchivoResultado = prefijo+"0_"+nombreArchivoOrigen;  
        
        // En el primer archivo a copiar activamos los encabezados con true para que los escriba   
        int columnas[] = Proyeccion.obtenerIndices(columnasPedidas, encabezado); // que columnas queremos copiar
        UnirArchivos u = new UnirArchivos();    
        u.copiar(resultado.resolve(nombreArchivoResultado),salida,columnas,encabezado,true);
        
        //En los siguientes no escribimos los encabezados, por eso el false
        for(int i = 1; i < hilos; i++){
                nombreArchivoResultado = prefijo+i+"_"+nombreArchivoOrigen;  
                u.copiar(resultado.resolve(nombreArchivoResultado),salida,columnas,encabezado,false);
        } 
       
    }
     
}