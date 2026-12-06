/*
PROCESADOR SECUENCIAL
Coordina el procesamiento de un archivo CSV mediante un único hilo.
Prepara los parámetros de filtrado, genera el archivo de salida
y recupera las métricas de ejecución.
*/

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.StringJoiner;

public class ProcesadorSecuencial implements Procesador {

    @Override
    public Resultado procesar(Path entrada, Path salida, Path log,
                              List<Integer> columnas, int columnaFiltro,
                              String operador, String valorFiltro, int hilos)
            throws IOException {

        long tiempoInicio = System.nanoTime();

        // Lectura de los encabezados del archivo original.
        Encabezado encabezado;

        try (BufferedReader lector = Files.newBufferedReader(
                entrada, StandardCharsets.UTF_8)) {

            String primeraLinea = lector.readLine();

            if (primeraLinea == null) {
                throw new IOException("El archivo CSV está vacío.");
            }

            encabezado = new Encabezado(
                LectorCSV.parsearLinea(primeraLinea)
            );
        }

        // Conversión de los índices al formato utilizado por Proyeccion.
        StringJoiner seleccion = new StringJoiner(",");

        for (int columna : columnas) {
            seleccion.add(String.valueOf(columna + 1));
        }

        String columnasPedidas = seleccion.toString();

        // Construcción del criterio de filtrado.
        String criterio = (columnaFiltro + 1) + " "
                        + operador + " " + valorFiltro;

        // Archivo temporal para almacenar los registros filtrados.
        Path temporal = Files.createTempFile(
            salida.toAbsolutePath().getParent(),
            "secuencial_", ".csv"
        );

        Resultado resultado;

        try {

            // Procesamiento secuencial del archivo original.
            Filtro filtro = new Filtro();

            resultado = filtro.filtrar(
                entrada,
                temporal,
                log,
                criterio,
                columnasPedidas,
                encabezado,
                true
            );

            // Generación del CSV definitivo con su encabezado.
            try (
                BufferedWriter escritor = Files.newBufferedWriter(
                    salida, StandardCharsets.UTF_8
                );

                BufferedReader lector = Files.newBufferedReader(
                    temporal, StandardCharsets.UTF_8
                )
            ) {

                escritor.write(
                    construirEncabezado(encabezado, columnas)
                );
                escritor.newLine();

                // Copia de los registros filtrados al archivo definitivo.
                char[] buffer = new char[8192];
                int caracteresLeidos;

                while ((caracteresLeidos = lector.read(buffer)) != -1) {
                    escritor.write(buffer, 0, caracteresLeidos);
                }
            }

        } finally {

            // Eliminación del archivo temporal.
            Files.deleteIfExists(temporal);
        }

        long tiempoTotal = System.nanoTime() - tiempoInicio;

        // Consolidación de las métricas del procesamiento.
        return new Resultado(
            resultado.getLeidos(),
            resultado.getAceptados(),
            resultado.getRechazados(),
            resultado.getErrores(),
            tiempoTotal,
            resultado.getTiempoNanos(),
            salida,
            log
        );
    }

    // Construye el encabezado con las columnas seleccionadas.
    private String construirEncabezado(Encabezado encabezado,
                                       List<Integer> columnas) {

        String[] nombres = encabezado.getEncabezados();
        StringJoiner resultado = new StringJoiner(",");

        for (int columna : columnas) {
            String nombre = nombres[columna];

            // Escapa los caracteres especiales del formato CSV.
            if (nombre.contains(",") || nombre.contains("\"")
                    || nombre.contains("\n") || nombre.contains("\r")) {

                nombre = "\"" + nombre.replace("\"", "\"\"") + "\"";
            }

            resultado.add(nombre);
        }

        return resultado.toString();
    }
}