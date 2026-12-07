package snib;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutionException;

public class ProcesadorConcurrente implements IArchivo, Procesador{
        
    private final String CARPETA_TEMP = "temp"; //nombre carpeta temporal
    private final String FILTRADO_TEMP = "filtrado"; // nombre carpeta temporal resultado
    private final String ERRORES_TEMP = "errores"; // nombre carpeta temporal errores
    
    private long tiempoInicioFiltrado, tiempoFinFiltrado;
    private double tiempoFiltrado;
    
    private long tiempoInicioCompleto, tiempoFinCompleto;
    private double tiempoCompleto;
    
    // entrada,salida,log son File que contemplan que vengan con el nombre del archivo
    @Override
    public Resultado procesar(File entrada, File salida, File log, String criterio,
                              String columnasPedidas, Encabezado encabezado, int hilos)
            throws IOException, InterruptedException{
        
        tiempoInicioCompleto = System.nanoTime();

        if (hilos <= 0) {
            throw new IllegalArgumentException("El número de hilos debe ser mayor que cero");
        }

        // Valida el criterio y las columnas antes de dividir el archivo.
        InterpreteCriterio.interpretar(criterio, encabezado);
        Proyeccion.obtenerIndices(columnasPedidas, encabezado);

        // Crear los directorios temporales, se crean en donde se guardará el archivo salida
        File baseDir = salida.getAbsoluteFile().getParentFile();

        // Genera un nombre único para la carpeta temporal de cada ejecución.
        File dirTemp = new File(baseDir, CARPETA_TEMP + "_" + UUID.randomUUID());

        crearCarpeta(dirTemp);

        long leidos = 0;
        long aceptados = 0;
        long rechazados = 0;
        long errores = 0;

        try {
            File dirFiltrado = crearCarpeta(new File(dirTemp, FILTRADO_TEMP));
            File dirErrores = crearCarpeta(new File(dirTemp, ERRORES_TEMP));
            
            // Dividir Archivo
            DividirArchivo d = new DividirArchivo();        
            d.Dividir(entrada, dirTemp, hilos);   
            
            //Ejecutar Hilos
            tiempoInicioFiltrado = System.nanoTime();

            List<Resultado> resultados = ejecutarHilos(
                    entrada, dirTemp, dirFiltrado, dirErrores,
                    criterio, columnasPedidas, encabezado, hilos);

            tiempoFinFiltrado = System.nanoTime();
            tiempoFiltrado = (tiempoFinFiltrado - tiempoInicioFiltrado) / 1E6;
            
            // Acumula las métricas obtenidas por los trabajadores.
            for (Resultado resultado : resultados) {
                leidos += resultado.getLeidos();
                aceptados += resultado.getAceptados();
                rechazados += resultado.getRechazados();
                errores += resultado.getErrores();
            }

            // Genera los archivos unidos dentro de la carpeta temporal.
            File salidaTemporal = new File(dirTemp, "resultado.tmp");
            File logTemporal = new File(dirTemp, "errores.tmp");

            //Unir resultados de hilos
            unir(entrada, dirFiltrado, salidaTemporal, hilos, "filtrado_",
                    columnasPedidas, encabezado);

            // Utiliza el encabezado correspondiente al archivo de errores.
            Encabezado encabezadoErrores = new Encabezado(
                    new String[]{"registro", "error"});

            unir(entrada, dirErrores, logTemporal, hilos, "errores_",
                    "*", encabezadoErrores);

            // Publica los archivos definitivos después de completar ambas uniones.
            Files.move(salidaTemporal.toPath(), salida.toPath(),
                    StandardCopyOption.REPLACE_EXISTING);

            Files.move(logTemporal.toPath(), log.toPath(),
                    StandardCopyOption.REPLACE_EXISTING);

        } finally {

            //Borrar la carpeta temporal
            try {
                borrarCarpeta(dirTemp);
            } catch (IOException e) {
                System.err.println("Error al eliminar la carpeta temporal: " + e.getMessage());
            }
        }

        // Calcula el tiempo total después de la limpieza de los archivos temporales.
        tiempoFinCompleto = System.nanoTime();
        tiempoCompleto = (tiempoFinCompleto - tiempoInicioCompleto) / 1E6;

        //Imprimir resultados
        System.out.printf("El tiempo que llevo el proceso concurrente completo fue:  %.4f milisegundos \n", tiempoCompleto);
        System.out.printf("El tiempo que llevo solo el filtrado del proceso concurrente fue:  %.4f milisegundos \n", tiempoFiltrado);

        return new Resultado(
                leidos, aceptados, rechazados, errores,
                tiempoFinCompleto - tiempoInicioCompleto, salida, log);
    }
    
    public List<Resultado> ejecutarHilos(File entrada, File dirTemp,
            File dirFiltrado, File dirErrores, String criterio,
            String columnasPedidas, Encabezado encabezado, int hilos)
            throws IOException, InterruptedException{
        
        //Inicializar hilos
        try (ExecutorService poolHilos = Executors.newFixedThreadPool(hilos)) {
        
            String nombreArchivoOrigen = entrada.getName();
            String nombreArchivoFiltrado;
            String nombreArchivoFiltrar;
            String nombreArchivoErrores;
            File archivoFiltrar;        
            File archivoFiltrado;
            File archivoErrores;

            // Almacena las referencias a las tareas y sus resultados.
                //Usamos future, ya lo habiamos llamado desde antes, en el import, y el future es la tarea futura
            List<Future<Resultado>> futuros = new ArrayList<>();
            List<Resultado> resultados = new ArrayList<>();
            
            for(int i = 0; i < hilos; i++){

                // Recrear el nombre de la copia y crear el nombre del resultado y de los errores
                nombreArchivoFiltrado = "filtrado_"+i+"_"+nombreArchivoOrigen; 
                nombreArchivoFiltrar = "copia_"+i+"_"+nombreArchivoOrigen; 
                nombreArchivoErrores = "errores_"+i+"_"+nombreArchivoOrigen;
                    
                //Obtener las rutas completas
                archivoFiltrar = new File(dirTemp, nombreArchivoFiltrar);
                archivoFiltrado = new File(dirFiltrado, nombreArchivoFiltrado); 
                archivoErrores = new File(dirErrores, nombreArchivoErrores); 
                    
                //Mandar un hilo
                futuros.add(poolHilos.submit(new Hilo(
                        archivoFiltrar, archivoFiltrado, archivoErrores,
                        criterio, columnasPedidas, encabezado)));
            } 
            
            poolHilos.shutdown(); // Le decimos al pool que ya no acepte nuevas tareas pero que sí termine las que están en cola

            // Espera la finalización de cada trabajador y recupera sus métricas.
            try {
                for (Future<Resultado> futuro : futuros) {
                    resultados.add(futuro.get());
                }
            } catch (ExecutionException e) {
                // Conserva la causa original e incorpora su mensaje a la excepción.
                throw new IOException(
                        "Error durante el procesamiento concurrente: "
                        + e.getCause().getMessage(), e.getCause());
            }

            return resultados;
        }
    }

    public void unir(File entrada, File resultado, File salida, int hilos,
                     String prefijo, String columnasPedidas, Encabezado encabezado)
            throws IOException{
        
        // Crear el archivo salida, si ya existe truncarlo a 0 bytes
        try (FileOutputStream archivoSalida = new FileOutputStream(salida)) {
        }
        
        //Definir el nombre de salida
        String nombreArchivoOrigen = entrada.getName();
        String nombreArchivoResultado;
        nombreArchivoResultado = prefijo+"0_"+nombreArchivoOrigen;  
        
        // En el primer archivo a copiar activamos los encabezados con true para que los escriba   
        int columnas[] = Proyeccion.obtenerIndices(columnasPedidas, encabezado); // que columnas queremos copiar

        UnirArchivos u = new UnirArchivos();    

        u.copiar(new File(resultado, nombreArchivoResultado),
                salida, columnas, encabezado, true);
        
        //En los siguientes no escribimos los encabezados, por eso el false
        for(int i = 1; i < hilos; i++){
            nombreArchivoResultado = prefijo+i+"_"+nombreArchivoOrigen;  

            u.copiar(new File(resultado, nombreArchivoResultado),
                    salida, columnas, encabezado, false);
        } 
    }
}
