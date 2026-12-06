import java.util.ArrayList;
import java.util.List;

/*
 Analizador de líneas CSV que separa los campos de un registro,
 considerando campos entrecomillados, comas internas y comillas
 escapadas.
 */
public class LectorCSV {

    /* Separa los campos de una línea CSV. */
    public static String[] parsearLinea(String linea) {
        List<String> campos = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean dentroDeComillas = false;

        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);

            if (c == '"') {

                // Las comillas dobles consecutivas representan
                // una comilla dentro de un campo entrecomillado.
                if (dentroDeComillas && i + 1 < linea.length()
                        && linea.charAt(i + 1) == '"') {
                    actual.append('"');
                    i++;
                } else {
                    dentroDeComillas = !dentroDeComillas;
                }

            } else if (c == ',' && !dentroDeComillas) {

                // Las comas fuera de las comillas delimitan los campos.
                campos.add(actual.toString());
                actual.setLength(0);

            } else {
                actual.append(c);
            }
        }

        // Verifica que todos los campos entrecomillados estén cerrados.
        if (dentroDeComillas) {
            throw new IllegalArgumentException(
                "Registro CSV con comillas sin cerrar."
            );
        }

        // Incorpora el último campo, incluso cuando está vacío.
        campos.add(actual.toString());

        return campos.toArray(new String[0]);
    }
}