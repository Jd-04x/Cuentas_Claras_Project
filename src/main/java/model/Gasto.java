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

        this.id = UUID.randomUUID().toString();
        this.descripcion = descripcion.trim();
        this.montoTotal = montoTotal;
        this.pagador = pagador;
        this.estrategia = estrategia;
        this.cuotas = Collections.unmodifiableMap(estrategia.dividir(montoTotal));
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