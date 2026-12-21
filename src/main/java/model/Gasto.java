package model;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;

public class Gasto {
    private final String id;
    private final String descripcion;
    private final Dinero montoTotal;
    private final Persona pagador;
    private final EstrategiaDivision estrategia;
    private final Map<Persona, Dinero> cuotas;

    public Gasto(String descripcion, Dinero montoTotal, Persona pagador, EstrategiaDivision estrategia) {
        this(UUID.randomUUID().toString(), descripcion, montoTotal, pagador, estrategia);
    }

    public Gasto(String id, String descripcion, Dinero montoTotal, Persona pagador, EstrategiaDivision estrategia) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El identificador del gasto no puede estar vacío.");
        }
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción del gasto no puede estar vacía.");
        }
        if (montoTotal == null || !montoTotal.esPositivo()) {
            throw new IllegalArgumentException("El monto del gasto debe ser mayor a $0.");
        }
        if (pagador == null) {
            throw new IllegalArgumentException("Debe indicar quién pagó el gasto.");
        }
        if (estrategia == null) {
            throw new IllegalArgumentException("Debe especificar una estrategia de división.");
        }

        this.id = id.trim();
        this.descripcion = descripcion.trim().replaceAll("\\s+", " ");
        this.montoTotal = montoTotal;
        this.pagador = pagador;
        this.estrategia = estrategia;
        this.cuotas = calcularCuotas();
    }

    public Map<Persona, Dinero> calcularCuotas() {
        Map<Persona, Dinero> resultado = estrategia.dividir(montoTotal);
        if (resultado == null || resultado.isEmpty()) {
            throw new IllegalArgumentException("La división del gasto debe producir al menos una cuota.");
        }
        long sumaCuotas = 0;
        for (Map.Entry<Persona, Dinero> entry : resultado.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null || entry.getValue().getPesos() < 0) {
                throw new IllegalArgumentException("Las cuotas calculadas no pueden contener nulos ni valores negativos.");
            }
            sumaCuotas = Math.addExact(sumaCuotas, entry.getValue().getPesos());
        }
        if (sumaCuotas != montoTotal.getPesos()) {
            throw new IllegalStateException(
                    "La suma de las cuotas (" + new Dinero(sumaCuotas) + ") no coincide con el monto total (" + montoTotal + ")."
            );
        }
        return Collections.unmodifiableMap(new java.util.LinkedHashMap<>(resultado));
    }

    public String getId() {
        return id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Dinero getMontoTotal() {
        return montoTotal;
    }

    public Persona getPagador() {
        return pagador;
    }

    public EstrategiaDivision getEstrategia() {
        return estrategia;
    }

    public Map<Persona, Dinero> getCuotas() {
        return cuotas;
    }
}