package com.mycompany.snib;

import java.util.Map;
import java.util.HashMap;

public class Encabezado {

    private final Map<String, Integer> mapEncabezado = new HashMap<>();
    private final int numColumnas;

    public Encabezado(String[] encabezadoDeLaColumna) {
        numColumnas = encabezadoDeLaColumna.length;
        for (int i = 0; i < numColumnas; i++) {
            String nombreDeLaColumna = encabezadoDeLaColumna[i];
            if (nombreDeLaColumna.startsWith("\uFEFF")) {
                nombreDeLaColumna = nombreDeLaColumna.substring(1);
            }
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
}
