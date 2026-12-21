import controller.ControladorPrincipal;
import view.VistaSwing;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VistaSwing vista = new VistaSwing();
            new ControladorPrincipal(
                    vista,
                    vista.getPanelGasto(),
                    vista.getPanelGrupo(),
                    vista.getPanelHistorial(),
                    vista.getPanelLiquidacion()
            );
            vista.setVisible(true);
        });
    }
}
