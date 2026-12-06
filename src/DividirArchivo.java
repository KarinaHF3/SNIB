/*
HILOS
Divide el archivo en la cantidad de numero de archivos seleccionada
*/
package snib;

import java.io.*;

public class DividirArchivo implements IArchivo {
    
    private String nombreArchivoOrigen = null;
    private String nombreArchivoDestino = null;
    private File objetoFile_archivoOrigen = null; // File: representacion de la ruta a un archivo o directorio, no abre ni lee contenido, sirve para consultar,crear,renombrar,eliminar
    private File objetoFile_archivoDestino = null;
    private File objetoFile_carpetaTemporal = null;
    private BufferedInputStream archivoOrigen = null; // Flujo de entrada decorador que lee bytes en bloques (buffer)
    private BufferedOutputStream archivoDestino = null; // Flujo de salida decorador que escribe bytes en bloques (buffer)
    private int bloqueBytes = 0;
    
   
    public void Dividir(File entrada, File carpetaTemporal, int numArchivos) throws IOException {
        
        nombreArchivoOrigen = entrada.getName();
        objetoFile_archivoOrigen = entrada;
        objetoFile_carpetaTemporal = carpetaTemporal;
        
        if (numArchivos <= 0) {
            throw new IllegalArgumentException("El número de archivos debe ser mayor que cero");
        }

        if(!verificarExistencia(objetoFile_archivoOrigen)){
            System.out.println("ATENCIÓN: EL SIGUIENTE ARCHIVO NO EXISTE");
            System.out.printf(" %s \n", nombreArchivoOrigen);
            throw new IOException("No existe el archivo de origen: " + nombreArchivoOrigen);
        }

        long bytes = objetoFile_archivoOrigen.length(); // El tamaño en bytes del archivo Original
        long tamPaso = (long)Math.ceil((double) bytes / numArchivos); // Calcular cuanto guardaremos en cada archivo. Techo para no perder información.

        try (BufferedInputStream flujoEntrada = new BufferedInputStream(new FileInputStream(objetoFile_archivoOrigen))) {
            archivoOrigen = flujoEntrada;

            boolean dentroDeComillas = false;

            // Omite el encabezado original antes de generar los fragmentos.
            while ((bloqueBytes = archivoOrigen.read()) != -1) {
                if (bloqueBytes == '"') {
                    dentroDeComillas = !dentroDeComillas;
                }

                if (bloqueBytes == '\n' && !dentroDeComillas) {
                    break;
                }
            }

            for (int i=0;i<numArchivos;i++){
                nombreArchivoDestino = "copia_"+i+"_"+nombreArchivoOrigen;
                objetoFile_archivoDestino = new File(objetoFile_carpetaTemporal, nombreArchivoDestino);

                try (BufferedOutputStream flujoSalida = new BufferedOutputStream(new FileOutputStream(objetoFile_archivoDestino))) {
                    archivoDestino = flujoSalida;

                    long j = 0;
                    boolean finRegistro = true;
                    dentroDeComillas = false;

                    // Escribe el bloque de bytes y completa el último registro del fragmento.
                    // El último fragmento recibe todos los bytes restantes.
                    while (i == numArchivos - 1 || j < tamPaso || !finRegistro) {
                        bloqueBytes = archivoOrigen.read();

                        if (bloqueBytes == -1) {
                            break;
                        }

                        archivoDestino.write(bloqueBytes);
                        j++;

                        // Identifica los saltos de línea que pertenecen a campos entrecomillados.
                        if (bloqueBytes == '"') {
                            dentroDeComillas = !dentroDeComillas;
                        }

                        finRegistro = bloqueBytes == '\n' && !dentroDeComillas;
                    }
                }
            }
        }
    }
}