package snib;

public class InterpreteCriterio {

    public static CondicionFila interpretar(String criterio, Encabezado encabezado) {

        // Un criterio vacío o un comodín permite aceptar todos los registros.
        if (criterio.trim().isEmpty() || criterio.trim().equals("*")) {
            return campos -> true; // Siempre cumple
        }

        // Separa el criterio en columna, operador y valor de comparación.
        String[] partes = criterio.trim().split("\\s+", 3);
        if (partes.length != 3) {
            throw new IllegalArgumentException("Criterio inválido: " + criterio);
        }

        String nombreColumna = partes[0].trim();
        String operador = partes[1].trim();
        String valor = partes[2].trim();

        String[] operadoresValidos = {"=", "!=", "<", ">", "<=", ">="};
        boolean operadorValido = false;

        for (String op : operadoresValidos) {
            if (op.equals(operador)) {
                operadorValido = true;
                break;
            }
        }

        if (!operadorValido) {
            throw new IllegalArgumentException("Operador no soportado: " + operador);
        }

        // Obtiene el índice de la columna sobre la que se aplicará el filtro.
        Integer posicionColumna = Proyeccion.obtenerIndices(nombreColumna, encabezado)[0];

        return new CondicionSimple(posicionColumna, valor, operador);
    }
}