package view;

import model.*;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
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
    private final Map<String, JLabel> etiquetasDetalle = new LinkedHashMap<>();
    private final Map<String, JTextField> detalles = new LinkedHashMap<>();
    private final JLabel lblTitulo = new JLabel("Nuevo gasto");
    private final JLabel lblSubtitulo = new JLabel("Registra el monto en pesos COP y elige cómo repartirlo.");
    private final JLabel lblResumenReparto = new JLabel(" ");
    private final JButton btnCancelarEdicion = new JButton("Cancelar edición");
    private final JButton btnRegistrarGasto = new JButton("Registrar gasto");

    public PanelGasto() {
        setLayout(new BorderLayout(14, 14));
        setBackground(TemaVisual.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        // Encabezado
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);
        lblTitulo.setFont(TemaVisual.FUENTE_TITULO);
        lblTitulo.setForeground(TemaVisual.TEXTO);
        lblSubtitulo.setFont(TemaVisual.FUENTE_SUBTITULO);
        lblSubtitulo.setForeground(TemaVisual.TEXTO_SECUNDARIO);
        header.add(lblTitulo);
        header.add(lblSubtitulo);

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

        lblResumenReparto.setFont(TemaVisual.FUENTE_SUBTITULO);
        lblResumenReparto.setForeground(TemaVisual.TEXTO_SECUNDARIO);
        tarjetaReparto.add(lblResumenReparto, BorderLayout.SOUTH);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 12));
        cuerpo.setOpaque(false);
        cuerpo.add(tarjetaForm, BorderLayout.NORTH);
        cuerpo.add(tarjetaReparto, BorderLayout.CENTER);

        TemaVisual.estilizarBotonSutil(btnCancelarEdicion);
        TemaVisual.estilizarBotonPrimario(btnRegistrarGasto);
        btnCancelarEdicion.setVisible(false);

        JPanel inferior = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        inferior.setOpaque(false);
        inferior.add(btnCancelarEdicion);
        inferior.add(btnRegistrarGasto);

        add(header, BorderLayout.NORTH);
        add(cuerpo, BorderLayout.CENTER);
        add(inferior, BorderLayout.SOUTH);

        cmbTipoDivision.addActionListener(e -> actualizarCamposDetalle());
        escucharCambiosTexto(txtMonto);
    }

    private void escucharCambiosTexto(JTextField campo) {
        campo.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarResumenReparto();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarResumenReparto();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarResumenReparto();
            }
        });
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
        lblResumenReparto.setText(" ");
    }

    public void setParticipantes(List<String> participantes) {
        salirModoEdicion();
        cmbPagador.removeAllItems();
        panelParticipantes.removeAll();
        checks.clear();
        etiquetasDetalle.clear();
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

            JTextField txtDetalle = new JTextField(8);
            TemaVisual.estilizarCampo(txtDetalle);

            chk.addActionListener(e -> actualizarCamposDetalle());
            escucharCambiosTexto(txtDetalle);

            checks.put(nombre, chk);
            etiquetasDetalle.put(nombre, lblDetalle);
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

    public void cargarGastoParaEdicion(Gasto gasto) {
        lblTitulo.setText("Editar gasto");
        lblTitulo.setForeground(TemaVisual.PRIMARIO);
        btnRegistrarGasto.setText("Guardar cambios");
        btnCancelarEdicion.setVisible(true);

        txtDescripcion.setText(gasto.getDescripcion());
        txtMonto.setText(String.valueOf(gasto.getMontoTotal().getPesos()));
        cmbPagador.setSelectedItem(gasto.getPagador().getNombre());

        EstrategiaDivision est = gasto.getEstrategia();
        if (est instanceof DivisionEquitativa eq) {
            cmbTipoDivision.setSelectedItem("EQUITATIVA");
            for (Map.Entry<String, JCheckBox> entry : checks.entrySet()) {
                Persona p = new Persona(entry.getKey());
                entry.getValue().setSelected(eq.getSeleccionados().contains(p));
                detalles.get(entry.getKey()).setText("");
            }
        } else if (est instanceof DivisionPorcentajes pct) {
            cmbTipoDivision.setSelectedItem("PORCENTAJES");
            Map<Persona, Integer> mapaPct = pct.getPorcentajes();
            for (Map.Entry<String, JCheckBox> entry : checks.entrySet()) {
                Persona p = new Persona(entry.getKey());
                Integer valor = mapaPct.get(p);
                entry.getValue().setSelected(valor != null);
                detalles.get(entry.getKey()).setText(valor == null ? "" : String.valueOf(valor));
            }
        } else if (est instanceof DivisionMontosFijos fijos) {
            cmbTipoDivision.setSelectedItem("MONTOS");
            Map<Persona, Dinero> mapaMontos = fijos.getMontosAsignados();
            for (Map.Entry<String, JCheckBox> entry : checks.entrySet()) {
                Persona p = new Persona(entry.getKey());
                Dinero valor = mapaMontos.get(p);
                entry.getValue().setSelected(valor != null);
                detalles.get(entry.getKey()).setText(valor == null ? "" : String.valueOf(valor.getPesos()));
            }
        }

        actualizarCamposDetalle();
    }

    public void salirModoEdicion() {
        lblTitulo.setText("Nuevo gasto");
        lblTitulo.setForeground(TemaVisual.TEXTO);
        btnRegistrarGasto.setText("Registrar gasto");
        btnCancelarEdicion.setVisible(false);
        checks.values().forEach(chk -> chk.setSelected(true));
        limpiarFormulario();
        actualizarCamposDetalle();
    }

    private void actualizarCamposDetalle() {
        String modo = (String) cmbTipoDivision.getSelectedItem();
        boolean requiereDetalle = !"EQUITATIVA".equals(modo);
        String textoEtiqueta = switch (modo == null ? "EQUITATIVA" : modo) {
            case "PORCENTAJES" -> "Porcentaje (%):";
            case "MONTOS" -> "Monto (COP):";
            default -> "Parte igual";
        };

        for (Map.Entry<String, JTextField> entry : detalles.entrySet()) {
            String nombre = entry.getKey();
            JTextField campo = entry.getValue();
            boolean seleccionado = checks.get(nombre).isSelected();
            boolean habilitado = requiereDetalle && seleccionado;

            etiquetasDetalle.get(nombre).setText(textoEtiqueta);
            campo.setEnabled(habilitado);
            campo.setBackground(habilitado ? Color.WHITE : TemaVisual.FONDO);
        }

        actualizarResumenReparto();
    }

    private void actualizarResumenReparto() {
        if (checks.isEmpty()) {
            lblResumenReparto.setText(" ");
            return;
        }

        String modo = (String) cmbTipoDivision.getSelectedItem();
        List<String> seleccionados = getParticipantesSeleccionados();

        if (seleccionados.isEmpty()) {
            lblResumenReparto.setForeground(TemaVisual.PELIGRO);
            lblResumenReparto.setText("Selecciona al menos un participante para dividir el gasto.");
            return;
        }

        Long totalMonto = intentarParsearCop(getMontoTexto());

        if ("EQUITATIVA".equals(modo)) {
            int n = seleccionados.size();
            if (totalMonto != null && totalMonto > 0) {
                long base = totalMonto / n;
                long residuo = totalMonto % n;
                String detalle = residuo == 0
                        ? new Dinero(base) + " c/u"
                        : new Dinero(base) + " c/u (+" + new Dinero(1) + " residual para los primeros " + residuo + ")";
                lblResumenReparto.setForeground(TemaVisual.PRIMARIO);
                lblResumenReparto.setText("Seleccionados: " + n + " — " + detalle);
            } else {
                lblResumenReparto.setForeground(TemaVisual.TEXTO_SECUNDARIO);
                lblResumenReparto.setText("Seleccionados: " + n + " participante(s) en partes iguales.");
            }
            return;
        }

        if ("PORCENTAJES".equals(modo)) {
            long sumaPct = 0;
            for (String nombre : seleccionados) {
                String txt = detalles.get(nombre).getText().trim();
                if (!txt.isEmpty()) {
                    if (!txt.matches("-?\\d+")) {
                        lblResumenReparto.setForeground(TemaVisual.PELIGRO);
                        lblResumenReparto.setText("Porcentaje inválido en " + nombre + " (usa enteros >= 0).");
                        return;
                    }
                    long val = Long.parseLong(txt);
                    if (val < 0) {
                        lblResumenReparto.setForeground(TemaVisual.PELIGRO);
                        lblResumenReparto.setText("El porcentaje de " + nombre + " no puede ser negativo.");
                        return;
                    }
                    sumaPct += val;
                }
            }
            if (sumaPct == 100) {
                lblResumenReparto.setForeground(TemaVisual.PRIMARIO);
                lblResumenReparto.setText("Total asignado: 100% / 100% — Suma exacta.");
            } else if (sumaPct < 100) {
                lblResumenReparto.setForeground(TemaVisual.TEXTO_SECUNDARIO);
                lblResumenReparto.setText("Total asignado: " + sumaPct + "% / 100% (faltan " + (100 - sumaPct) + "%).");
            } else {
                lblResumenReparto.setForeground(TemaVisual.PELIGRO);
                lblResumenReparto.setText("Total asignado: " + sumaPct + "% / 100% (sobran " + (sumaPct - 100) + "%).");
            }
            return;
        }

        long sumaMontos = 0;
        for (String nombre : seleccionados) {
            String txt = detalles.get(nombre).getText().trim();
            if (!txt.isEmpty()) {
                Long val = intentarParsearCop(txt);
                if (val == null || val < 0) {
                    lblResumenReparto.setForeground(TemaVisual.PELIGRO);
                    lblResumenReparto.setText("Monto inválido en " + nombre + " (usa pesos enteros >= 0).");
                    return;
                }
                sumaMontos += val;
            }
        }

        Dinero asignado = new Dinero(sumaMontos);
        if (totalMonto == null || totalMonto <= 0) {
            lblResumenReparto.setForeground(TemaVisual.TEXTO_SECUNDARIO);
            lblResumenReparto.setText("Total asignado: " + asignado + " (ingresa el monto total del gasto).");
        } else if (sumaMontos == totalMonto) {
            lblResumenReparto.setForeground(TemaVisual.PRIMARIO);
            lblResumenReparto.setText("Total asignado: " + asignado + " de " + new Dinero(totalMonto) + " — Suma exacta.");
        } else if (sumaMontos < totalMonto) {
            lblResumenReparto.setForeground(TemaVisual.TEXTO_SECUNDARIO);
            lblResumenReparto.setText("Total asignado: " + asignado + " de " + new Dinero(totalMonto)
                    + " (faltan " + new Dinero(totalMonto - sumaMontos) + ").");
        } else {
            lblResumenReparto.setForeground(TemaVisual.PELIGRO);
            lblResumenReparto.setText("Total asignado: " + asignado + " de " + new Dinero(totalMonto)
                    + " (sobran " + new Dinero(sumaMontos - totalMonto) + ").");
        }
    }

    private Long intentarParsearCop(String texto) {
        if (texto == null || texto.isEmpty()) {
            return null;
        }
        if (texto.startsWith("-") && texto.substring(1).matches("\\d+|[1-9]\\d{0,2}(\\.\\d{3})+")) {
            return -1L;
        }
        if (!texto.matches("\\d+|[1-9]\\d{0,2}(\\.\\d{3})+")) {
            return null;
        }
        try {
            return Long.parseLong(texto.replace(".", ""));
        } catch (NumberFormatException e) {
            return null;
        }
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

    public void setNombreGrupoActivo(String nombreGrupo) {
        if (nombreGrupo == null || nombreGrupo.isBlank()) {
            lblSubtitulo.setText("Registra el monto en pesos COP y elige cómo repartirlo.");
        } else {
            lblSubtitulo.setText("Grupo activo: " + nombreGrupo + " — Registra el monto en pesos COP y elige cómo repartirlo.");
        }
    }

    public void limpiarFormulario() {
        txtDescripcion.setText("");
        txtMonto.setText("");
        detalles.values().forEach(campo -> campo.setText(""));
        actualizarResumenReparto();
    }

    public JButton getBtnRegistrarGasto() {
        return btnRegistrarGasto;
    }

    public JButton getBtnCancelarEdicion() {
        return btnCancelarEdicion;
    }
}
