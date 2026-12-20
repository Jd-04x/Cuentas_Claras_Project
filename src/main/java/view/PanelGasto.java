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
        setLayout(new BorderLayout(14, 14));
        setBackground(TemaVisual.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        // Encabezado
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);
        JLabel titulo = new JLabel("Nuevo gasto");
        titulo.setFont(TemaVisual.FUENTE_TITULO);
        titulo.setForeground(TemaVisual.TEXTO);
        JLabel subtitulo = new JLabel("Registra el monto en pesos COP y elige cómo repartirlo.");
        subtitulo.setFont(TemaVisual.FUENTE_SUBTITULO);
        subtitulo.setForeground(TemaVisual.TEXTO_SECUNDARIO);
        header.add(titulo);
        header.add(subtitulo);

        // Tarjeta de datos del gasto
        JPanel tarjetaForm = new JPanel(new GridLayout(2, 4, 10, 8));
        tarjetaForm.setBackground(TemaVisual.TARJETA);
        tarjetaForm.setBorder(TemaVisual.bordeTarjeta());

        TemaVisual.estilizarCampo(txtDescripcion);
        TemaVisual.estilizarCampo(txtMonto);
        TemaVisual.estilizarCombo(cmbPagador);
        TemaVisual.estilizarCombo(cmbTipoDivision);

        tarjetaForm.add(crearEtiqueta("Descripción"));
        tarjetaForm.add(crearEtiqueta("Monto (COP)"));
        tarjetaForm.add(crearEtiqueta("Pagó"));
        tarjetaForm.add(crearEtiqueta("Reparto"));
        tarjetaForm.add(txtDescripcion);
        tarjetaForm.add(txtMonto);
        tarjetaForm.add(cmbPagador);
        tarjetaForm.add(cmbTipoDivision);

        // Tarjeta de participantes
        JPanel tarjetaReparto = new JPanel(new BorderLayout(8, 8));
        tarjetaReparto.setBackground(TemaVisual.TARJETA);
        tarjetaReparto.setBorder(TemaVisual.bordeTarjeta());
        tarjetaReparto.add(crearEtiqueta("¿Entre quiénes se divide?"), BorderLayout.NORTH);

        panelParticipantes.setLayout(new BoxLayout(panelParticipantes, BoxLayout.Y_AXIS));
        panelParticipantes.setBackground(TemaVisual.TARJETA);
        mostrarEstadoVacio();

        JScrollPane scroll = new JScrollPane(panelParticipantes);
        scroll.setBorder(BorderFactory.createLineBorder(TemaVisual.BORDE, 1, true));
        scroll.getViewport().setBackground(TemaVisual.TARJETA);
        tarjetaReparto.add(scroll, BorderLayout.CENTER);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 12));
        cuerpo.setOpaque(false);
        cuerpo.add(tarjetaForm, BorderLayout.NORTH);
        cuerpo.add(tarjetaReparto, BorderLayout.CENTER);

        TemaVisual.estilizarBotonPrimario(btnRegistrarGasto);
        JPanel inferior = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        inferior.setOpaque(false);
        inferior.add(btnRegistrarGasto);

        add(header, BorderLayout.NORTH);
        add(cuerpo, BorderLayout.CENTER);
        add(inferior, BorderLayout.SOUTH);

        cmbTipoDivision.addActionListener(e -> actualizarCamposDetalle());
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(TemaVisual.FUENTE_ETIQUETA);
        lbl.setForeground(TemaVisual.TEXTO);
        return lbl;
    }

    private void mostrarEstadoVacio() {
        panelParticipantes.removeAll();
        JLabel vacio = new JLabel("Primero crea el grupo en la pestaña anterior para cargar integrantes.");
        vacio.setFont(TemaVisual.FUENTE_SUBTITULO);
        vacio.setForeground(TemaVisual.TEXTO_SECUNDARIO);
        vacio.setBorder(BorderFactory.createEmptyBorder(20, 12, 20, 12));
        panelParticipantes.add(vacio);
    }

    public void setParticipantes(List<String> participantes) {
        cmbPagador.removeAllItems();
        panelParticipantes.removeAll();
        checks.clear();
        detalles.clear();

        if (participantes.isEmpty()) {
            mostrarEstadoVacio();
            revalidate();
            repaint();
            return;
        }

        for (String nombre : participantes) {
            cmbPagador.addItem(nombre);

            JPanel fila = new JPanel(new BorderLayout(10, 0));
            fila.setBackground(TemaVisual.TARJETA);
            fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            fila.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, TemaVisual.BORDE),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)
            ));

            JCheckBox chk = new JCheckBox(nombre, true);
            chk.setFont(TemaVisual.FUENTE_NORMAL);
            chk.setForeground(TemaVisual.TEXTO);
            chk.setOpaque(false);

            JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            derecha.setOpaque(false);
            JLabel lblDetalle = new JLabel("Valor:");
            lblDetalle.setFont(TemaVisual.FUENTE_SUBTITULO);
            lblDetalle.setForeground(TemaVisual.TEXTO_SECUNDARIO);

            JTextField txtDetalle = new JTextField(7);
            TemaVisual.estilizarCampo(txtDetalle);

            checks.put(nombre, chk);
            detalles.put(nombre, txtDetalle);

            derecha.add(lblDetalle);
            derecha.add(txtDetalle);
            fila.add(chk, BorderLayout.WEST);
            fila.add(derecha, BorderLayout.EAST);
            panelParticipantes.add(fila);
        }

        actualizarCamposDetalle();
        revalidate();
        repaint();
    }

    private void actualizarCamposDetalle() {
        String modo = (String) cmbTipoDivision.getSelectedItem();
        boolean requiereDetalle = !"EQUITATIVA".equals(modo);
        detalles.values().forEach(campo -> {
            campo.setEnabled(requiereDetalle);
            campo.setBackground(requiereDetalle ? Color.WHITE : TemaVisual.FONDO);
        });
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