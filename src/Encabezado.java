import java.util.Map;
import java.util.HashMap;

public class Encabezado {

    private final Map<String, Integer> mapEncabezado = new HashMap<>();
    private final int numColumnas;
    // Nombres originales de las columnas en el orden del archivo CSV.
    private final String[] encabezados;
    
    public Encabezado(String[] encabezadoDeLaColumna) {
        numColumnas = encabezadoDeLaColumna.length;

        // Copia de los encabezados para conservar su orden original.
        encabezados = encabezadoDeLaColumna.clone();

        for (int i = 0; i < numColumnas; i++) {
            String nombreDeLaColumna = encabezadoDeLaColumna[i];
            if (nombreDeLaColumna.startsWith("\uFEFF")) {
                nombreDeLaColumna = nombreDeLaColumna.substring(1);
            }
            encabezados[i] = nombreDeLaColumna;
            nombreDeLaColumna = nombreDeLaColumna.trim().toLowerCase();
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

    /* Devuelve los nombres originales de las columnas en el orden del CSV. */
    public String[] getEncabezados() {
        return encabezados.clone();
    }
}
