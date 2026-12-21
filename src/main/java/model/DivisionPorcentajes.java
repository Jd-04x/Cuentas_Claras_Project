package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DivisionPorcentajes implements EstrategiaDivision {
    private final Map<Persona, Integer> porcentajes;

    public DivisionPorcentajes(Map<Persona, Integer> porcentajes) {
        if (porcentajes == null || porcentajes.isEmpty()) {
            throw new IllegalArgumentException("Debe asignar porcentajes a los participantes.");
        }
        int suma = 0;
        Map<Persona, Integer> copia = new LinkedHashMap<>();
        for (Map.Entry<Persona, Integer> entry : porcentajes.entrySet()) {
            Persona persona = entry.getKey();
            Integer pct = entry.getValue();
            if (persona == null) {
                throw new IllegalArgumentException("No se permiten participantes nulos en la división por porcentajes.");
            }
            if (pct == null || pct < 0) {
                throw new IllegalArgumentException("Los porcentajes deben ser enteros mayores o iguales a 0.");
            }
            if (copia.containsKey(persona)) {
                throw new IllegalArgumentException("Participante duplicado en la división por porcentajes: " + persona.getNombre());
            }
            suma = Math.addExact(suma, pct);
            copia.put(persona, pct);
        }
        if (suma != 100) {
            throw new IllegalArgumentException("Los porcentajes deben sumar exactamente 100% (actual: " + suma + "%).");
        }
        this.porcentajes = Collections.unmodifiableMap(copia);
    }

    @Override
    public Map<Persona, Dinero> dividir(Dinero montoTotal) {
        if (montoTotal == null || !montoTotal.esPositivo()) {
            throw new IllegalArgumentException("El monto del gasto debe ser mayor a $0.");
        }

        long total = montoTotal.getPesos();
        long acumulado = 0;
        Map<Persona, Dinero> cuotas = new LinkedHashMap<>();
        List<RestoParticipante> candidatosResiduo = new ArrayList<>();

        int orden = 0;
        for (Map.Entry<Persona, Integer> entry : porcentajes.entrySet()) {
            Persona persona = entry.getKey();
            int pct = entry.getValue();

            long cuotaBase = (total / 100) * pct + ((total % 100) * pct) / 100;
            long restoCentecimas = ((total % 100) * pct) % 100;

            cuotas.put(persona, new Dinero(cuotaBase));
            acumulado = Math.addExact(acumulado, cuotaBase);

            if (pct > 0) {
                candidatosResiduo.add(new RestoParticipante(persona, restoCentecimas, orden));
            }
            orden++;
        }

        long residuo = total - acumulado;
        if (residuo > 0 && !candidatosResiduo.isEmpty()) {
            candidatosResiduo.sort(
                    Comparator.comparingLong(RestoParticipante::resto).reversed()
                            .thenComparingInt(RestoParticipante::orden)
            );
            for (int i = 0; i < residuo; i++) {
                Persona p = candidatosResiduo.get(i % candidatosResiduo.size()).persona();
                cuotas.put(p, cuotas.get(p).sumar(new Dinero(1)));
            }
        }

        return cuotas;
    }

    public Map<Persona, Integer> getPorcentajes() {
        return porcentajes;
    }

    private record RestoParticipante(Persona persona, long resto, int orden) {}
}
