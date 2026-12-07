package snib;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
//son los encargados de mostrar la interfaz, aoca funciona como un main solo que solo funciona como una interfaz que llama a cada uno para que cada clase haga su chamba, se trabaja con todas 
//las clases privadas para que estas sean solo de la interfaz
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class VentanaPrincipal extends JFrame {
    // Cantidad máxima de caracteres permitidos en el encabezado.
    private static final int MAX_CARACTERES_ENCABEZADO = 1024 * 1024;

    private final JTextField ruta = new JTextField();
    private final JButton examinar = new JButton("Examinar...");
    private final JPanel columnas = new JPanel();
    private final List<JCheckBox> casillas = new ArrayList<>();
    private final JComboBox<String> filtro = new JComboBox<>();
    private final JComboBox<String> operador = new JComboBox<>(
            new String[]{"=", "!=", ">", "<", ">=", "<="});
    private final JTextField valor = new JTextField();
    private final JComboBox<String> modo = new JComboBox<>(new String[]{"Secuencial", "Concurrente"});
    private final JSpinner hilos = new JSpinner(new SpinnerNumberModel(
            Runtime.getRuntime().availableProcessors(), 1, Integer.MAX_VALUE, 1));
    private final JButton procesar = new JButton("Procesar");
    private final JTextArea mensajes = new JTextArea(10, 45);
    private File entrada;
    private Encabezado encabezado;
    private final Procesador secuencial, concurrente;

    // Permite probar la ventana antes de integrar los motores.
    public VentanaPrincipal() { this(null, null); }

    public VentanaPrincipal(Procesador secuencial, Procesador concurrente) {
        super("SNIB Explorer");
        this.secuencial = secuencial;
        this.concurrente = concurrente;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel principal = new JPanel();
        principal.setLayout(new BoxLayout(principal, BoxLayout.Y_AXIS));
        principal.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        ruta.setEditable(false);
        JPanel archivo = new JPanel(new BorderLayout(8, 0));
        archivo.setBorder(BorderFactory.createTitledBorder("Archivo CSV"));
        archivo.add(ruta, BorderLayout.CENTER);
        archivo.add(examinar, BorderLayout.EAST);
        principal.add(archivo);
        columnas.setLayout(new BoxLayout(columnas, BoxLayout.Y_AXIS));
        JScrollPane lista = new JScrollPane(columnas);
        lista.setPreferredSize(new Dimension(600, 180));
        lista.setBorder(BorderFactory.createTitledBorder("Columnas de salida"));
        principal.add(lista);
        JPanel opciones = new JPanel(new GridLayout(5, 2, 8, 5));
        opciones.setBorder(BorderFactory.createTitledBorder("Consulta"));
        opciones.add(new JLabel("Columna del filtro:")); opciones.add(filtro);
        opciones.add(new JLabel("Operador:")); opciones.add(operador);
        opciones.add(new JLabel("Valor:")); opciones.add(valor);
        opciones.add(new JLabel("Modo:")); opciones.add(modo);
        opciones.add(new JLabel("Hilos:")); opciones.add(hilos);
        principal.add(opciones);
        principal.add(procesar);
        mensajes.setEditable(false);
        JScrollPane consola = new JScrollPane(mensajes);
        consola.setBorder(BorderFactory.createTitledBorder("Mensajes"));
        principal.add(consola);
        examinar.addActionListener(e -> seleccionarArchivo());
        procesar.addActionListener(e -> ejecutar());
        modo.addActionListener(e -> hilos.setEnabled(modo.getSelectedIndex() == 1));

        // Habilita el operador y el valor cuando se selecciona una columna de filtro.
        filtro.addActionListener(e -> {
            boolean activo = filtro.getSelectedIndex() > 0;
            operador.setEnabled(activo);
            valor.setEnabled(activo);
        });

        operador.setEnabled(false);
        valor.setEnabled(false);
        hilos.setEnabled(false);
        procesar.setEnabled(false);
        setContentPane(principal);
        pack();
        setLocationRelativeTo(null);
    }

    private JFileChooser selectorCSV() {
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new FileNameExtensionFilter("Archivos CSV", "csv"));
        return selector;
    }

    private void seleccionarArchivo() {
        JFileChooser selector = selectorCSV();
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File candidato = selector.getSelectedFile();
        try {
            List<String> nombres = leerEncabezados(candidato);

            // Almacena los encabezados para utilizarlos durante el procesamiento.
            encabezado = new Encabezado(nombres.toArray(new String[0]));

            entrada = candidato;
            ruta.setText(entrada.toString());
            columnas.removeAll(); casillas.clear(); filtro.removeAllItems();

            // Permite seleccionar columnas de salida sin aplicar un filtro.
            filtro.addItem("Sin filtro");

            for (int i = 0; i < nombres.size(); i++) {
                String etiqueta = (i + 1) + ". " + nombres.get(i);
                JCheckBox casilla = new JCheckBox(etiqueta, true);
                casillas.add(casilla); columnas.add(casilla); filtro.addItem(etiqueta);
            }
            columnas.revalidate(); columnas.repaint();
            procesar.setEnabled(true);
            mensaje("Archivo seleccionado: " + entrada + " | Columnas: " + nombres.size());
        } catch (IOException ex) { mensaje("Error: " + ex.getMessage()); }
    }

    // Lee solo el primer registro CSV; admite comillas y campos multilínea.
    static List<String> leerEncabezados(File archivo) throws IOException {
        try (PushbackReader lector = new PushbackReader(
                new BufferedReader(new FileReader(archivo, StandardCharsets.UTF_8)), 1)) {
            List<String> nombres = new ArrayList<>();
            StringBuilder campo = new StringBuilder();
            boolean comillas = false, cerrado = false, hayDatos = false;

            // Contabiliza los caracteres leídos del encabezado.
            int caracteres = 0;

            int c = lector.read();
            if (c == 0xFEFF) c = lector.read(); // BOM UTF-8

            while (c != -1) {

                // Evita acumular un encabezado excesivamente grande en memoria.
                if (++caracteres > MAX_CARACTERES_ENCABEZADO) {
                    throw new IOException(
                            "El encabezado supera el límite máximo de caracteres permitido");
                }

                hayDatos = true;
                if (comillas) {
                    if (c == '"') {
                        int siguiente = lector.read();

                        if (siguiente == '"') {
                            // Contabiliza el segundo carácter de las comillas escapadas.
                            if (++caracteres > MAX_CARACTERES_ENCABEZADO) {
                                throw new IOException(
                                        "El encabezado supera el límite máximo de caracteres permitido");
                            }

                            campo.append('"');
                        }
                        else {
                            comillas = false;
                            cerrado = true;
                            if (siguiente != -1) lector.unread(siguiente);
                        }
                    } else campo.append((char)c);
                } else if (c == ',' || c == '\n' || c == '\r') {
                    nombres.add(campo.toString()); campo.setLength(0); cerrado = false;
                    if (c != ',') return validarEncabezados(nombres);
                } else if (c == '"' && campo.length() == 0 && !cerrado) comillas = true;
                else {
                    if (cerrado || c == '"') throw new IOException("Encabezado CSV malformado");
                    campo.append((char)c);
                }
                c = lector.read();
            }

            if (!hayDatos || comillas) throw new IOException("Encabezado vacío o incompleto");
            nombres.add(campo.toString());
            return validarEncabezados(nombres);
        }
    }

    private static List<String> validarEncabezados(List<String> nombres) throws IOException {
        if (nombres.size() == 1 && nombres.get(0).isBlank()) throw new IOException("Encabezado vacío");
        return nombres;
    }

    private void ejecutar() {
        List<Integer> seleccion = new ArrayList<>();
        for (int i = 0; i < casillas.size(); i++) if (casillas.get(i).isSelected()) seleccion.add(i);
        if (seleccion.isEmpty()) { mensaje("Selecciona al menos una columna."); return; }

        Procesador motor = modo.getSelectedIndex() == 0 ? secuencial : concurrente;
        if (motor == null) { mensaje("Modo aún no integrado. Columnas: " + seleccion + "; filtro: " + filtro.getSelectedItem() + " " + operador.getSelectedItem() + " " + valor.getText()); return; }

        // Convierte las columnas seleccionadas en índices desde uno.
        StringBuilder columnasPedidas = new StringBuilder();

        for (int i = 0; i < seleccion.size(); i++) {
            if (i > 0) columnasPedidas.append(",");
            columnasPedidas.append(seleccion.get(i) + 1);
        }

        // Construye el criterio con la columna, el operador y el valor seleccionado.
        int indice = filtro.getSelectedIndex();
        String buscado = valor.getText();

        String criterio = indice == 0 ? "*" :
                indice + " " + operador.getSelectedItem() + " " + buscado;

        String columnasSolicitadas = columnasPedidas.toString();

        // Valida los parámetros antes de iniciar el procesamiento.
        try {
            Proyeccion.obtenerIndices(columnasSolicitadas, encabezado);
            InterpreteCriterio.interpretar(criterio, encabezado);

            if (indice > 0 && !operador.getSelectedItem().equals("=")
                    && !operador.getSelectedItem().equals("!=")) {
                Double.parseDouble(buscado.trim());
            }
        } catch (IllegalArgumentException ex) {
            mensaje("Criterio o columnas inválidas: " + ex.getMessage());
            return;
        }

        JFileChooser selector = selectorCSV();
        selector.setSelectedFile(new File("resultado.csv"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File salida = selector.getSelectedFile().getAbsoluteFile();
        File origen = entrada.getAbsoluteFile();
        File log = new File(salida.getParentFile(), salida.getName() + ".errores.csv");

        File metricas = new File(salida.getParentFile(), "metricas.csv");

        try {
            // Compara las rutas canónicas para evitar sobrescribir el archivo de entrada.
            if (origen.getCanonicalFile().equals(salida.getCanonicalFile()) ||
                origen.getCanonicalFile().equals(log.getCanonicalFile()) ||
                salida.getCanonicalFile().equals(log.getCanonicalFile())) {
                mensaje("Las rutas de entrada, salida y log deben ser distintas."); return;
            }
            // Protege el historial de métricas y los archivos de procesamiento.
            if (metricas.getCanonicalFile().equals(origen.getCanonicalFile()) ||
                metricas.getCanonicalFile().equals(salida.getCanonicalFile()) ||
                metricas.getCanonicalFile().equals(log.getCanonicalFile())) {
                mensaje("El archivo metricas.csv debe ser distinto de la entrada, salida y log."); return;
            }
        } catch (IOException ex) { mensaje("Error al validar rutas: " + ex.getMessage()); return; }

        if ((salida.exists() || log.exists()) && JOptionPane.showConfirmDialog(this,
                "¿Sobrescribir la salida y/o el log existentes?", "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        int cantidad = modo.getSelectedIndex() == 0 ? 1 : (Integer) hilos.getValue();

        String modoSeleccionado = (String) modo.getSelectedItem();

        habilitar(false);
        mensaje("Procesando archivo...");
        mensaje("Modo: " + modoSeleccionado + " | Hilos: " + cantidad);

        new SwingWorker<Resultado, String>() {
            @Override protected Resultado doInBackground() throws Exception {
                Resultado resultado = motor.procesar(origen, salida, log, criterio,
                        columnasSolicitadas, encabezado, cantidad);

                // Registra las métricas sin incluir la escritura del historial en el tiempo medido.
                try {
                    guardarMetricas(metricas, origen, modoSeleccionado, cantidad,
                            columnasSolicitadas, criterio, resultado);
                    publish("Métricas: " + metricas);
                } catch (IOException ex) {
                    publish("No se pudieron guardar las métricas: " + ex.getMessage());
                }
                return resultado;
            }

            @Override protected void process(List<String> textos) {
                for (String texto : textos) mensaje(texto);
            }

            @Override protected void done() {
                try { mostrarResultado(get()); }
                catch (InterruptedException ex) { Thread.currentThread().interrupt(); mensaje("Ejecución interrumpida."); }
                catch (ExecutionException ex) { mensaje("Error: " + ex.getCause()); }
                finally { habilitar(true); }
            }
        }.execute();
    }

    // Agrega una fila al historial y escribe el encabezado si el archivo está vacío.
    private static void guardarMetricas(File archivo, File origen, String modo,
            int hilos, String columnas, String criterio, Resultado r) throws IOException {
        boolean escribirEncabezado = archivo.length() == 0;
        try (BufferedWriter escritor = new BufferedWriter(
                new FileWriter(archivo, StandardCharsets.UTF_8, true))) {
            if (escribirEncabezado) {
                escritor.write("fecha_hora,archivo,modo,hilos,columnas,criterio,leidos,aceptados,"
                        + "rechazados,errores,tiempo_segundos,registros_por_segundo");
                escritor.newLine();
            }
            escritor.write(campoCSV(LocalDateTime.now().toString()) + ","
                    + campoCSV(origen.getAbsolutePath()) + "," + campoCSV(modo) + ","
                    + hilos + "," + campoCSV(columnas) + "," + campoCSV(criterio) + ","
                    + r.getLeidos() + "," + r.getAceptados() + "," + r.getRechazados() + ","
                    + r.getErrores() + "," + r.getTiempoSegundos() + ","
                    + r.getRegistrosPorSegundo());
            escritor.newLine();
        }
    }

    // Escapa las comillas y protege los campos de texto del CSV.
    private static String campoCSV(String texto) {
        return "\"" + texto.replace("\"", "\"\"") + "\"";
    }

    private void habilitar(boolean activo) {
        examinar.setEnabled(activo); procesar.setEnabled(activo); filtro.setEnabled(activo);
        operador.setEnabled(activo && filtro.getSelectedIndex() > 0);
        valor.setEnabled(activo && filtro.getSelectedIndex() > 0);
        modo.setEnabled(activo);
        hilos.setEnabled(activo && modo.getSelectedIndex() == 1);
        for (JCheckBox casilla : casillas) casilla.setEnabled(activo);
        setDefaultCloseOperation(activo ? EXIT_ON_CLOSE : DO_NOTHING_ON_CLOSE);
    }

    private void mostrarResultado(Resultado r) {
        mensaje("Leídos: " + r.getLeidos()); mensaje("Aceptados: " + r.getAceptados());
        mensaje("Rechazados: " + r.getRechazados()); mensaje("Errores: " + r.getErrores());
        mensaje(String.format("Tiempo: %.3f s | Registros/s: %.2f", r.getTiempoSegundos(), r.getRegistrosPorSegundo()));
        mensaje("Salida: " + r.getSalida()); mensaje("Log: " + r.getLog());
    }

    private void mensaje(String texto) {
        mensajes.append(texto + "\n"); mensajes.setCaretPosition(mensajes.getDocument().getLength());
    }
}
