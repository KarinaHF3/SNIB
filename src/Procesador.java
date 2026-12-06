package snib;

import java.io.File;
import java.io.IOException;

// Contrato compartido por las dos implementaciones.
public interface Procesador {
    
    Resultado procesar(File entrada, File salida, File log,
                        String criterio, String columnasPedidas,
                        Encabezado encabezado, int hilos)
            throws IOException, InterruptedException;
}