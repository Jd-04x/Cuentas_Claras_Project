import view.VistaSwing;
import controller.*;
import javax.swing.SwingUtilities;


public class Main {

        static void main(String[] args) {

                SwingUtilities.invokeLater(() -> {
                        VistaSwing vista = new VistaSwing();
                        ControladorPrincipal control= new ControladorPrincipal(vista.getPanelGasto(),vista.getPanelGrupo());
                        vista.setVisible(true);
                });


        }
}
