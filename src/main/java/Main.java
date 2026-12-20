import view.VistaSwing;

import javax.swing.SwingUtilities;


public class Main {

        static void main(String[] args) {

                SwingUtilities.invokeLater(() -> {
                        VistaSwing vista = new VistaSwing();
                        vista.setVisible(true);
                });



        }
}
