package view;
import javax.swing.*;
import java.util.List;

public class VistaSwing extends JFrame implements Vista {
    private final PanelGrupo panelGrupo = new PanelGrupo();
    private final PanelGasto panelGasto = new PanelGasto();

    public VistaSwing() {
        super("Cuentas Claras");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(560, 420);
        setLocationRelativeTo(null);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Grupo", panelGrupo);
        pestanas.addTab("Gasto", panelGasto);
        add(pestanas);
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
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void mostrarInfo(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }
}