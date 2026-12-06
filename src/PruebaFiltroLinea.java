package com.mycompany.snib;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class PruebaFiltroLinea {

    public static void main(String[] args) {

        try (BufferedReader br = Files.newBufferedReader(Path.of("pruebas/muestra.csv"), StandardCharsets.UTF_8)) {

            String primera = br.readLine();
            Encabezado enc = new Encabezado(primera.split(","));
            List<String> lineas = br.lines().toList();

            String[][] casos = {
                { "anio >= 2000", "especie,estado" },
                { "especie = Panthera onca", "especie,estado" },
                { "estado != Oaxaca", "especie,estado" },
                { "5 < 2000", "especie,estado" },
                { "latitud > 18.5", "especie,estado" },
                { "especiee = Ara macao", "especie,estado" },
                { "anio >> 2000", "especie,estado" },
                { "anio", "especie,estado" },
                { "", "*" },
                { "anio >= 2000", "2, 5" },
                { "anio >= 2000", "noexiste" }
            };

            for (String[] caso : casos) {
                System.out.println("=== criterio: \"" + caso[0] + "\"  columnas: \"" + caso[1] + "\"");
                try {
                    FiltroLinea filtro = new FiltroLinea(caso[0], caso[1], enc);
                    for (String linea : lineas) {
                        try {
                            String salida = filtro.procesar(LectorCSV.parsearLinea(linea));
                            if (salida != null) {
                                System.out.println("   " + salida);
                            }
                        } catch (RuntimeException e) {
                            System.out.println("   FALLIDA: " + linea + "  (" + e.getMessage() + ")");
                        }
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("   ERROR: " + e.getMessage());
                }
            }

        } catch (IOException e) {
            System.err.println("No se pudo leer: " + e.getMessage());
        }
    }
}