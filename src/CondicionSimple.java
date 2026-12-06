package snib;

public class CondicionSimple implements CondicionFila {
    private final int posicionColumna;
    private final String valorConElQueComparar;
    private final String operador;

    public CondicionSimple(int posicionColumna, String valorConElQueComparar, String operador) {
        this.posicionColumna = posicionColumna;
        this.valorConElQueComparar = valorConElQueComparar;
        this.operador = operador;
    }

    @Override
    public boolean cumple(String[] campos) {
        String valorEncontrado = campos[posicionColumna].trim();

        // Las comparaciones de igualdad son textuales y las de orden son numéricas.
        switch (operador) {
            case "=":
                return valorEncontrado.equals(valorConElQueComparar);
            case "!=":
                return !valorEncontrado.equals(valorConElQueComparar);
            case "<":
                return Double.parseDouble(valorEncontrado) < Double.parseDouble(valorConElQueComparar);
            case ">":
                return Double.parseDouble(valorEncontrado) > Double.parseDouble(valorConElQueComparar);
            case "<=":
                return Double.parseDouble(valorEncontrado) <= Double.parseDouble(valorConElQueComparar);
            case ">=":
                return Double.parseDouble(valorEncontrado) >= Double.parseDouble(valorConElQueComparar);
            default:
                throw new IllegalArgumentException("Operador no soportado: " + operador);
        }
    }

}