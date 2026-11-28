package com.mycompany.snib;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class PruebaEncabezado {

    public static void main(String[] args) {

        try (BufferedReader br = Files.newBufferedReader(Path.of("pruebas/muestra.csv"), StandardCharsets.UTF_8)) {

            String primera = br.readLine();     // lee la línea del encabezado
            System.out.println("Encabezado leído: " + primera);

            // TÚ (1): parte "primera" por comas y guárdalo en un arreglo de String
            String[] nombres = primera.split(",");

            // TÚ (2): crea tu objeto Encabezado pasándole "nombres"
            Encabezado enc = new Encabezado(nombres);

            // TÚ (3): imprime lo que devuelve tu método para "especie"
            System.out.println("especie -> " + enc.getIndex("especie"));

            // TÚ (4): repite la línea de arriba para "estado", "Estado", "noexiste" e "id"
            System.out.println("estado -> " + enc.getIndex("estado"));
            System.out.println("Estado -> " + enc.getIndex("Estado"));
            System.out.println("noexiste -> " + enc.getIndex("noexiste"));
            System.out.println("id -> " + enc.getIndex("id"));
            System.out.println(enc.getNumColumnas() + " columnas en total.");
            
        } catch (IOException e) {
            System.err.println("No se pudo leer: " + e.getMessage());
        }
        
    }
}