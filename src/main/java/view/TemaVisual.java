package view;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

public final class TemaVisual {
    public static final Color FONDO = new Color(246, 248, 252);
    public static final Color TARJETA = Color.WHITE;
    public static final Color BORDE = new Color(224, 230, 238);
    public static final Color PRIMARIO = new Color(37, 99, 235);
    public static final Color PRIMARIO_SUAVE = new Color(239, 246, 255);
    public static final Color TEXTO = new Color(24, 33, 47);
    public static final Color TEXTO_SECUNDARIO = new Color(100, 116, 139);
    public static final Color PELIGRO = new Color(220, 38, 38);
    public static final Color EXITO = new Color(22, 163, 74);
    public static final Color EXITO_SUAVE = new Color(240, 253, 244);

    public static final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FUENTE_SUBTITULO = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FUENTE_ETIQUETA = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FUENTE_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);

    private TemaVisual() {}

    public static Border bordeTarjeta() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE, 1, true),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        );
    }

    public static void estilizarCampo(JTextField campo) {
        campo.setFont(FUENTE_NORMAL);
        campo.setForeground(TEXTO);
        campo.setBackground(Color.WHITE);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE, 1, true),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
    }

    public static void estilizarCombo(JComboBox<String> combo) {
        combo.setFont(FUENTE_NORMAL);
        combo.setForeground(TEXTO);
        combo.setBackground(Color.WHITE);
    }

    public static void estilizarBotonPrimario(JButton boton) {
        boton.setFont(FUENTE_ETIQUETA);
        boton.setBackground(PRIMARIO);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void estilizarBotonSecundario(JButton boton) {
        boton.setFont(FUENTE_ETIQUETA);
        boton.setBackground(PRIMARIO_SUAVE);
        boton.setForeground(PRIMARIO);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void estilizarBotonSutil(JButton boton) {
        boton.setFont(FUENTE_ETIQUETA);
        boton.setBackground(Color.WHITE);
        boton.setForeground(PELIGRO);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE, 1, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void estilizarTabla(JTable tabla) {
        tabla.setFont(FUENTE_NORMAL);
        tabla.setForeground(TEXTO);
        tabla.setBackground(Color.WHITE);
        tabla.setRowHeight(30);
        tabla.setGridColor(BORDE);
        tabla.setShowVerticalLines(false);
        tabla.setSelectionBackground(PRIMARIO_SUAVE);
        tabla.setSelectionForeground(PRIMARIO);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setFont(FUENTE_ETIQUETA);
        tabla.getTableHeader().setBackground(FONDO);
        tabla.getTableHeader().setForeground(TEXTO);
        tabla.getTableHeader().setReorderingAllowed(false);
    }
}