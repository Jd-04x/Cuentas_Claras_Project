package model;

import java.util.ArrayList;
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
        for (Map.Entry<Persona, Integer> entry : porcentajes.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null || entry.getValue() < 0) {
                throw new IllegalArgumentException("Los porcentajes deben ser enteros mayores o iguales a 0.");
            }
            suma += entry.getValue();
        }
        if (suma != 100) {
            throw new IllegalArgumentException("Los porcentajes deben sumar exactamente 100% (actual: " + suma + "%).");
        }
        this.porcentajes = new LinkedHashMap<>(porcentajes);
    }

    @Override
    public Map<Persona, Dinero> dividir(Dinero montoTotal) {
        if (montoTotal == null || !montoTotal.esPositivo()) {
            throw new IllegalArgumentException("El monto del gasto debe ser mayor a $0.");
        }

        long total = montoTotal.getPesos();
        long acumulado = 0;
        Map<Persona, Dinero> cuotas = new LinkedHashMap<>();
        List<Persona> lista = new ArrayList<>(porcentajes.keySet());

        for (Persona p : lista) {
            long cuota = (total * porcentajes.get(p)) / 100;
            cuotas.put(p, new Dinero(cuota));
            acumulado += cuota;
        }

        long residuo = total - acumulado;
        int idx = 0;
        while (residuo > 0) {
            Persona p = lista.get(idx % lista.size());
            if (porcentajes.get(p) > 0) {
                cuotas.put(p, cuotas.get(p).sumar(new Dinero(1)));
                residuo--;
            }
            idx++;
        }
        return cuotas;
    }
}