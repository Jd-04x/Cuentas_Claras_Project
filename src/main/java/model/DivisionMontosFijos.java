package model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class DivisionMontosFijos implements EstrategiaDivision {
    private final Map<Persona, Dinero> montosAsignados;

    public DivisionMontosFijos(Map<Persona, Dinero> montosAsignados) {
        if (montosAsignados == null || montosAsignados.isEmpty()) {
            throw new IllegalArgumentException("Debe asignar montos a los participantes.");
        }
        Map<Persona, Dinero> copia = new LinkedHashMap<>();
        for (Map.Entry<Persona, Dinero> entry : montosAsignados.entrySet()) {
            Persona persona = entry.getKey();
            Dinero monto = entry.getValue();
            if (persona == null) {
                throw new IllegalArgumentException("No se permiten participantes nulos en la división por montos fijos.");
            }
            if (monto == null || monto.getPesos() < 0) {
                throw new IllegalArgumentException("Los montos fijos deben ser mayores o iguales a $0.");
            }
            if (copia.containsKey(persona)) {
                throw new IllegalArgumentException("Participante duplicado en la división por montos fijos: " + persona.getNombre());
            }
            copia.put(persona, monto);
        }
        this.montosAsignados = Collections.unmodifiableMap(copia);
    }

    @Override
    public Map<Persona, Dinero> dividir(Dinero montoTotal) {
        if (montoTotal == null || !montoTotal.esPositivo()) {
            throw new IllegalArgumentException("El monto del gasto debe ser mayor a $0.");
        }

        long suma = 0;
        for (Dinero d : montosAsignados.values()) {
            suma = Math.addExact(suma, d.getPesos());
        }
        if (suma != montoTotal.getPesos()) {
            throw new IllegalArgumentException(
                    "La suma de los montos fijos (" + new Dinero(suma) + ") debe ser igual al total del gasto (" + montoTotal + ")."
            );
        }
        return new LinkedHashMap<>(montosAsignados);
    }

    public Map<Persona, Dinero> getMontosAsignados() {
        return montosAsignados;
    }
}
