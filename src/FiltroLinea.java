package snib;

public class FiltroLinea {
    private final CondicionFila condicion;
    private final int[] columnas;

    public FiltroLinea(String criterio, String columnasPedidas, Encabezado encabezado) {
        this.condicion = InterpreteCriterio.interpretar(criterio, encabezado);
        this.columnas = Proyeccion.obtenerIndices(columnasPedidas, encabezado);
    }

    public String procesar(String[] campos) {
        // Descarta los registros que no cumplen con el criterio de filtrado.
        if (!condicion.cumple(campos)) {
            return null;
        }

        StringBuilder resultado = new StringBuilder();

        for (int i = 0; i < columnas.length; i++) {
            String valor = campos[columnas[i]].trim();

            // Protege los campos que contienen comas, comillas o saltos de línea.
            if (valor.contains(",") || valor.contains("\"")
                    || valor.contains("\n") || valor.contains("\r")) {
                valor = "\"" + valor.replace("\"", "\"\"") + "\"";
            }

            resultado.append(valor);

            if (i < columnas.length - 1) {
                resultado.append(",");
            }
        }

        return resultado.toString();
    }
}