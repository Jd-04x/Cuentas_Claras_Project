package controller;

import model.*;
import persistence.RepositorioGrupoJson;
import view.PanelGasto;
import view.PanelGrupo;
import view.PanelHistorial;
import view.PanelLiquidacion;
import view.Vista;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public final class ControladorPrincipal {

    private final Vista vista;
    private final PanelGasto gasto;
    private final PanelGrupo grupo;
    private final PanelHistorial historial;
    private final PanelLiquidacion liquidacion;
    private final LiquidadorDeudas liquidador;
    private final RepositorioGrupoJson repositorio;
    private final List<String> personas;
    private final List<Grupo> grupos;

    private Grupo grupoActual;
    private String idGastoEnEdicion;
    private List<SaldoParticipante> saldosActuales;
    private List<Transferencia> transferenciasActuales;

    public ControladorPrincipal(PanelGasto gasto, PanelGrupo grupo) {
        this(null, gasto, grupo, null, null);
    }

    public ControladorPrincipal(Vista vista, PanelGasto gasto, PanelGrupo grupo) {
        this(vista, gasto, grupo, null, null);
    }

    public ControladorPrincipal(
            Vista vista,
            PanelGasto gasto,
            PanelGrupo grupo,
            PanelHistorial historial,
            PanelLiquidacion liquidacion
    ) {
        this.vista = vista;
        this.gasto = Objects.requireNonNull(gasto, "El panel de gastos no puede ser nulo.");
        this.grupo = Objects.requireNonNull(grupo, "El panel de grupo no puede ser nulo.");
        this.historial = historial;
        this.liquidacion = liquidacion;
        this.liquidador = new LiquidadorDeudas();
        this.repositorio = new RepositorioGrupoJson();
        this.personas = new LinkedList<>();
        this.grupos = new ArrayList<>();
        this.grupoActual = null;
        this.idGastoEnEdicion = null;
        this.saldosActuales = List.of();
        this.transferenciasActuales = List.of();
        instanciarBotones();
    }

    private void instanciarBotones() {
        this.grupo.getBtnCrearGrupo().addActionListener(e -> crearGrupo());
        this.grupo.getBtnAgregar().addActionListener(e -> agregarParticipante());
        this.grupo.getBtnQuitar().addActionListener(e -> eliminarParticipante());
        this.gasto.getBtnRegistrarGasto().addActionListener(e -> registrarGasto());
        this.gasto.getBtnCancelarEdicion().addActionListener(e -> cancelarEdicionGasto());

        if (this.historial != null) {
            this.historial.getBtnEditar().addActionListener(e -> iniciarEdicionGastoSeleccionado());
            this.historial.getBtnEliminar().addActionListener(e -> eliminarGastoSeleccionado());
        }
        if (this.vista != null) {
            this.vista.registrarAccionGuardar(this::guardarGrupoEnArchivo);
            this.vista.registrarAccionCargar(this::cargarGrupoDesdeArchivo);
        }
    }

    private void mostrarError(Component padreFallback, String mensaje) {
        if (this.vista != null) {
            this.vista.mostrarError(mensaje);
        } else {
            JOptionPane.showMessageDialog(padreFallback, mensaje, "Atención", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarInfo(Component padreFallback, String mensaje) {
        if (this.vista != null) {
            this.vista.mostrarInfo(mensaje);
        } else {
            JOptionPane.showMessageDialog(padreFallback, mensaje, "Cuentas Claras", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private boolean confirmarAccion(Component padreFallback, String mensaje) {
        if (this.vista != null) {
            return this.vista.confirmarAccion(mensaje);
        }
        int resp = JOptionPane.showConfirmDialog(
                padreFallback,
                mensaje,
                "Confirmar acción",
                JOptionPane.YES_NO_OPTION
        );
        return resp == JOptionPane.YES_OPTION;
    }

    private void eliminarParticipante() {
        String seleccionado = this.grupo.getParticipanteSeleccionado();

        if (seleccionado == null) {
            mostrarError(this.grupo, "Selecciona un participante de la lista para eliminarlo.");
            return;
        }

        this.personas.remove(seleccionado);
        this.grupo.setParticipantes(this.personas);
    }

    private void agregarParticipante() {
        String nombreNormalizado = Persona.normalizarNombre(this.grupo.getTextoParticipante());

        if (nombreNormalizado.isEmpty()) {
            mostrarError(this.grupo, "El nombre del participante no puede estar vacío.");
            return;
        }

        String claveNueva = Persona.normalizarClave(nombreNormalizado);
        boolean yaExiste = this.personas.stream()
                .anyMatch(p -> Persona.normalizarClave(p).equals(claveNueva));

        if (yaExiste) {
            mostrarError(this.grupo, "Ese participante ya está en la lista.");
            return;
        }

        this.personas.add(nombreNormalizado);
        this.grupo.setParticipantes(this.personas);
        this.grupo.limpiarTextoParticipante();
    }

    public void crearGrupo() {
        try {
            String nombreGrupo = Persona.normalizarNombre(this.grupo.getNombreGrupo());

            if (nombreGrupo.isEmpty()) {
                mostrarError(this.grupo, "El nombre del grupo no puede estar vacío.");
                return;
            }

            Grupo nuevoGrupo = Grupo.crearDesdeNombres(nombreGrupo, this.personas);
            this.grupos.add(nuevoGrupo);
            this.grupoActual = nuevoGrupo;
            this.idGastoEnEdicion = null;

            List<String> integrantesNormalizados = nuevoGrupo.getParticipantes().stream()
                    .map(Persona::getNombre)
                    .toList();

            this.gasto.setParticipantes(integrantesNormalizados);
            this.gasto.setNombreGrupoActivo(nuevoGrupo.getNombre());

            this.personas.clear();
            this.grupo.setParticipantes(this.personas);
            this.grupo.limpiarFormulario();

            recalcularYRefrescarVistas();

            mostrarInfo(this.grupo, "Se creó el grupo \"" + nuevoGrupo.getNombre() + "\" correctamente.");
            if (this.vista != null) {
                this.vista.mostrarPestanaGasto();
            }

        } catch (Exception e) {
            mostrarError(this.grupo, e.getMessage());
        }
    }

    public void registrarGasto() {
        try {
            if (this.grupoActual == null) {
                mostrarError(this.gasto, "Primero debes crear un grupo.");
                return;
            }

            Gasto datosGasto = construirGastoDesdeFormulario();

            if (this.idGastoEnEdicion != null) {
                String idEditado = this.idGastoEnEdicion;
                this.grupoActual.editarGasto(idEditado, datosGasto);
                Gasto gastoActualizado = this.grupoActual.buscarGastoPorId(idEditado);

                this.idGastoEnEdicion = null;
                this.gasto.salirModoEdicion();
                recalcularYRefrescarVistas();

                mostrarInfo(this.gasto, construirResumenGasto(gastoActualizado, true));
                if (this.vista != null) {
                    this.vista.mostrarPestanaHistorial();
                }
            } else {
                this.grupoActual.registrarGasto(datosGasto);
                this.gasto.limpiarFormulario();
                recalcularYRefrescarVistas();

                mostrarInfo(this.gasto, construirResumenGasto(datosGasto, false));
            }

        } catch (NumberFormatException ex) {
            mostrarError(this.gasto, "Verifica que los montos y porcentajes sean números enteros válidos dentro del rango permitido.");
        } catch (Exception ex) {
            mostrarError(this.gasto, ex.getMessage());
        }
    }

    public void iniciarEdicionGastoSeleccionado() {
        if (this.historial == null) {
            return;
        }
        if (this.grupoActual == null) {
            mostrarError(this.historial, "Primero debes crear un grupo.");
            return;
        }
        String idSeleccionado = this.historial.getIdGastoSeleccionado();
        if (idSeleccionado == null) {
            mostrarError(this.historial, "Selecciona un gasto del historial para editarlo.");
            return;
        }
        try {
            Gasto existente = this.grupoActual.buscarGastoPorId(idSeleccionado);
            this.idGastoEnEdicion = existente.getId();
            this.gasto.cargarGastoParaEdicion(existente);
            if (this.vista != null) {
                this.vista.mostrarPestanaGasto();
            }
        } catch (Exception ex) {
            mostrarError(this.historial, ex.getMessage());
        }
    }

    public void cancelarEdicionGasto() {
        this.idGastoEnEdicion = null;
        this.gasto.salirModoEdicion();
    }

    public void eliminarGastoSeleccionado() {
        if (this.historial == null) {
            return;
        }
        if (this.grupoActual == null) {
            mostrarError(this.historial, "Primero debes crear un grupo.");
            return;
        }
        String idSeleccionado = this.historial.getIdGastoSeleccionado();
        if (idSeleccionado == null) {
            mostrarError(this.historial, "Selecciona un gasto del historial para eliminarlo.");
            return;
        }
        try {
            Gasto existente = this.grupoActual.buscarGastoPorId(idSeleccionado);
            boolean confirmado = confirmarAccion(
                    this.historial,
                    "¿Deseas eliminar el gasto \"" + existente.getDescripcion() + "\" por " + existente.getMontoTotal() + "?"
            );
            if (!confirmado) {
                return;
            }

            this.grupoActual.eliminarGasto(idSeleccionado);
            if (idSeleccionado.equals(this.idGastoEnEdicion)) {
                cancelarEdicionGasto();
            }

            recalcularYRefrescarVistas();
            mostrarInfo(
                    this.historial,
                    "Se eliminó el gasto \"" + existente.getDescripcion() + "\". Saldos y transferencias recalculados."
            );
        } catch (Exception ex) {
            mostrarError(this.historial, ex.getMessage());
        }
    }

    public void guardarGrupoEnArchivo() {
        if (this.grupoActual == null) {
            mostrarError(this.grupo, "Primero debes crear o cargar un grupo antes de guardarlo.");
            return;
        }
        if (this.vista == null) {
            return;
        }
        Path ruta = this.vista.seleccionarArchivoGuardar(this.grupoActual.getNombre());
        if (ruta != null) {
            guardarGrupoEnArchivo(ruta);
        }
    }

    public void guardarGrupoEnArchivo(Path rutaArchivo) {
        if (this.grupoActual == null) {
            mostrarError(this.grupo, "Primero debes crear o cargar un grupo antes de guardarlo.");
            return;
        }
        try {
            this.repositorio.guardar(this.grupoActual, rutaArchivo);
            mostrarInfo(
                    this.grupo,
                    "Grupo \"" + this.grupoActual.getNombre() + "\" guardado correctamente en:\n" + rutaArchivo
            );
        } catch (Exception ex) {
            mostrarError(this.grupo, ex.getMessage());
        }
    }

    public void cargarGrupoDesdeArchivo() {
        if (this.vista == null) {
            return;
        }
        Path ruta = this.vista.seleccionarArchivoAbrir();
        if (ruta != null) {
            cargarGrupoDesdeArchivo(ruta);
        }
    }

    public void cargarGrupoDesdeArchivo(Path rutaArchivo) {
        try {
            Grupo cargado = this.repositorio.cargar(rutaArchivo);
            this.grupos.add(cargado);
            this.grupoActual = cargado;
            this.idGastoEnEdicion = null;

            List<String> integrantes = cargado.getParticipantes().stream()
                    .map(Persona::getNombre)
                    .toList();

            this.gasto.setParticipantes(integrantes);
            this.gasto.setNombreGrupoActivo(cargado.getNombre());

            this.personas.clear();
            this.grupo.setParticipantes(this.personas);
            this.grupo.limpiarFormulario();

            recalcularYRefrescarVistas();

            if (this.vista != null) {
                if (cargado.getGastos().isEmpty()) {
                    this.vista.mostrarPestanaGasto();
                } else {
                    this.vista.mostrarPestanaHistorial();
                }
            }

            mostrarInfo(
                    this.grupo,
                    "Grupo \"" + cargado.getNombre() + "\" cargado correctamente ("
                            + cargado.getParticipantes().size() + " integrantes, "
                            + cargado.getGastos().size() + " gastos)."
            );
        } catch (Exception ex) {
            mostrarError(this.grupo, "No se pudo cargar el grupo: " + ex.getMessage());
        }
    }

    private Gasto construirGastoDesdeFormulario() {
        String descripcion = this.gasto.getDescripcion();
        if (descripcion.isEmpty()) {
            throw new IllegalArgumentException("La descripción del gasto no puede estar vacía.");
        }

        String montoTexto = this.gasto.getMontoTexto();
        if (montoTexto.isEmpty()) {
            throw new IllegalArgumentException("Ingresa el monto del gasto.");
        }

        Dinero montoTotal = parsearMontoEnteroCop(montoTexto, "El monto del gasto");

        String nombrePagador = this.gasto.getPagador();
        if (nombrePagador == null || nombrePagador.isBlank()) {
            throw new IllegalArgumentException("Debes seleccionar quién pagó el gasto.");
        }
        Persona pagador = this.grupoActual.buscarParticipantePorNombre(nombrePagador);

        String tipoSeleccionado = this.gasto.getTipoDivision();
        String tipoDivision = (tipoSeleccionado == null ? "equitativa" : tipoSeleccionado).toLowerCase(Locale.ROOT);
        Map<String, String> detalles = this.gasto.getDetallesPorParticipante();
        if (detalles.isEmpty()) {
            throw new IllegalArgumentException("Debes seleccionar al menos un participante para dividir el gasto.");
        }

        EstrategiaDivision estrategia;

        if (tipoDivision.contains("equitativa") || tipoDivision.contains("igual")) {
            List<Persona> seleccionados = new ArrayList<>();
            for (String nombre : detalles.keySet()) {
                seleccionados.add(this.grupoActual.buscarParticipantePorNombre(nombre));
            }
            estrategia = new DivisionEquitativa(seleccionados);

        } else if (tipoDivision.contains("porcentaje")) {
            Map<Persona, Integer> porcentajes = new LinkedHashMap<>();
            for (Map.Entry<String, String> entry : detalles.entrySet()) {
                String valor = entry.getValue();
                int pct;
                if (valor.isEmpty()) {
                    pct = 0;
                } else {
                    if (!valor.matches("-?\\d+")) {
                        throw new IllegalArgumentException(
                                "El porcentaje de " + entry.getKey() + " debe ser un número entero."
                        );
                    }
                    pct = Integer.parseInt(valor);
                }
                Persona participante = this.grupoActual.buscarParticipantePorNombre(entry.getKey());
                porcentajes.put(participante, pct);
            }
            estrategia = new DivisionPorcentajes(porcentajes);

        } else {
            Map<Persona, Dinero> montos = new LinkedHashMap<>();
            for (Map.Entry<String, String> entry : detalles.entrySet()) {
                String valor = entry.getValue();
                Dinero montoParticipante = valor.isEmpty()
                        ? Dinero.CERO
                        : parsearMontoNoNegativoCop(valor, "El monto de " + entry.getKey());
                Persona participante = this.grupoActual.buscarParticipantePorNombre(entry.getKey());
                montos.put(participante, montoParticipante);
            }
            estrategia = new DivisionMontosFijos(montos);
        }

        return new Gasto(descripcion, montoTotal, pagador, estrategia);
    }

    private void recalcularYRefrescarVistas() {
        if (this.grupoActual == null) {
            this.saldosActuales = List.of();
            this.transferenciasActuales = List.of();
            if (this.historial != null) {
                this.historial.actualizarGastos(null, null);
            }
            if (this.liquidacion != null) {
                this.liquidacion.actualizarLiquidacion(null, null, null);
            }
            return;
        }

        this.saldosActuales = this.liquidador.calcularSaldos(this.grupoActual);
        this.transferenciasActuales = this.liquidador.calcularLiquidacionMinima(this.grupoActual);

        if (this.historial != null) {
            this.historial.actualizarGastos(this.grupoActual.getNombre(), this.grupoActual.getGastos());
        }
        if (this.liquidacion != null) {
            this.liquidacion.actualizarLiquidacion(
                    this.grupoActual.getNombre(),
                    this.saldosActuales,
                    this.transferenciasActuales
            );
        }
    }

    private String construirResumenGasto(Gasto gastoRegistrado, boolean editado) {
        String accion = editado ? "actualizado" : "registrado";
        StringBuilder sb = new StringBuilder();
        sb.append("Gasto \"").append(gastoRegistrado.getDescripcion())
                .append("\" (").append(gastoRegistrado.getMontoTotal()).append(") ").append(accion).append(" en ")
                .append(this.grupoActual.getNombre()).append(".\n\nReparto:");
        for (Map.Entry<Persona, Dinero> cuota : gastoRegistrado.getCuotas().entrySet()) {
            sb.append("\n• ").append(cuota.getKey().getNombre()).append(": ").append(cuota.getValue());
        }
        return sb.toString();
    }

    public static Dinero parsearMontoEnteroCop(String texto, String etiquetaCampo) {
        long pesos = extraerPesosEnteros(texto, etiquetaCampo, false);
        return Dinero.positivo(pesos);
    }

    public static Dinero parsearMontoNoNegativoCop(String texto, String etiquetaCampo) {
        long pesos = extraerPesosEnteros(texto, etiquetaCampo, true);
        return Dinero.noNegativo(pesos);
    }

    private static long extraerPesosEnteros(String texto, String etiquetaCampo, boolean permitirCero) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException(etiquetaCampo + " no puede estar vacío.");
        }
        String limpio = texto.trim();
        if (limpio.startsWith("-") && limpio.substring(1).matches("\\d+|[1-9]\\d{0,2}(\\.\\d{3})+")) {
            throw new IllegalArgumentException(
                    etiquetaCampo + (permitirCero ? " no puede ser negativo." : " debe ser mayor a $0.")
            );
        }
        if (!limpio.matches("\\d+|[1-9]\\d{0,2}(\\.\\d{3})+")) {
            throw new IllegalArgumentException(
                    etiquetaCampo + " debe ser un número entero en COP (sin decimales)."
            );
        }
        return Long.parseLong(limpio.replace(".", ""));
    }

    public Grupo getGrupoActual() {
        return grupoActual;
    }

    public List<Grupo> getGrupos() {
        return List.copyOf(grupos);
    }

    public String getIdGastoEnEdicion() {
        return idGastoEnEdicion;
    }

    public List<SaldoParticipante> getSaldosActuales() {
        return saldosActuales;
    }

    public List<Transferencia> getTransferenciasActuales() {
        return transferenciasActuales;
    }
}
