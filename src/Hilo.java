/*
HILOS
Inicializa cada hilo y lo manda a filtrar un archivo
*/
package snib;

import java.nio.file.Path;

public class Hilo implements Runnable{
    private Path entrada;
    private Path salida;
    private Path log;
    private String criterio;
    private String columnasPedidas;
    private Encabezado encabezado;
        
    
    public Hilo(Path entrada, Path salida, Path log, String criterio, String columnasPedidas, Encabezado encabezado){
        this.entrada = entrada;
        this.salida= salida;  
        this.log = log;
        this.columnasPedidas = columnasPedidas;
        this.criterio = criterio;
        this.encabezado = encabezado;
        
    }
    
    @Override
    public void run(){
        
        Filtro f = new Filtro();
        f.filtrar(entrada, salida, log, criterio, columnasPedidas, encabezado);
    }
    
}
