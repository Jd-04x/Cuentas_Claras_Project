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
    private final JButton btnAgregar = new JButton("Agregar");
    private final JButton btnQuitar = new JButton("Quitar");
    private final JButton btnCrearGrupo = new JButton("Crear grupo");

    public PanelGrupo() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel superior = new JPanel(new GridLayout(2, 2, 8, 8));
        superior.add(new JLabel("Nombre del grupo:"));
        superior.add(txtNombreGrupo);
        superior.add(new JLabel("Participante:"));

        JPanel filaAgregar = new JPanel(new BorderLayout(6, 0));
        filaAgregar.add(txtParticipante, BorderLayout.CENTER);
        filaAgregar.add(btnAgregar, BorderLayout.EAST);
        superior.add(filaAgregar);

        JPanel centro = new JPanel(new BorderLayout(6, 6));
        centro.add(new JLabel("Participantes (mín. 2, únicos):"), BorderLayout.NORTH);
        centro.add(new JScrollPane(listaParticipantes), BorderLayout.CENTER);
        centro.add(btnQuitar, BorderLayout.SOUTH);

        JPanel inferior = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        inferior.add(btnCrearGrupo);

        add(superior, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        add(inferior, BorderLayout.SOUTH);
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