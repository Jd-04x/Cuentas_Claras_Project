package model;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DivisionEquitativa implements EstrategiaDivision {
    private final List<Persona> seleccionados;

    public DivisionEquitativa(List<Persona> seleccionados) {
        if (seleccionados == null || seleccionados.isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar al menos un participante para dividir el gasto.");
        }
        Set<Persona> unicos = new LinkedHashSet<>();
        for (Persona persona : seleccionados) {
            if (persona == null) {
                throw new IllegalArgumentException("No se permiten participantes nulos en la división.");
            }
            unicos.add(persona);
        }
        this.seleccionados = List.copyOf(unicos);
    }

    @Override
    public Map<Persona, Dinero> dividir(Dinero montoTotal) {
        if (montoTotal == null || !montoTotal.esPositivo()) {
            throw new IllegalArgumentException("El monto del gasto debe ser mayor a $0.");
        }

        int n = seleccionados.size();
        long base = montoTotal.dividirEntre(n).getPesos();
        long residuo = montoTotal.getPesos() % n;

        Map<Persona, Dinero> cuotas = new LinkedHashMap<>();
        for (int i = 0; i < n; i++) {
            long cuota = base + (i < residuo ? 1 : 0);
            cuotas.put(seleccionados.get(i), new Dinero(cuota));
        }
        return cuotas;
    }

    public List<Persona> getSeleccionados() {
        return seleccionados;
    }
}
