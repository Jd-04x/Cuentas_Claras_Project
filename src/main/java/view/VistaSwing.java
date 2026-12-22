package view;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public class VistaSwing extends JFrame implements Vista {
    private final PanelGrupo panelGrupo = new PanelGrupo();
    private final PanelGasto panelGasto = new PanelGasto();
    private final PanelHistorial panelHistorial = new PanelHistorial();
    private final PanelLiquidacion panelLiquidacion = new PanelLiquidacion();
    private final JTabbedPane pestanas = new JTabbedPane();
    private final JButton btnCargarJson = new JButton("Cargar JSON");
    private final JButton btnGuardarJson = new JButton("Guardar JSON");

    public VistaSwing() {
        super("Cuentas Claras");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 620);
        setMinimumSize(new Dimension(740, 520));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(TemaVisual.FONDO);

        // Barra superior de marca y acciones de archivo
        JPanel barraMarca = new JPanel(new BorderLayout(16, 0));
        barraMarca.setBackground(TemaVisual.PRIMARIO);
        barraMarca.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JPanel izquierdaMarca = new JPanel(new GridLayout(2, 1, 0, 1));
        izquierdaMarca.setOpaque(false);

        JLabel lblApp = new JLabel("Cuentas Claras");
        lblApp.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblApp.setForeground(Color.WHITE);

        JLabel lblTag = new JLabel("Reparte gastos sin perder un peso");
        lblTag.setFont(TemaVisual.FUENTE_SUBTITULO);
        lblTag.setForeground(new Color(219, 234, 254));

        izquierdaMarca.add(lblApp);
        izquierdaMarca.add(lblTag);

        estilizarBotonBarra(btnCargarJson);
        estilizarBotonBarra(btnGuardarJson);

        JPanel accionesArchivo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        accionesArchivo.setOpaque(false);
        accionesArchivo.add(btnCargarJson);
        accionesArchivo.add(btnGuardarJson);

        barraMarca.add(izquierdaMarca, BorderLayout.WEST);
        barraMarca.add(accionesArchivo, BorderLayout.EAST);

        pestanas.setFont(TemaVisual.FUENTE_ETIQUETA);
        pestanas.setBackground(TemaVisual.FONDO);
        pestanas.addTab("  1. Grupo  ", panelGrupo);
        pestanas.addTab("  2. Registrar Gasto  ", panelGasto);
        pestanas.addTab("  3. Historial de Gastos  ", panelHistorial);
        pestanas.addTab("  4. Saldos y Liquidación  ", panelLiquidacion);

        add(barraMarca, BorderLayout.NORTH);
        add(pestanas, BorderLayout.CENTER);
    }

    private void estilizarBotonBarra(JButton boton) {
        boton.setFont(TemaVisual.FUENTE_ETIQUETA);
        boton.setBackground(Color.WHITE);
        boton.setForeground(TemaVisual.PRIMARIO);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public PanelGrupo getPanelGrupo() {
        return panelGrupo;
    }

    public PanelGasto getPanelGasto() {
        return panelGasto;
    }

    public PanelHistorial getPanelHistorial() {
        return panelHistorial;
    }

    public PanelLiquidacion getPanelLiquidacion() {
        return panelLiquidacion;
    }

    public JButton getBtnCargarJson() {
        return btnCargarJson;
    }

    public JButton getBtnGuardarJson() {
        return btnGuardarJson;
    }

    @Override
    public void actualizarParticipantes(List<String> participantes) {
        panelGrupo.setParticipantes(participantes);
        panelGasto.setParticipantes(participantes);
    }

    @Override
    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Atención", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void mostrarInfo(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Cuentas Claras", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public boolean confirmarAccion(String mensaje) {
        int respuesta = JOptionPane.showConfirmDialog(
                this,
                mensaje,
                "Confirmar acción",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        return respuesta == JOptionPane.YES_OPTION;
    }

    @Override
    public void mostrarPestanaGasto() {
        pestanas.setSelectedComponent(panelGasto);
    }

    @Override
    public void mostrarPestanaHistorial() {
        pestanas.setSelectedComponent(panelHistorial);
    }

    @Override
    public Path seleccionarArchivoGuardar(String nombreSugerido) {
        JFileChooser chooser = crearSelectorJson("Guardar grupo como JSON");
        String base = (nombreSugerido == null || nombreSugerido.isBlank()) ? "grupo" : nombreSugerido.trim();
        String limpio = base.replaceAll("[\\\\/:*?\"<>|]+", "_").replaceAll("\\s+", "_");
        if (!limpio.toLowerCase(Locale.ROOT).endsWith(".json")) {
            limpio = limpio + ".json";
        }
        chooser.setSelectedFile(new File(limpio));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        File archivo = chooser.getSelectedFile();
        if (!archivo.getName().toLowerCase(Locale.ROOT).endsWith(".json")) {
            archivo = new File(archivo.getParentFile(), archivo.getName() + ".json");
        }
        if (archivo.exists()) {
            boolean sobrescribir = confirmarAccion(
                    "El archivo \"" + archivo.getName() + "\" ya existe. ¿Deseas sobrescribirlo?"
            );
            if (!sobrescribir) {
                return null;
            }
        }
        return archivo.toPath();
    }

    @Override
    public Path seleccionarArchivoAbrir() {
        JFileChooser chooser = crearSelectorJson("Cargar grupo desde JSON");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        return chooser.getSelectedFile().toPath();
    }

    private JFileChooser crearSelectorJson(String tituloDialogo) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(tituloDialogo);
        FileNameExtensionFilter filtro = new FileNameExtensionFilter("Archivos JSON (*.json)", "json");
        chooser.setFileFilter(filtro);
        chooser.setAcceptAllFileFilterUsed(true);
        return chooser;
    }

    @Override
    public void registrarAccionGuardar(Runnable accion) {
        btnGuardarJson.addActionListener(e -> accion.run());
    }

    @Override
    public void registrarAccionCargar(Runnable accion) {
        btnCargarJson.addActionListener(e -> accion.run());
    }
}
