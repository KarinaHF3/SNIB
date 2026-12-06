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
import java.nio.charset.StandardCharsets;

public class Filtro implements IArchivo {
    
    private File objetoFile_archivoOrigen = null;
    private File objetoFile_archivoDestino = null;
    private File objetoFile_archivoErrores = null;   
    private String resultado;
    private String linea = null;
    
    
    public Resultado filtrar(File entrada, File salida, File log, String criterio, String columnasPedidas, Encabezado encabezado, boolean tieneEncabezado) throws IOException {
        
        objetoFile_archivoOrigen = entrada;
        objetoFile_archivoDestino = salida;
        objetoFile_archivoErrores = log;
        
        if(!verificarExistencia(objetoFile_archivoOrigen)){ 
            throw new IOException("No existe el archivo de origen: " + entrada);
        }

        // Contadores de los registros procesados.
        long leidos = 0;
        long aceptados = 0;
        long rechazados = 0;
        long errores = 0;

        // Registra el tiempo de inicio del procesamiento.
        long inicio = System.nanoTime();

        FiltroLinea filtro = new FiltroLinea(criterio,columnasPedidas,encabezado);

        // try-with-resources para que cierre los archivos automáticamente
        try (
        BufferedReader archivoOrigen = new BufferedReader(new FileReader(objetoFile_archivoOrigen, StandardCharsets.UTF_8));
        BufferedWriter archivoDestino = new BufferedWriter(new FileWriter(objetoFile_archivoDestino, StandardCharsets.UTF_8));
        BufferedWriter archivoErrores = new BufferedWriter(new FileWriter(objetoFile_archivoErrores, StandardCharsets.UTF_8))
        ) {

            // Omite el encabezado cuando está presente en el archivo de entrada.
            if (tieneEncabezado) {
                LectorCSV.leerRegistro(archivoOrigen);

                // Escribe los encabezados directamente en los archivos definitivos.
                int[] columnas = Proyeccion.obtenerIndices(columnasPedidas, encabezado);
                String[] titulos = encabezado.getEncabezados();

                for (int i = 0; i < columnas.length; i++) {
                    String titulo = titulos[columnas[i]];

                    if (titulo.contains(",") || titulo.contains("\"")
                            || titulo.contains("\n") || titulo.contains("\r")) {
                        titulo = "\"" + titulo.replace("\"", "\"\"") + "\"";
                    }

                    if (i > 0) archivoDestino.write(",");
                    archivoDestino.write(titulo);
                }

                archivoDestino.write("\n");
                archivoErrores.write("registro,error\n");
            }

            while((linea = LectorCSV.leerRegistro(archivoOrigen)) != null){
                leidos++;

                try {
                    String[] campos = LectorCSV.parsearLinea(linea);

                    // Verifica que el registro tenga el número esperado de campos.
                    if (campos.length != encabezado.getNumColumnas()) {
                        throw new IllegalArgumentException("Número incorrecto de campos");
                    }

                    resultado = filtro.procesar(campos);

                    if (resultado != null) {
                        archivoDestino.write(resultado + "\n");
                        aceptados++;
                    } else {
                        rechazados++;
                    }

                } catch (RuntimeException e) {
                    errores++;

                    // Escribe el registro original y el mensaje de error como campos CSV.
                    archivoErrores.write("\"" + linea.replace("\"", "\"\"") + "\",\""
                            + String.valueOf(e.getMessage()).replace("\"", "\"\"") + "\"\n");
                }
            }
        }

        // Calcula el tiempo transcurrido y devuelve las métricas del procesamiento.
        long tiempoNanos = System.nanoTime() - inicio;

        return new Resultado(leidos, aceptados, rechazados, errores,
                             tiempoNanos, salida, log);
    }
}