package model;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Objects;

public final class Dinero implements Comparable<Dinero> {
    public static final Dinero CERO = new Dinero(0);
    private final long pesos;

    public Dinero(long pesos) {
        this.pesos = pesos;
    }

    public static Dinero positivo(long pesos) {
        if (pesos <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a $0.");
        }
        return new Dinero(pesos);
    }

    public static Dinero noNegativo(long pesos) {
        if (pesos < 0) {
            throw new IllegalArgumentException("El monto no puede ser negativo.");
        }
        return new Dinero(pesos);
    }

    public long getPesos() {
        return pesos;
    }

    public Dinero sumar(Dinero otro) {
        Objects.requireNonNull(otro, "El dinero a sumar no puede ser nulo.");
        return new Dinero(Math.addExact(this.pesos, otro.pesos));
    }

    public Dinero restar(Dinero otro) {
        Objects.requireNonNull(otro, "El dinero a restar no puede ser nulo.");
        return new Dinero(Math.subtractExact(this.pesos, otro.pesos));
    }

    public Dinero dividirEntre(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad entre la cual dividir debe ser mayor a 0.");
        }
        return new Dinero(this.pesos / cantidad);
    }

    public boolean esPositivo() {
        return pesos > 0;
    }

    public boolean esCero() {
        return pesos == 0;
    }

    @Override
    public int compareTo(Dinero o) {
        return Long.compare(this.pesos, o.pesos);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Dinero dinero)) return false;
        return pesos == dinero.pesos;
    }

    @Override
    public int hashCode() {
        return Objects.hash(pesos);
    }

    @Override
    public String toString() {
        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"));
        nf.setMaximumFractionDigits(0);
        return nf.format(pesos);
    }
}