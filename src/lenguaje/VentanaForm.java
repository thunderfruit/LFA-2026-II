package lenguaje;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;
import java_cup.runtime.Symbol;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// Los componentes se diseñan en VentanaForm.form (GUI Designer); aquí solo va la lógica
public class VentanaForm {
    static final String EJEMPLO = """
            Alexa, enciende.
            Alexa, enciende las luces de la sala.
            Alexa, luces del cuarto al 40%.
            Alexa, clima en Trujillo.
            Alexa, horario.
            Alexa, volumen al 70.
            Alexa, sube el volumen.
            Alexa, apaga las luces de la sala.
            Alexa, volumen sala.
            Alexa, apagado.
            """;
    static final Font MONO = new Font(Font.MONOSPACED, Font.PLAIN, 14);
    static final Color ROJO = new Color(0xC62828), VERDE = new Color(0x2E7D32), GRIS = new Color(0x757575);

    private JPanel panel;
    private JSplitPane division;
    private JTextArea entrada;
    private JTextPane salida;
    private JTable tabla;
    private JButton analizar;
    private JButton limpiar;
    private JButton ejemplo;
    private JLabel estado;

    final DefaultTableModel tokens = new DefaultTableModel(new String[]{"Línea", "Columna", "Token", "Lexema"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public VentanaForm() {
        entrada.setText(EJEMPLO);
        entrada.setFont(MONO);
        entrada.setMargin(new Insets(6, 6, 6, 6));
        salida.setFont(MONO);
        tabla.setModel(tokens);
        tabla.setFont(MONO);

        analizar.addActionListener(e -> analizar());
        limpiar.addActionListener(e -> { entrada.setText(""); entrada.requestFocus(); });
        ejemplo.addActionListener(e -> entrada.setText(EJEMPLO));
    }

    public static void main(String[] args) {
        configurarEscala();  // debe ir antes de crear cualquier ventana
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            } catch (Exception ignored) {
                // si Nimbus no está disponible se usa el look por defecto
            }
            VentanaForm v = new VentanaForm();

            JFrame f = new JFrame("Simulador Alexa — Analizador léxico y sintáctico");
            f.setContentPane(v.panel);
            f.getRootPane().registerKeyboardAction(e -> v.analizar(),
                    KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, KeyEvent.CTRL_DOWN_MASK),
                    JComponent.WHEN_IN_FOCUSED_WINDOW);
            // Arranca ocupando el 70% de la pantalla; las letras se ajustan al tamaño de la ventana
            Dimension pantalla = Toolkit.getDefaultToolkit().getScreenSize();
            f.setSize(pantalla.width * 7 / 10, pantalla.height * 7 / 10);
            f.addComponentListener(new ComponentAdapter() {
                @Override public void componentResized(ComponentEvent e) {
                    float escala = Math.min(f.getWidth() / 1000f, f.getHeight() / 600f);
                    escalar(f.getContentPane(), Math.max(12f, 14f * escala));
                }
            });
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }

    // Java en Linux no detecta la escala del escritorio (Windows y macOS escalan solos). Se calcula con la
    // resolución nativa de las pantallas conectadas; se usa la menor para no agrandar de más en un proyector.
    static void configurarEscala() {
        if (System.getProperty("sun.java2d.uiScale") != null || !System.getProperty("os.name").startsWith("Linux")) return;
        int alto = Integer.MAX_VALUE;
        try (DirectoryStream<Path> conectores = Files.newDirectoryStream(Path.of("/sys/class/drm"), "card*-*")) {
            for (Path c : conectores) {
                if (!Files.readString(c.resolve("status")).trim().equals("connected")) continue;
                List<String> modos = Files.readAllLines(c.resolve("modes"));  // el primero es el nativo, ej. 2880x1800
                if (!modos.isEmpty()) alto = Math.min(alto, Integer.parseInt(modos.get(0).replaceAll("^\\d+x(\\d+).*", "$1")));
            }
        } catch (IOException | RuntimeException ignored) {
            return;  // sin información: escala normal
        }
        if (alto != Integer.MAX_VALUE) System.setProperty("sun.java2d.uiScale", String.valueOf(escalaPara(alto)));
    }

    // 1080 → 1.0, 1440/1800 → 1.5, 2160 → 2.0 (pasos de 0.5)
    static double escalaPara(int alto) {
        return Math.max(1, Math.round(alto / 1080.0 * 2) / 2.0);
    }

    void analizar() {
        String texto = entrada.getText();
        int nTokens = llenarTokens(texto);

        salida.setText("");
        int errores = 0;
        for (String linea : ejecutarParser(texto).split("\n")) {
            if (linea.isBlank()) continue;
            boolean error = linea.startsWith("Error");
            if (error) errores++;
            escribir(linea, error ? ROJO : linea.contains("asistente apagado") ? GRIS : VERDE, error);
        }
        estado.setText(" " + nTokens + " tokens · " + errores + (errores == 1 ? " error" : " errores"));
        estado.setForeground(errores == 0 ? VERDE : ROJO);
    }

    // Pasada solo léxica para la tabla de tokens
    int llenarTokens(String texto) {
        tokens.setRowCount(0);
        Lexer lexer = new Lexer(new StringReader(texto));
        lexer.alError = msg -> tokens.addRow(new Object[]{"", "", "ERROR", msg});
        int n = 0;
        try {
            for (Symbol s = lexer.next_token(); s.sym != sym.EOF; s = lexer.next_token(), n++) {
                tokens.addRow(new Object[]{s.left, s.right, sym.terminalNames[s.sym], lexer.yytext()});
            }
        } catch (IOException ignored) {
            // no ocurre: se lee de un String
        }
        return n;
    }

    // El parser responde por System.out y reporta errores por System.err; capturamos ambos
    static String ejecutarParser(String texto) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream captura = new PrintStream(buffer, true);
        PrintStream out = System.out, err = System.err;
        System.setOut(captura);
        System.setErr(captura);
        try {
            new Parser(new Lexer(new StringReader(texto))).parse();
        } catch (Exception | Error ex) {
            captura.println("Error: " + ex.getMessage());
        } finally {
            System.setOut(out);
            System.setErr(err);
        }
        return buffer.toString();
    }

    // Aplica el tamaño de letra a toda la ventana (incluye títulos de bordes y alto de filas)
    static void escalar(Component c, float tamano) {
        c.setFont(c.getFont().deriveFont(tamano));
        if (c instanceof JTable t) t.setRowHeight(Math.round(tamano * 1.6f));
        if (c instanceof JComponent jc && jc.getBorder() instanceof TitledBorder b) {
            b.setTitleFont(c.getFont());
        }
        if (c instanceof Container padre) {
            for (Component hijo : padre.getComponents()) escalar(hijo, tamano);
        }
    }

    void escribir(String linea, Color color, boolean negrita) {
        SimpleAttributeSet estilo = new SimpleAttributeSet();
        StyleConstants.setForeground(estilo, color);
        StyleConstants.setBold(estilo, negrita);
        try {
            StyledDocument doc = salida.getStyledDocument();
            doc.insertString(doc.getLength(), linea + "\n", estilo);
        } catch (BadLocationException ignored) {
            // no ocurre: siempre insertamos al final
        }
    }

    {
// GUI initializer generated by IntelliJ IDEA GUI Designer
// >>> IMPORTANT!! <<<
// DO NOT EDIT OR ADD ANY CODE HERE!
        $$$setupUI$$$();
    }

    /**
     * Method generated by IntelliJ IDEA GUI Designer
     * >>> IMPORTANT!! <<<
     * DO NOT edit this method OR call it in your code!
     *
     * @noinspection ALL
     */
    private void $$$setupUI$$$() {
        panel = new JPanel();
        panel.setLayout(new GridLayoutManager(2, 1, new Insets(8, 8, 4, 8), -1, 4));
        division = new JSplitPane();
        division.setResizeWeight(0.5);
        panel.add(division, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        final JPanel panel1 = new JPanel();
        panel1.setLayout(new GridLayoutManager(2, 1, new Insets(0, 0, 0, 0), -1, -1));
        division.setLeftComponent(panel1);
        final JScrollPane scrollPane1 = new JScrollPane();
        panel1.add(scrollPane1, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        scrollPane1.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(), "Órdenes", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, null, null));
        entrada = new JTextArea();
        entrada.setColumns(40);
        entrada.setRows(20);
        scrollPane1.setViewportView(entrada);
        final JPanel panel2 = new JPanel();
        panel2.setLayout(new GridLayoutManager(1, 4, new Insets(4, 0, 0, 0), -1, -1));
        panel1.add(panel2, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        analizar = new JButton();
        analizar.setText("▶ Analizar");
        panel2.add(analizar, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        limpiar = new JButton();
        limpiar.setText("Limpiar");
        panel2.add(limpiar, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        ejemplo = new JButton();
        ejemplo.setText("Cargar ejemplo");
        panel2.add(ejemplo, new GridConstraints(0, 2, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer1 = new Spacer();
        panel2.add(spacer1, new GridConstraints(0, 3, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, 1, null, null, null, 0, false));
        final JTabbedPane tabbedPane1 = new JTabbedPane();
        division.setRightComponent(tabbedPane1);
        final JScrollPane scrollPane2 = new JScrollPane();
        tabbedPane1.addTab("Respuestas de Alexa", scrollPane2);
        salida = new JTextPane();
        salida.setEditable(false);
        scrollPane2.setViewportView(salida);
        final JScrollPane scrollPane3 = new JScrollPane();
        tabbedPane1.addTab("Tokens (léxico)", scrollPane3);
        tabla = new JTable();
        tabla.setAutoCreateRowSorter(true);
        scrollPane3.setViewportView(tabla);
        estado = new JLabel();
        estado.setText(" Escribe órdenes y presiona Analizar (Ctrl+Enter)");
        panel.add(estado, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return panel;
    }
}
