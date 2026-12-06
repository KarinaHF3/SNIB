package snib;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            // Inicializa los procesadores secuencial y concurrente.
            Procesador secuencial = new ProcesadorSecuencial();
            Procesador concurrente = new ProcesadorConcurrente();

            // Crea y muestra la interfaz gráfica con ambos procesadores.
            new VentanaPrincipal(secuencial, concurrente).setVisible(true);
        });
    }
}