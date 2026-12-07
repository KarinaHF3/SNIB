package snib;

public interface CondicionFila {
    // Determina si los campos de un registro cumplen con la condición de filtrado.
    boolean cumple(String[] campos);
    //verdadero o falso
}
