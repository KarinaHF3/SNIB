package com.mycompany.snib;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class PruebaProyeccion {

    public static void main(String[] args) {

        try (BufferedReader br = Files.newBufferedReader(Path.of("pruebas/muestra.csv"), StandardCharsets.UTF_8)) {

            String primera = br.readLine();
            Encabezado enc = new Encabezado(primera.split(","));

            String[] casos = { 
                "*", 
                "1,2,3", 
                "especie,estado,id", 
                "especie,estado,noexiste", 
                "especie,estado,1000", 
                "especie,estado,-1" 
            };

            for (String caso : casos) {
                try {
                    int[] resultado = Proyeccion.obtenerIndices(caso, enc);
                    System.out.println(caso + " -> " + Arrays.toString(resultado));
                } catch (IllegalArgumentException e) {
                    System.out.println(caso + " -> ERROR: " + e.getMessage());
                }
            }

        } catch (IOException e) {
            System.err.println("No se pudo leer: " + e.getMessage());
        }
    }
}