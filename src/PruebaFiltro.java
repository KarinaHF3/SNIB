package com.mycompany.snib;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class PruebaFiltro {

    public static void main(String[] args) {

        try (BufferedReader br = Files.newBufferedReader(Path.of("pruebas/muestra.csv"), StandardCharsets.UTF_8)) {

            String primera = br.readLine();
            Encabezado enc = new Encabezado(primera.split(","));
            List<String> lineas = br.lines().toList();

            String[] criterios = {
                    "anio >= 2000",
                    "especie = Panthera onca",
                    "estado != Oaxaca",
                    "5 < 2000",
                    "latitud > 18.5",
                    "especiee = Ara macao",
                    "anio >> 2000",
                    "anio"
            };

            for (String criterio : criterios) {
                System.out.println("=== " + criterio);
                try {
                    CondicionFila condicion = InterpreteCriterio.interpretar(criterio, enc);
                    for (String linea : lineas) {
                        try {
                            if (condicion.cumple(linea.split(","))) {
                                System.out.println("   PASA: " + linea);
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
