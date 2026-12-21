package view;

import model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PanelHistorial extends JPanel {
    private final JLabel lblSubtitulo = new JLabel("Crea un grupo y registra gastos para ver el historial.");
    private final JLabel lblTotalAcumulado = new JLabel("Total gastado: $ 0");
    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new Object[]{"Descripción", "Pagó", "Monto", "Reparto", "Detalle de cuotas"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tablaGastos = new JTable(modeloTabla);
    private final List<String> idsGastos = new ArrayList<>();
    private final JButton btnEditar = new JButton("Editar seleccionado");
    private final JButton btnEliminar = new JButton("Eliminar seleccionado");

    public PanelHistorial() {
        setLayout(new BorderLayout(14, 14));
        setBackground(TemaVisual.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);
        JLabel titulo = new JLabel("Historial de gastos");
        titulo.setFont(TemaVisual.FUENTE_TITULO);
        titulo.setForeground(TemaVisual.TEXTO);
        lblSubtitulo.setFont(TemaVisual.FUENTE_SUBTITULO);
        lblSubtitulo.setForeground(TemaVisual.TEXTO_SECUNDARIO);
        header.add(titulo);
        header.add(lblSubtitulo);

        JPanel tarjeta = new JPanel(new BorderLayout(8, 10));
        tarjeta.setBackground(TemaVisual.TARJETA);
        tarjeta.setBorder(TemaVisual.bordeTarjeta());

        JPanel barraSuperior = new JPanel(new BorderLayout());
        barraSuperior.setOpaque(false);
        JLabel lblLista = new JLabel("Gastos registrados");
        lblLista.setFont(TemaVisual.FUENTE_ETIQUETA);
        lblLista.setForeground(TemaVisual.TEXTO);
        lblTotalAcumulado.setFont(TemaVisual.FUENTE_ETIQUETA);
        lblTotalAcumulado.setForeground(TemaVisual.PRIMARIO);
        barraSuperior.add(lblLista, BorderLayout.WEST);
        barraSuperior.add(lblTotalAcumulado, BorderLayout.EAST);

        TemaVisual.estilizarTabla(tablaGastos);
        tablaGastos.getColumnModel().getColumn(0).setPreferredWidth(150);
        tablaGastos.getColumnModel().getColumn(1).setPreferredWidth(95);
        tablaGastos.getColumnModel().getColumn(2).setPreferredWidth(95);
        tablaGastos.getColumnModel().getColumn(3).setPreferredWidth(95);
        tablaGastos.getColumnModel().getColumn(4).setPreferredWidth(240);

        JScrollPane scroll = new JScrollPane(tablaGastos);
        scroll.setBorder(BorderFactory.createLineBorder(TemaVisual.BORDE, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);

        TemaVisual.estilizarBotonSecundario(btnEditar);
        TemaVisual.estilizarBotonSutil(btnEliminar);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        acciones.add(btnEditar);
        acciones.add(btnEliminar);

        tarjeta.add(barraSuperior, BorderLayout.NORTH);
        tarjeta.add(scroll, BorderLayout.CENTER);
        tarjeta.add(acciones, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(tarjeta, BorderLayout.CENTER);
    }

    public void actualizarGastos(String nombreGrupo, List<Gasto> gastos) {
        modeloTabla.setRowCount(0);
        idsGastos.clear();

        if (nombreGrupo == null || gastos == null) {
            lblSubtitulo.setText("Crea un grupo y registra gastos para ver el historial.");
            lblTotalAcumulado.setText("Total gastado: " + Dinero.CERO);
            return;
        }

        Dinero sumaTotal = Dinero.CERO;
        for (Gasto gasto : gastos) {
            idsGastos.add(gasto.getId());
            sumaTotal = sumaTotal.sumar(gasto.getMontoTotal());
            modeloTabla.addRow(new Object[]{
                    gasto.getDescripcion(),
                    gasto.getPagador().getNombre(),
                    gasto.getMontoTotal().toString(),
                    nombreEstrategia(gasto.getEstrategia()),
                    formatearCuotas(gasto.getCuotas())
            });
        }

        lblSubtitulo.setText("Grupo activo: " + nombreGrupo + " — " + gastos.size()
                + (gastos.size() == 1 ? " gasto registrado." : " gastos registrados."));
        lblTotalAcumulado.setText("Total gastado: " + sumaTotal);
    }

    private String nombreEstrategia(EstrategiaDivision estrategia) {
        if (estrategia instanceof DivisionEquitativa) {
            return "Equitativa";
        }
        if (estrategia instanceof DivisionPorcentajes) {
            return "Porcentajes";
        }
        if (estrategia instanceof DivisionMontosFijos) {
            return "Montos fijos";
        }
        return "Personalizada";
    }

    private String formatearCuotas(Map<Persona, Dinero> cuotas) {
        return cuotas.entrySet().stream()
                .map(e -> e.getKey().getNombre() + ": " + e.getValue())
                .collect(Collectors.joining(" | "));
    }

    public String getIdGastoSeleccionado() {
        int fila = tablaGastos.getSelectedRow();
        if (fila < 0 || fila >= idsGastos.size()) {
            return null;
        }
        return idsGastos.get(fila);
    }

    public void seleccionarFila(int fila) {
        if (fila >= 0 && fila < modeloTabla.getRowCount()) {
            tablaGastos.setRowSelectionInterval(fila, fila);
        }
    }

    public JTable getTablaGastos() {
        return tablaGastos;
    }

    public JButton getBtnEditar() {
        return btnEditar;
    }

    public JButton getBtnEliminar() {
        return btnEliminar;
    }
}
