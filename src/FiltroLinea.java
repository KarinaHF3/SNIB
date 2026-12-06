package com.mycompany.snib;

public class FiltroLinea {
    private final CondicionFila condicion;
    private final int[] columnas;

    public FiltroLinea(String criterio, String columnasPedidas, Encabezado encabezado) {
        this.condicion = InterpreteCriterio.interpretar(criterio, encabezado);
        this.columnas = Proyeccion.obtenerIndices(columnasPedidas, encabezado);
    }

    public String procesar(String[] campos) {
        if (!condicion.cumple(campos)) {
            return null;
        }
        StringBuilder resultado = new StringBuilder();
        for (int i = 0; i < columnas.length; i++) {
            String valor = campos[columnas[i]].trim();
            if (valor.contains(",") || valor.contains("\"")) {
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
