
package snib;

import java.nio.file.Path;
import java.util.List;

public class Hilo implements Runnable{
    private Path entrada;
    private Path salida;
    Path log;
    List<Integer> columnas;
    int columnaFiltro;
    String valorFiltro;
        
    
    public Hilo(Path entrada, Path salida, Path log, List<Integer> columnas, int columnaFiltro,String valorFiltro){
        this.entrada = entrada;
        this.salida= salida;  
        this.columnas = columnas;
        this.columnaFiltro = columnaFiltro;
        this.valorFiltro = valorFiltro;
    }
    
    @Override
    public void run(){
        //Filtrar();
    }
    
}
