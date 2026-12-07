/*
HILOS
Inicializa cada hilo y lo manda a filtrar un archivo
*/
package snib;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.Callable;
//usamos el callable devuelve un valor del tipo genericoindicado, el colable no es como un hilo como tal sino como el trabajo o tarea que le avs a dar 

public class Hilo implements Callable<Resultado>{
    private File entrada;
    private File salida;
    private File log;
    private String criterio;
    private String columnasPedidas;
    private Encabezado encabezado;
        
    
    public Hilo(File entrada, File salida, File log, String criterio, String columnasPedidas, Encabezado encabezado){
        this.entrada = entrada;
        this.salida= salida;  
        this.log = log;
        this.columnasPedidas = columnasPedidas;
        this.criterio = criterio;
        this.encabezado = encabezado;
        
    }
    
    @Override
    public Resultado call() throws IOException{
        
        Filtro f = new Filtro();

        // Procesa el fragmento sin encabezado y devuelve sus métricas.
        return f.filtrar(entrada, salida, log, criterio, columnasPedidas, encabezado, false);
    }
    
}
