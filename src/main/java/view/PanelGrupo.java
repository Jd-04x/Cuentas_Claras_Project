package view;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PanelGrupo extends JPanel {
    private final JTextField txtNombreGrupo = new JTextField(20);
    private final JTextField txtParticipante = new JTextField(16);
    private final DefaultListModel<String> modeloParticipantes = new DefaultListModel<>();
    private final JList<String> listaParticipantes = new JList<>(modeloParticipantes);
    private final JLabel lblContador = new JLabel("0 integrantes");
    private final JButton btnAgregar = new JButton("+ Agregar");
    private final JButton btnQuitar = new JButton("Quitar seleccionado");
    private final JButton btnCrearGrupo = new JButton("Crear grupo");

    public PanelGrupo() {
        setLayout(new BorderLayout(14, 14));
        setBackground(TemaVisual.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        // Encabezado
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);
        JLabel titulo = new JLabel("Configurar grupo");
        titulo.setFont(TemaVisual.FUENTE_TITULO);
        titulo.setForeground(TemaVisual.TEXTO);
        JLabel subtitulo = new JLabel("Define un nombre y agrega al menos 2 participantes únicos.");
        subtitulo.setFont(TemaVisual.FUENTE_SUBTITULO);
        subtitulo.setForeground(TemaVisual.TEXTO_SECUNDARIO);
        header.add(titulo);
        header.add(subtitulo);

        // Tarjeta superior de datos
        JPanel tarjetaDatos = new JPanel(new GridBagLayout());
        tarjetaDatos.setBackground(TemaVisual.TARJETA);
        tarjetaDatos.setBorder(TemaVisual.bordeTarjeta());

        TemaVisual.estilizarCampo(txtNombreGrupo);
        TemaVisual.estilizarCampo(txtParticipante);
        TemaVisual.estilizarBotonSecundario(btnAgregar);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        tarjetaDatos.add(crearEtiqueta("Nombre del grupo"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        tarjetaDatos.add(txtNombreGrupo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        tarjetaDatos.add(crearEtiqueta("Nuevo integrante"), gbc);

        JPanel filaAgregar = new JPanel(new BorderLayout(8, 0));
        filaAgregar.setOpaque(false);
        filaAgregar.add(txtParticipante, BorderLayout.CENTER);
        filaAgregar.add(btnAgregar, BorderLayout.EAST);

        gbc.gridx = 1; gbc.weightx = 1.0;
        tarjetaDatos.add(filaAgregar, gbc);

        // Tarjeta central de lista
        JPanel tarjetaLista = new JPanel(new BorderLayout(8, 10));
        tarjetaLista.setBackground(TemaVisual.TARJETA);
        tarjetaLista.setBorder(TemaVisual.bordeTarjeta());

        JPanel barraLista = new JPanel(new BorderLayout());
        barraLista.setOpaque(false);
        lblContador.setFont(TemaVisual.FUENTE_SUBTITULO);
        lblContador.setForeground(TemaVisual.PRIMARIO);
        barraLista.add(crearEtiqueta("Participantes del grupo"), BorderLayout.WEST);
        barraLista.add(lblContador, BorderLayout.EAST);

        listaParticipantes.setFont(TemaVisual.FUENTE_NORMAL);
        listaParticipantes.setFixedCellHeight(32);
        listaParticipantes.setSelectionBackground(TemaVisual.PRIMARIO_SUAVE);
        listaParticipantes.setSelectionForeground(TemaVisual.PRIMARIO);
        listaParticipantes.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel item = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                item.setText("  •  " + value);
                item.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, TemaVisual.BORDE));
                return item;
            }
        });

        JScrollPane scroll = new JScrollPane(listaParticipantes);
        scroll.setBorder(BorderFactory.createLineBorder(TemaVisual.BORDE, 1, true));

        TemaVisual.estilizarBotonSutil(btnQuitar);
        JPanel pieLista = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pieLista.setOpaque(false);
        pieLista.add(btnQuitar);

        tarjetaLista.add(barraLista, BorderLayout.NORTH);
        tarjetaLista.add(scroll, BorderLayout.CENTER);
        tarjetaLista.add(pieLista, BorderLayout.SOUTH);

        // Contenedor central unificado
        JPanel cuerpo = new JPanel(new BorderLayout(0, 12));
        cuerpo.setOpaque(false);
        cuerpo.add(tarjetaDatos, BorderLayout.NORTH);
        cuerpo.add(tarjetaLista, BorderLayout.CENTER);

        // Barra inferior
        TemaVisual.estilizarBotonPrimario(btnCrearGrupo);
        JPanel inferior = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        inferior.setOpaque(false);
        inferior.add(btnCrearGrupo);

        add(header, BorderLayout.NORTH);
        add(cuerpo, BorderLayout.CENTER);
        add(inferior, BorderLayout.SOUTH);
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(TemaVisual.FUENTE_ETIQUETA);
        lbl.setForeground(TemaVisual.TEXTO);
        return lbl;
    }

    public String getNombreGrupo() {
        return txtNombreGrupo.getText().trim();
    }

    public String getTextoParticipante() {
        return txtParticipante.getText().trim();
    }

    public void limpiarTextoParticipante() {
        txtParticipante.setText("");
    }

    public void limpiarFormulario() {
        txtNombreGrupo.setText("");
        txtParticipante.setText("");
    }

    public String getParticipanteSeleccionado() {
        return listaParticipantes.getSelectedValue();
    }

    public List<String> getParticipantes() {
        List<String> participantes = new ArrayList<>();
        for (int i = 0; i < modeloParticipantes.size(); i++) {
            participantes.add(modeloParticipantes.get(i));
        }
        return participantes;
    }

    public void setParticipantes(List<String> participantes) {
        modeloParticipantes.clear();
        participantes.forEach(modeloParticipantes::addElement);
        lblContador.setText(participantes.size() + (participantes.size() == 1 ? " integrante" : " integrantes"));
    }

    public JButton getBtnAgregar() {
        return btnAgregar;
    }

    public JButton getBtnQuitar() {
        return btnQuitar;
    }

    public JButton getBtnCrearGrupo() {
        return btnCrearGrupo;
    }
}