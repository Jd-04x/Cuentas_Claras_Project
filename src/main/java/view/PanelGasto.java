package view;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PanelGasto extends JPanel {
    private final JTextField txtDescripcion = new JTextField(22);
    private final JTextField txtMonto = new JTextField(12);
    private final JComboBox<String> cmbPagador = new JComboBox<>();
    private final JComboBox<String> cmbTipoDivision = new JComboBox<>(
            new String[]{"EQUITATIVA", "PORCENTAJES", "MONTOS"}
    );
    private final JPanel panelParticipantes = new JPanel();
    private final Map<String, JCheckBox> checks = new LinkedHashMap<>();
    private final Map<String, JTextField> detalles = new LinkedHashMap<>();
    private final JButton btnRegistrarGasto = new JButton("Registrar gasto");

    public PanelGasto() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel formulario = new JPanel(new GridLayout(4, 2, 8, 8));
        formulario.add(new JLabel("Descripción:"));
        formulario.add(txtDescripcion);
        formulario.add(new JLabel("Monto (COP):"));
        formulario.add(txtMonto);
        formulario.add(new JLabel("Pagador:"));
        formulario.add(cmbPagador);
        formulario.add(new JLabel("División:"));
        formulario.add(cmbTipoDivision);

        panelParticipantes.setLayout(new BoxLayout(panelParticipantes, BoxLayout.Y_AXIS));

        JPanel inferior = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        inferior.add(btnRegistrarGasto);

        add(formulario, BorderLayout.NORTH);
        add(new JScrollPane(panelParticipantes), BorderLayout.CENTER);
        add(inferior, BorderLayout.SOUTH);

        cmbTipoDivision.addActionListener(e -> actualizarCamposDetalle());
    }

    public void setParticipantes(List<String> participantes) {
        cmbPagador.removeAllItems();
        panelParticipantes.removeAll();
        checks.clear();
        detalles.clear();

        for (String nombre : participantes) {
            cmbPagador.addItem(nombre);

            JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
            JCheckBox chk = new JCheckBox(nombre, true);
            JTextField txtDetalle = new JTextField(6);

            checks.put(nombre, chk);
            detalles.put(nombre, txtDetalle);

            fila.add(chk);
            fila.add(new JLabel("Detalle:"));
            fila.add(txtDetalle);
            panelParticipantes.add(fila);
        }

        actualizarCamposDetalle();
        revalidate();
        repaint();
    }

    private void actualizarCamposDetalle() {
        boolean requiereDetalle = !"EQUITATIVA".equals(cmbTipoDivision.getSelectedItem());
        detalles.values().forEach(campo -> campo.setEnabled(requiereDetalle));
    }

    public String getDescripcion() {
        return txtDescripcion.getText().trim();
    }

    public String getMontoTexto() {
        return txtMonto.getText().trim();
    }

    public String getPagador() {
        return (String) cmbPagador.getSelectedItem();
    }

    public String getTipoDivision() {
        return (String) cmbTipoDivision.getSelectedItem();
    }

    public List<String> getParticipantesSeleccionados() {
        List<String> seleccionados = new ArrayList<>();
        for (Map.Entry<String, JCheckBox> entry : checks.entrySet()) {
            if (entry.getValue().isSelected()) {
                seleccionados.add(entry.getKey());
            }
        }
        return seleccionados;
    }

    public Map<String, String> getDetallesPorParticipante() {
        Map<String, String> resultado = new LinkedHashMap<>();
        for (Map.Entry<String, JTextField> entry : detalles.entrySet()) {
            if (checks.get(entry.getKey()).isSelected()) {
                resultado.put(entry.getKey(), entry.getValue().getText().trim());
            }
        }
        return resultado;
    }

    public void limpiarFormulario() {
        txtDescripcion.setText("");
        txtMonto.setText("");
        detalles.values().forEach(campo -> campo.setText(""));
    }

    public JButton getBtnRegistrarGasto() {
        return btnRegistrarGasto;
    }
}