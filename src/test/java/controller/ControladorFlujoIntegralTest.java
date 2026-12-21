package controller;

import model.Dinero;
import model.Gasto;
import model.Grupo;
import model.Persona;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import view.PanelGasto;
import view.PanelGrupo;
import view.PanelHistorial;
import view.PanelLiquidacion;
import view.Vista;

import javax.swing.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ControladorFlujoIntegralTest {

    private static final class VistaEspia implements Vista {
        final List<String> errores = new ArrayList<>();
        final List<String> infos = new ArrayList<>();
        boolean respuestaConfirmacion = true;
        String pestanaActual = "GRUPO";

        @Override
        public void actualizarParticipantes(List<String> participantes) {}

        @Override
        public void mostrarError(String mensaje) {
            errores.add(mensaje);
        }

        @Override
        public void mostrarInfo(String mensaje) {
            infos.add(mensaje);
        }

        @Override
        public boolean confirmarAccion(String mensaje) {
            return respuestaConfirmacion;
        }

        @Override
        public void mostrarPestanaGasto() {
            pestanaActual = "GASTO";
        }

        @Override
        public void mostrarPestanaHistorial() {
            pestanaActual = "HISTORIAL";
        }

        void limpiar() {
            errores.clear();
            infos.clear();
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T campoPrivado(Object objeto, String nombreCampo) {
        try {
            Field f = objeto.getClass().getDeclaredField(nombreCampo);
            f.setAccessible(true);
            return (T) f.get(objeto);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("Flujo MVC integral RF-01 a RF-05: validaciones de UI, creación de grupo y 3 modos de división")
    void flujoCompletoMvcRf01ARf05() {
        PanelGrupo panelGrupo = new PanelGrupo();
        PanelGasto panelGasto = new PanelGasto();
        VistaEspia vista = new VistaEspia();
        ControladorPrincipal ctrl = new ControladorPrincipal(vista, panelGasto, panelGrupo);

        JTextField txtNombreGrupo = campoPrivado(panelGrupo, "txtNombreGrupo");
        JTextField txtParticipante = campoPrivado(panelGrupo, "txtParticipante");

        panelGasto.getBtnRegistrarGasto().doClick();
        assertEquals(1, vista.errores.size());
        vista.limpiar();

        txtParticipante.setText("  Ana   María ");
        panelGrupo.getBtnAgregar().doClick();
        txtParticipante.setText("ana    maría");
        panelGrupo.getBtnAgregar().doClick();
        assertEquals(1, vista.errores.size());
        vista.limpiar();

        txtParticipante.setText("José");
        panelGrupo.getBtnAgregar().doClick();
        txtParticipante.setText("Luis");
        panelGrupo.getBtnAgregar().doClick();

        txtNombreGrupo.setText("  Paseo   Amigos ");
        panelGrupo.getBtnCrearGrupo().doClick();
        assertTrue(vista.errores.isEmpty());
        Grupo grupo = ctrl.getGrupoActual();
        assertNotNull(grupo);
        vista.limpiar();

        JTextField txtDescripcion = campoPrivado(panelGasto, "txtDescripcion");
        JTextField txtMonto = campoPrivado(panelGasto, "txtMonto");
        JComboBox<String> cmbPagador = campoPrivado(panelGasto, "cmbPagador");
        JComboBox<String> cmbTipoDivision = campoPrivado(panelGasto, "cmbTipoDivision");
        Map<String, JTextField> detalles = campoPrivado(panelGasto, "detalles");

        // RF-03: EQUITATIVA
        cmbTipoDivision.setSelectedItem("EQUITATIVA");
        cmbPagador.setSelectedItem("Ana María");
        txtDescripcion.setText("Taxi aeropuerto");
        txtMonto.setText("100.000");
        panelGasto.getBtnRegistrarGasto().doClick();
        assertTrue(vista.errores.isEmpty());
        assertEquals(new Dinero(33_334), grupo.getGastos().get(0).getCuotas().get(grupo.getParticipantes().get(0)));
        vista.limpiar();

        // RF-04: PORCENTAJES
        cmbTipoDivision.setSelectedItem("PORCENTAJES");
        cmbPagador.setSelectedItem("José");
        txtDescripcion.setText("Propina");
        txtMonto.setText("10");
        detalles.get("Ana María").setText("50");
        detalles.get("José").setText("25");
        detalles.get("Luis").setText("25");
        panelGasto.getBtnRegistrarGasto().doClick();
        assertTrue(vista.errores.isEmpty());
        assertEquals(new Dinero(3), grupo.getGastos().get(1).getCuotas().get(grupo.getParticipantes().get(1)));
        vista.limpiar();

        // RF-05: MONTOS
        cmbTipoDivision.setSelectedItem("MONTOS");
        cmbPagador.setSelectedItem("Luis");
        txtDescripcion.setText("Cena");
        txtMonto.setText("90.000");
        detalles.get("Ana María").setText("55.000");
        detalles.get("José").setText("35000");
        detalles.get("Luis").setText("0");
        panelGasto.getBtnRegistrarGasto().doClick();
        assertTrue(vista.errores.isEmpty());
        assertEquals(3, grupo.getGastos().size());
    }

    @Test
    @DisplayName("Flujo MVC integral RF-06 a RF-09: Historial, Saldos, Liquidación, Edición y Eliminación con recálculo")
    void flujoCompletoMvcRf06ARf09() {
        PanelGrupo panelGrupo = new PanelGrupo();
        PanelGasto panelGasto = new PanelGasto();
        PanelHistorial panelHistorial = new PanelHistorial();
        PanelLiquidacion panelLiquidacion = new PanelLiquidacion();
        VistaEspia vista = new VistaEspia();

        ControladorPrincipal ctrl = new ControladorPrincipal(
                vista, panelGasto, panelGrupo, panelHistorial, panelLiquidacion
        );

        JTextField txtNombreGrupo = campoPrivado(panelGrupo, "txtNombreGrupo");
        JTextField txtParticipante = campoPrivado(panelGrupo, "txtParticipante");
        JTextField txtDescripcion = campoPrivado(panelGasto, "txtDescripcion");
        JTextField txtMonto = campoPrivado(panelGasto, "txtMonto");
        JComboBox<String> cmbPagador = campoPrivado(panelGasto, "cmbPagador");
        JComboBox<String> cmbTipoDivision = campoPrivado(panelGasto, "cmbTipoDivision");
        Map<String, JTextField> detalles = campoPrivado(panelGasto, "detalles");

        // Crear grupo de 3 personas: Ana, José, Luis
        for (String nombre : List.of("Ana", "José", "Luis")) {
            txtParticipante.setText(nombre);
            panelGrupo.getBtnAgregar().doClick();
        }
        txtNombreGrupo.setText("Viaje");
        panelGrupo.getBtnCrearGrupo().doClick();
        vista.limpiar();

        // Inicialmente: 3 filas en tablaSaldos con $0 y 0 filas en tablaTransferencias
        assertEquals(3, panelLiquidacion.getTablaSaldos().getRowCount());
        assertEquals(0, panelLiquidacion.getTablaTransferencias().getRowCount());

        // Registrar Gasto 1: Ana paga $60.000 equitativo (20k c/u)
        cmbTipoDivision.setSelectedItem("EQUITATIVA");
        cmbPagador.setSelectedItem("Ana");
        txtDescripcion.setText("Almuerzo");
        txtMonto.setText("60.000");
        panelGasto.getBtnRegistrarGasto().doClick();

        // Registrar Gasto 2: José paga $30.000 equitativo (10k c/u)
        cmbPagador.setSelectedItem("José");
        txtDescripcion.setText("Taxis");
        txtMonto.setText("30.000");
        panelGasto.getBtnRegistrarGasto().doClick();
        vista.limpiar();

        // Verificar RF-06 y RF-07 en tablas Swing:
        // Ana (+30k), José (0), Luis (-30k) -> 1 transferencia: Luis -> Ana $30.000
        assertEquals(2, panelHistorial.getTablaGastos().getRowCount());
        assertEquals(1, panelLiquidacion.getTablaTransferencias().getRowCount());
        assertEquals("Luis", panelLiquidacion.getTablaTransferencias().getValueAt(0, 0));
        assertEquals("Ana", panelLiquidacion.getTablaTransferencias().getValueAt(0, 2));
        assertEquals(new Dinero(30_000), ctrl.getTransferenciasActuales().get(0).getMonto());

        // Intentar editar o eliminar sin selección en la tabla -> muestra error
        panelHistorial.getTablaGastos().clearSelection();
        panelHistorial.getBtnEditar().doClick();
        assertEquals(1, vista.errores.size());
        panelHistorial.getBtnEliminar().doClick();
        assertEquals(2, vista.errores.size());
        vista.limpiar();

        // RF-08: Seleccionar fila 1 ("Taxis"), pulsar Editar, verificar carga y luego Cancelar edición
        String idGasto2 = ctrl.getGrupoActual().getGastos().get(1).getId();
        panelHistorial.seleccionarFila(1);
        panelHistorial.getBtnEditar().doClick();

        assertEquals("GASTO", vista.pestanaActual);
        assertEquals(idGasto2, ctrl.getIdGastoEnEdicion());
        assertEquals("Taxis", panelGasto.getDescripcion());
        assertEquals("30000", panelGasto.getMontoTexto());
        assertTrue(panelGasto.getBtnCancelarEdicion().isVisible());

        // Cancelar edición no altera datos
        panelGasto.getBtnCancelarEdicion().doClick();
        assertNull(ctrl.getIdGastoEnEdicion());
        assertFalse(panelGasto.getBtnCancelarEdicion().isVisible());
        assertEquals(new Dinero(30_000), ctrl.getTransferenciasActuales().get(0).getMonto());

        // RF-08: Ahora editar fila 1 cambiando a MONTOS ($90.000 pagado por Luis: 30k c/u) y Guardar cambios
        panelHistorial.seleccionarFila(1);
        panelHistorial.getBtnEditar().doClick();
        txtDescripcion.setText("Taxis y peajes");
        txtMonto.setText("90.000");
        cmbPagador.setSelectedItem("Luis");
        cmbTipoDivision.setSelectedItem("MONTOS");
        detalles.get("Ana").setText("30.000");
        detalles.get("José").setText("30.000");
        detalles.get("Luis").setText("30.000");
        panelGasto.getBtnRegistrarGasto().doClick(); // "Guardar cambios"

        assertTrue(vista.errores.isEmpty());
        assertNull(ctrl.getIdGastoEnEdicion());
        assertEquals("HISTORIAL", vista.pestanaActual);
        // Conservó el mismo ID de entidad Gasto
        assertEquals(idGasto2, ctrl.getGrupoActual().getGastos().get(1).getId());
        assertEquals("Taxis y peajes", panelHistorial.getTablaGastos().getValueAt(1, 0));

        // Recálculo automático tras edición: Ana (+10k), José (-50k), Luis (+40k) -> 2 pagos (José -> Luis 40k, José -> Ana 10k)
        assertEquals(2, ctrl.getTransferenciasActuales().size());
        assertEquals(2, panelLiquidacion.getTablaTransferencias().getRowCount());
        assertEquals(new Dinero(40_000), ctrl.getTransferenciasActuales().get(0).getMonto());
        assertEquals(new Dinero(10_000), ctrl.getTransferenciasActuales().get(1).getMonto());
        vista.limpiar();

        // RF-09: Si el usuario responde NO en confirmarAccion, no se elimina el gasto
        vista.respuestaConfirmacion = false;
        panelHistorial.seleccionarFila(0);
        panelHistorial.getBtnEliminar().doClick();
        assertEquals(2, ctrl.getGrupoActual().getGastos().size());

        // RF-09: Si un gasto está en modo edición y se elimina desde Historial, cancela edición y recalcula todo
        vista.respuestaConfirmacion = true;
        panelHistorial.seleccionarFila(0); // "Almuerzo"
        panelHistorial.getBtnEditar().doClick();
        assertNotNull(ctrl.getIdGastoEnEdicion());

        panelHistorial.seleccionarFila(0);
        panelHistorial.getBtnEliminar().doClick();

        assertNull(ctrl.getIdGastoEnEdicion()); // Salió de modo edición automáticamente
        assertEquals(1, ctrl.getGrupoActual().getGastos().size());
        assertEquals(1, panelHistorial.getTablaGastos().getRowCount());

        // Recálculo automático tras eliminar "Almuerzo": queda solo "Taxis y peajes" (Luis pagó 90k, 30k c/u)
        // Saldos: Ana -30k, José -30k, Luis +60k -> 2 pagos hacia Luis de $30.000
        assertEquals(new Dinero(-30_000), ctrl.getSaldosActuales().get(0).getSaldoNeto());
        assertEquals(new Dinero(-30_000), ctrl.getSaldosActuales().get(1).getSaldoNeto());
        assertEquals(new Dinero(60_000), ctrl.getSaldosActuales().get(2).getSaldoNeto());
        assertEquals(2, ctrl.getTransferenciasActuales().size());
        assertEquals(2, panelLiquidacion.getTablaTransferencias().getRowCount());

        // Eliminar el último gasto deja todo saldado ($0 y 0 transferencias)
        panelHistorial.seleccionarFila(0);
        panelHistorial.getBtnEliminar().doClick();
        assertEquals(0, panelHistorial.getTablaGastos().getRowCount());
        assertEquals(0, panelLiquidacion.getTablaTransferencias().getRowCount());
        assertTrue(ctrl.getTransferenciasActuales().isEmpty());
        assertTrue(ctrl.getSaldosActuales().stream().allMatch(s -> s.getSaldoNeto().esCero()));
    }
}
