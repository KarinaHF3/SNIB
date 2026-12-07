package snib;

import java.util.Map;
import java.util.HashMap;

public class Encabezado {

    private final Map<String, Integer> mapEncabezado = new HashMap<>();
    private final int numColumnas;

    // Nombres originales de las columnas en el orden del archivo CSV.
    private final String[] encabezados;

    public Encabezado(String[] encabezadoDeLaColumna) {
        numColumnas = encabezadoDeLaColumna.length;

        encabezados = encabezadoDeLaColumna.clone();

        for (int i = 0; i < numColumnas; i++) {
            String nombreDeLaColumna = encabezadoDeLaColumna[i];
            if (nombreDeLaColumna.startsWith("\uFEFF")) {
                //es para eliminar el codigo con el se guardaba algunos archivos
                nombreDeLaColumna = nombreDeLaColumna.substring(1);
            }

            encabezados[i] = nombreDeLaColumna;

            nombreDeLaColumna = nombreDeLaColumna.trim().toLowerCase();
            //guarda la columba y elimina espacios y las mayusculas 
            if (mapEncabezado.containsKey(nombreDeLaColumna)) {
                System.err.println("Advertencia: columna duplicada: " + nombreDeLaColumna);
            } else {
                mapEncabezado.put(nombreDeLaColumna, i);
            }
            
        }
    }

    public Integer getIndex(String nombreDeLaColumna) {
        return mapEncabezado.get(nombreDeLaColumna.trim().toLowerCase());
    }

    public int getNumColumnas() {
        return numColumnas;
    }

    // Devuelve una copia de los encabezados para conservar el arreglo original.
    public String[] getEncabezados() {
        return encabezados.clone();
    }
}
