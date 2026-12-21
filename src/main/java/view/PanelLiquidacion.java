package view;

import model.Dinero;
import model.SaldoParticipante;
import model.Transferencia;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanelLiquidacion extends JPanel {
    private final JLabel lblSubtitulo = new JLabel("Consulta cuánto debe o le deben a cada integrante y cómo saldar las cuentas.");
    private final JLabel lblSumaSaldos = new JLabel("Suma de saldos: $ 0");
    private final JLabel lblResumenPagos = new JLabel("Sin transferencias pendientes");

    private final DefaultTableModel modeloSaldos = new DefaultTableModel(
            new Object[]{"Participante", "Total pagado", "Le corresponde", "Saldo neto", "Estado"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tablaSaldos = new JTable(modeloSaldos);

    private final DefaultTableModel modeloTransferencias = new DefaultTableModel(
            new Object[]{"Deudor (paga)", "→", "Acreedor (recibe)", "Monto a transferir"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tablaTransferencias = new JTable(modeloTransferencias);

    public PanelLiquidacion() {
        setLayout(new BorderLayout(14, 14));
        setBackground(TemaVisual.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);
        JLabel titulo = new JLabel("Saldos y liquidación mínima");
        titulo.setFont(TemaVisual.FUENTE_TITULO);
        titulo.setForeground(TemaVisual.TEXTO);
        lblSubtitulo.setFont(TemaVisual.FUENTE_SUBTITULO);
        lblSubtitulo.setForeground(TemaVisual.TEXTO_SECUNDARIO);
        header.add(titulo);
        header.add(lblSubtitulo);

        // Tarjeta 1: Saldos individuales (RF-06)
        JPanel tarjetaSaldos = new JPanel(new BorderLayout(8, 8));
        tarjetaSaldos.setBackground(TemaVisual.TARJETA);
        tarjetaSaldos.setBorder(TemaVisual.bordeTarjeta());

        JPanel barraSaldos = new JPanel(new BorderLayout());
        barraSaldos.setOpaque(false);
        JLabel lblTituloSaldos = new JLabel("Balance individual (Pagado − Correspondiente)");
        lblTituloSaldos.setFont(TemaVisual.FUENTE_ETIQUETA);
        lblTituloSaldos.setForeground(TemaVisual.TEXTO);
        lblSumaSaldos.setFont(TemaVisual.FUENTE_ETIQUETA);
        lblSumaSaldos.setForeground(TemaVisual.EXITO);
        barraSaldos.add(lblTituloSaldos, BorderLayout.WEST);
        barraSaldos.add(lblSumaSaldos, BorderLayout.EAST);

        TemaVisual.estilizarTabla(tablaSaldos);
        configurarRenderizadorSaldos();

        JScrollPane scrollSaldos = new JScrollPane(tablaSaldos);
        scrollSaldos.setBorder(BorderFactory.createLineBorder(TemaVisual.BORDE, 1, true));
        scrollSaldos.getViewport().setBackground(Color.WHITE);

        tarjetaSaldos.add(barraSaldos, BorderLayout.NORTH);
        tarjetaSaldos.add(scrollSaldos, BorderLayout.CENTER);

        // Tarjeta 2: Liquidación mínima (RF-07)
        JPanel tarjetaPagos = new JPanel(new BorderLayout(8, 8));
        tarjetaPagos.setBackground(TemaVisual.TARJETA);
        tarjetaPagos.setBorder(TemaVisual.bordeTarjeta());

        JPanel barraPagos = new JPanel(new BorderLayout());
        barraPagos.setOpaque(false);
        JLabel lblTituloPagos = new JLabel("Transferencias mínimas sugeridas");
        lblTituloPagos.setFont(TemaVisual.FUENTE_ETIQUETA);
        lblTituloPagos.setForeground(TemaVisual.TEXTO);
        lblResumenPagos.setFont(TemaVisual.FUENTE_ETIQUETA);
        lblResumenPagos.setForeground(TemaVisual.PRIMARIO);
        barraPagos.add(lblTituloPagos, BorderLayout.WEST);
        barraPagos.add(lblResumenPagos, BorderLayout.EAST);

        TemaVisual.estilizarTabla(tablaTransferencias);
        tablaTransferencias.getColumnModel().getColumn(1).setMaxWidth(45);

        JScrollPane scrollPagos = new JScrollPane(tablaTransferencias);
        scrollPagos.setBorder(BorderFactory.createLineBorder(TemaVisual.BORDE, 1, true));
        scrollPagos.getViewport().setBackground(Color.WHITE);

        tarjetaPagos.add(barraPagos, BorderLayout.NORTH);
        tarjetaPagos.add(scrollPagos, BorderLayout.CENTER);

        JPanel cuerpo = new JPanel(new GridLayout(2, 1, 0, 12));
        cuerpo.setOpaque(false);
        cuerpo.add(tarjetaSaldos);
        cuerpo.add(tarjetaPagos);

        add(header, BorderLayout.NORTH);
        add(cuerpo, BorderLayout.CENTER);
    }

    private void configurarRenderizadorSaldos() {
        DefaultTableCellRenderer renderEstado = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String estado = String.valueOf(table.getValueAt(row, 4));
                if (!isSelected) {
                    if ("Le deben".equals(estado)) {
                        cell.setForeground(TemaVisual.EXITO);
                        cell.setFont(TemaVisual.FUENTE_ETIQUETA);
                    } else if ("Debe".equals(estado)) {
                        cell.setForeground(TemaVisual.PELIGRO);
                        cell.setFont(TemaVisual.FUENTE_ETIQUETA);
                    } else {
                        cell.setForeground(TemaVisual.TEXTO_SECUNDARIO);
                        cell.setFont(TemaVisual.FUENTE_NORMAL);
                    }
                }
                return cell;
            }
        };
        tablaSaldos.getColumnModel().getColumn(3).setCellRenderer(renderEstado);
        tablaSaldos.getColumnModel().getColumn(4).setCellRenderer(renderEstado);
    }

    public void actualizarLiquidacion(String nombreGrupo, List<SaldoParticipante> saldos, List<Transferencia> transferencias) {
        modeloSaldos.setRowCount(0);
        modeloTransferencias.setRowCount(0);

        if (nombreGrupo == null || saldos == null || transferencias == null) {
            lblSubtitulo.setText("Consulta cuánto debe o le deben a cada integrante y cómo saldar las cuentas.");
            lblSumaSaldos.setText("Suma de saldos: " + Dinero.CERO);
            lblResumenPagos.setText("Sin transferencias pendientes");
            return;
        }

        lblSubtitulo.setText("Grupo activo: " + nombreGrupo + " — Los saldos y pagos se recalculan automáticamente.");

        long sumaNetos = 0;
        for (SaldoParticipante sp : saldos) {
            long pesosNetos = sp.getSaldoNeto().getPesos();
            sumaNetos += pesosNetos;

            String textoNeto;
            String estado;
            if (pesosNetos > 0) {
                textoNeto = "+" + sp.getSaldoNeto();
                estado = "Le deben";
            } else if (pesosNetos < 0) {
                textoNeto = sp.getSaldoNeto().toString();
                estado = "Debe";
            } else {
                textoNeto = Dinero.CERO.toString();
                estado = "Al día";
            }

            modeloSaldos.addRow(new Object[]{
                    sp.getPersona().getNombre(),
                    sp.getTotalPagado().toString(),
                    sp.getTotalCorrespondiente().toString(),
                    textoNeto,
                    estado
            });
        }

        lblSumaSaldos.setText("Suma de saldos: " + new Dinero(sumaNetos));

        for (Transferencia t : transferencias) {
            modeloTransferencias.addRow(new Object[]{
                    t.getDeudor().getNombre(),
                    "→",
                    t.getAcreedor().getNombre(),
                    t.getMonto().toString()
            });
        }

        if (transferencias.isEmpty()) {
            lblResumenPagos.setForeground(TemaVisual.EXITO);
            lblResumenPagos.setText("¡Cuentas saldadas! (0 pagos necesarios)");
        } else {
            lblResumenPagos.setForeground(TemaVisual.PRIMARIO);
            lblResumenPagos.setText(transferencias.size() + (transferencias.size() == 1 ? " pago sugerido" : " pagos sugeridos"));
        }
    }

    public JTable getTablaSaldos() {
        return tablaSaldos;
    }

    public JTable getTablaTransferencias() {
        return tablaTransferencias;
    }
}
