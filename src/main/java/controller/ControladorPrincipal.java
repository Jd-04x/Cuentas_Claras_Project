package controller;

import model.*;
import view.PanelGasto;
import view.PanelGrupo;

import javax.swing.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class ControladorPrincipal {

    private PanelGasto gasto;
    private PanelGrupo grupo;
    private List<String> personas;
    private List<Grupo> grupos;
    private Grupo grupoActual; // Referencia al grupo activo

    public ControladorPrincipal(PanelGasto gasto, PanelGrupo grupo) {
        this.gasto = gasto;
        this.grupo = grupo;
        this.personas = new LinkedList<>();
        this.grupos = new ArrayList<>();
        this.grupoActual = null;
        instanciarBotones();
    }

    private void instanciarBotones() {
        this.grupo.getBtnCrearGrupo().addActionListener(e -> crearGrupo());
        this.grupo.getBtnAgregar().addActionListener(e -> agregarParticipante());
        this.grupo.getBtnQuitar().addActionListener(e -> eliminarParticipante());
        this.gasto.getBtnRegistrarGasto().addActionListener(e -> registrarGasto());
    }

    private void eliminarParticipante() {
        String seleccionado = this.grupo.getParticipanteSeleccionado();

        if (seleccionado == null) {
            JOptionPane.showMessageDialog(
                    this.grupo,
                    "Selecciona un participante de la lista para eliminarlo.",
                    "Atención",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        this.personas.remove(seleccionado);
        this.grupo.setParticipantes(this.personas);
    }

    private void agregarParticipante() {
        String nombreParticipante = this.grupo.getTextoParticipante();

        if (nombreParticipante.isEmpty()) {
            JOptionPane.showMessageDialog(this.grupo, "El nombre no puede estar vacío.");
            return;
        }

        boolean yaExiste = this.personas.stream()
                .anyMatch(p -> p.equalsIgnoreCase(nombreParticipante.trim()));

        if (yaExiste) {
            JOptionPane.showMessageDialog(this.grupo, "Ese participante ya está en la lista.");
            return;
        }

        this.personas.add(nombreParticipante.trim());
        this.grupo.setParticipantes(this.personas);
        this.grupo.limpiarTextoParticipante();
    }

    public void crearGrupo() {
        try {
            String nombreGrupo = this.grupo.getNombreGrupo();

            if (nombreGrupo.isEmpty()) {
                JOptionPane.showMessageDialog(this.grupo, "El nombre del grupo no puede estar vacío.");
                return;
            }

            Grupo grupo1 = Grupo.crearDesdeNombres(nombreGrupo, this.personas);
            this.grupos.add(grupo1);
            this.grupoActual = grupo1; // Queda como grupo activo para los gastos

            // Pasa los integrantes al PanelGasto
            this.gasto.setParticipantes(this.personas);

            this.personas.clear();
            this.grupo.setParticipantes(this.personas);

            JOptionPane.showMessageDialog(this.grupo, "Se agregó el grupo correctamente.");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this.grupo, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void registrarGasto() {
        try {
            if (this.grupoActual == null) {
                JOptionPane.showMessageDialog(this.gasto, "Primero debes crear un grupo.");
                return;
            }

            String descripcion = this.gasto.getDescripcion();
            String montoTexto = this.gasto.getMontoTexto();

            if (montoTexto.isEmpty()) {
                JOptionPane.showMessageDialog(this.gasto, "Ingresa el monto del gasto.");
                return;
            }

            long pesos = Long.parseLong(montoTexto.replace(".", "").replace(",", ""));
            Dinero montoTotal = Dinero.positivo(pesos);

            String nombrePagador = this.gasto.getPagador();
            Persona pagador = new Persona(nombrePagador);

            String tipoDivision = this.gasto.getTipoDivision().toLowerCase();
            Map<String, String> detalles = this.gasto.getDetallesPorParticipante();
            EstrategiaDivision estrategia;

            if (tipoDivision.contains("equitativa") || tipoDivision.contains("igual")) {
                List<Persona> seleccionados = new ArrayList<>();
                for (String nombre : detalles.keySet()) {
                    seleccionados.add(new Persona(nombre));
                }
                estrategia = new DivisionEquitativa(seleccionados);

            } else if (tipoDivision.contains("porcentaje")) {
                Map<Persona, Integer> porcentajes = new LinkedHashMap<>();
                for (Map.Entry<String, String> entry : detalles.entrySet()) {
                    int pct = entry.getValue().isEmpty() ? 0 : Integer.parseInt(entry.getValue());
                    porcentajes.put(new Persona(entry.getKey()), pct);
                }
                estrategia = new DivisionPorcentajes(porcentajes);

            } else {
                Map<Persona, Dinero> montos = new LinkedHashMap<>();
                for (Map.Entry<String, String> entry : detalles.entrySet()) {
                    long valor = entry.getValue().isEmpty() ? 0 : Long.parseLong(entry.getValue());
                    montos.put(new Persona(entry.getKey()), Dinero.noNegativo(valor));
                }
                estrategia = new DivisionMontosFijos(montos);
            }

            Gasto nuevoGasto = new Gasto(descripcion, montoTotal, pagador, estrategia);
            this.grupoActual.registrarGasto(nuevoGasto);

            JOptionPane.showMessageDialog(this.gasto, "Gasto registrado correctamente en " + this.grupoActual.getNombre() + ".");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this.gasto,
                    "Verifica que los montos y porcentajes sean números enteros válidos.",
                    "Error de formato",
                    JOptionPane.ERROR_MESSAGE
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this.gasto, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}