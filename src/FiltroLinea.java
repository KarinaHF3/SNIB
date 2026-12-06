/*
 Filtra los registros del CSV de acuerdo con un criterio
 y selecciona las columnas que formarán parte del archivo de salida.
 */

public class FiltroLinea {

    private final CondicionFila condicion;
    private final int[] columnas;
    private final int numColumnas;

    // Inicializa la condición de filtrado y las columnas de salida.
    public FiltroLinea(String criterio, String columnasPedidas, Encabezado encabezado) {
        this.condicion = InterpreteCriterio.interpretar(criterio, encabezado);
        this.columnas = Proyeccion.obtenerIndices(columnasPedidas, encabezado);
        this.numColumnas = encabezado.getNumColumnas();
    }

    /*
    Procesa los campos de un registro.
    Devuelve la línea con las columnas seleccionadas si cumple
    la condición de filtrado, o null en caso contrario.
    */
    public String procesar(String[] campos) {

        // Verifica que el registro tenga la cantidad de campos esperada.
        if (campos.length != numColumnas) {
            throw new IllegalArgumentException(
                "Cantidad de campos incorrecta. Esperados: "
                + numColumnas + ", encontrados: " + campos.length
            );
        }

        // Descarta los registros que no cumplen la condición.
        if (!condicion.cumple(campos)) {
            return null;
        }

        StringBuilder resultado = new StringBuilder();

        // Construye el registro con las columnas seleccionadas.
        for (int i = 0; i < columnas.length; i++) {
            String valor = campos[columnas[i]].trim();

            // Escapa los campos que contienen caracteres especiales del CSV.
            if (valor.contains(",") || valor.contains("\"")
                    || valor.contains("\n") || valor.contains("\r")) {
                valor = "\"" + valor.replace("\"", "\"\"") + "\"";
            }

            resultado.append(valor);

            // Separa los campos sin añadir una coma al final del registro.
            if (i < columnas.length - 1) {
                resultado.append(",");
            }
        }

        return resultado.toString();
    }
}