package model;

import java.util.LinkedHashMap;
import java.util.Map;

public class DivisionMontosFijos implements EstrategiaDivision {
    private final Map<Persona, Dinero> montosAsignados;

    public DivisionMontosFijos(Map<Persona, Dinero> montosAsignados) {
        if (montosAsignados == null || montosAsignados.isEmpty()) {
            throw new IllegalArgumentException("Debe asignar montos a los participantes.");
        }
        for (Map.Entry<Persona, Dinero> entry : montosAsignados.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null || entry.getValue().getPesos() < 0) {
                throw new IllegalArgumentException("Los montos fijos no pueden ser negativos.");
            }
        }
        this.montosAsignados = new LinkedHashMap<>(montosAsignados);
    }

    @Override
    public Map<Persona, Dinero> dividir(Dinero montoTotal) {
        if (montoTotal == null || !montoTotal.esPositivo()) {
            throw new IllegalArgumentException("El monto del gasto debe ser mayor a $0.");
        }

        long suma = 0;
        for (Dinero d : montosAsignados.values()) {
            suma += d.getPesos();
        }
        if (suma != montoTotal.getPesos()) {
            throw new IllegalArgumentException(
                    "La suma de los montos fijos (" + new Dinero(suma) + ") debe ser igual al total del gasto (" + montoTotal + ")."
            );
        }
        return new LinkedHashMap<>(montosAsignados);
    }
}