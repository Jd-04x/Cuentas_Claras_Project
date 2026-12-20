package view;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class VistaSwing extends JFrame implements Vista {
    private final PanelGrupo panelGrupo = new PanelGrupo();
    private final PanelGasto panelGasto = new PanelGasto();

    public VistaSwing() {
        super("Cuentas Claras");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(680, 520);
        setMinimumSize(new Dimension(620, 480));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(TemaVisual.FONDO);

        // Barra superior de marca
        JPanel barraMarca = new JPanel(new BorderLayout());
        barraMarca.setBackground(TemaVisual.PRIMARIO);
        barraMarca.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel lblApp = new JLabel("Cuentas Claras");
        lblApp.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblApp.setForeground(Color.WHITE);

        JLabel lblTag = new JLabel("Reparte gastos sin perder un peso");
        lblTag.setFont(TemaVisual.FUENTE_SUBTITULO);
        lblTag.setForeground(new Color(219, 234, 254));

        barraMarca.add(lblApp, BorderLayout.WEST);
        barraMarca.add(lblTag, BorderLayout.EAST);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(TemaVisual.FUENTE_ETIQUETA);
        pestanas.setBackground(TemaVisual.FONDO);
        pestanas.addTab("  1. Grupo y Participantes  ", panelGrupo);
        pestanas.addTab("  2. Registrar Gasto  ", panelGasto);

        add(barraMarca, BorderLayout.NORTH);
        add(pestanas, BorderLayout.CENTER);
    }

    public PanelGrupo getPanelGrupo() {
        return panelGrupo;
    }

    public PanelGasto getPanelGasto() {
        return panelGasto;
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
}