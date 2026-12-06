package snib;

public class Proyeccion {

    public static int[] obtenerIndices(String textoUsuario, Encabezado encabezado) {

        // El comodín representa todas las columnas del archivo.
        if (textoUsuario.trim().equals("*")) {
            int[] indices = new int[encabezado.getNumColumnas()];
            for (int i = 0; i < encabezado.getNumColumnas(); i++) {
                indices[i] = i;
            }
            return indices;
        }

        String[] partes = textoUsuario.split(",");
        int[] indices = new int[partes.length];

        for (int i = 0; i < partes.length; i++) {
            String parteNumerica = partes[i].trim();

            // Convierte la numeración de columnas desde uno a índices desde cero.
            if (parteNumerica.matches("\\d+")) {
                int numeroColumna = Integer.parseInt(parteNumerica) - 1;
                if (numeroColumna < 0 || numeroColumna >= encabezado.getNumColumnas()) {
                    throw new IllegalArgumentException("Columna fuera de rango: " + parteNumerica);
                }
                indices[i] = numeroColumna;
                continue;
            }

            // Obtiene el índice de la columna mediante su nombre.
            Integer posicion = encabezado.getIndex(partes[i]);
            if (posicion == null) {
                throw new IllegalArgumentException("Columna no encontrada: " + partes[i].trim());
            }
            indices[i] = posicion;
        }

        return indices;

    }
}