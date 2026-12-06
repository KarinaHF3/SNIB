package snib;

import java.util.ArrayList;
import java.util.List;
import java.io.BufferedReader;
import java.io.IOException;

public class LectorCSV {

    // Cantidad máxima de caracteres permitidos por registro.
    private static final int MAX_CARACTERES_REGISTRO = 1024 * 1024;

    public static String[] parsearLinea(String linea) {
        List<String> campos = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean dentroDeComillas = false;

        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);

            if (c == '"') {
                if (dentroDeComillas && i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                    actual.append('"');
                    i++;
                } else {
                    dentroDeComillas = !dentroDeComillas;
                }
            } else if (c == ',' && !dentroDeComillas) {
                campos.add(actual.toString());
                actual.setLength(0);
            } else {
                actual.append(c);
            }
        }

        // Detecta registros con campos entrecomillados sin cerrar.
        if (dentroDeComillas) {
            throw new IllegalArgumentException("Campo con comillas sin cerrar");
        }

        campos.add(actual.toString());

        return campos.toArray(new String[0]);
    }

    // Lee un registro completo, incluso si contiene saltos de línea entre comillas.
    public static String leerRegistro(BufferedReader archivo) throws IOException {
        StringBuilder registro = new StringBuilder();
        boolean dentroDeComillas = false;
        int caracter;

        // Lee los caracteres individualmente para limitar el tamaño del registro.
        while ((caracter = archivo.read()) != -1) {
            char c = (char) caracter;

            // Normaliza los saltos de línea CRLF y CR a LF.
            if (c == '\r') {
                archivo.mark(1);

                if (archivo.read() != '\n') {
                    archivo.reset();
                }

                c = '\n';
            }

            if (c == '"') {
                dentroDeComillas = !dentroDeComillas;
            }

            // Finaliza el registro al encontrar un salto de línea fuera de comillas.
            if (c == '\n' && !dentroDeComillas) {
                return registro.toString();
            }

            // Evita la acumulación excesiva de información en memoria.
            if (registro.length() >= MAX_CARACTERES_REGISTRO) {
                throw new IOException(
                        "El registro supera el límite máximo de caracteres permitido");
            }

            registro.append(c);
        }

        // Indica que no existen más registros por leer.
        if (registro.length() == 0) {
            return null;
        }

        return registro.toString();
    }
}