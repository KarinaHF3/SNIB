package snib;

import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) {
     //   SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
        Path entrada = Paths.get(
            "C:\\Users\\karol\\OneDrive\\Documentos\\Maestria\\Primer semestre\\Programacion Avanzada\\Proyecto\\Prueba\\muestra1.csv"
        );
        
        Path salida = Paths.get(
            "C:\\Users\\karol\\OneDrive\\Documentos\\Maestria\\Primer semestre\\Programacion Avanzada\\Proyecto\\Prueba\\muestra_resultado.csv"
        );
        
        Path log = Paths.get(
            "C:\\Users\\karol\\OneDrive\\Documentos\\Maestria\\Primer semestre\\Programacion Avanzada\\Proyecto\\Prueba\\muestra_errores.csv"
        );
        
        String columnasPedidas = "especie,reino";
        String criterio = "procedenciaejemplar = MachineObservation";     
        int hilos = 20;
        String[] encabezadoDeLaColumna = {""};
        Encabezado encabezado = new Encabezado(encabezadoDeLaColumna);
        
        
        try (BufferedReader br = Files.newBufferedReader(entrada, StandardCharsets.UTF_8)) {
            
            String primera = br.readLine();
            encabezado = new Encabezado(primera.split(","));
            ProcesadorConcurrente p = new ProcesadorConcurrente();
            p.procesar(entrada,salida,log,criterio,columnasPedidas,encabezado,hilos);
        
        } catch(Exception e){
        
        }
    }
}