package model;

import java.util.Objects;

public final class SaldoParticipante {
    private final Persona persona;
    private final Dinero totalPagado;
    private final Dinero totalCorrespondiente;
    private final Dinero saldoNeto;

    public SaldoParticipante(Persona persona, Dinero totalPagado, Dinero totalCorrespondiente) {
        this.persona = Objects.requireNonNull(persona, "La persona no puede ser nula.");
        this.totalPagado = Objects.requireNonNull(totalPagado, "El total pagado no puede ser nulo.");
        this.totalCorrespondiente = Objects.requireNonNull(totalCorrespondiente, "El total correspondiente no puede ser nulo.");
        this.saldoNeto = totalPagado.restar(totalCorrespondiente);
    }

    public Persona getPersona() {
        return persona;
    }

    public Dinero getTotalPagado() {
        return totalPagado;
    }

    public Dinero getTotalCorrespondiente() {
        return totalCorrespondiente;
    }

    public Dinero getSaldoNeto() {
        return saldoNeto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SaldoParticipante that)) return false;
        return Objects.equals(persona, that.persona)
                && Objects.equals(totalPagado, that.totalPagado)
                && Objects.equals(totalCorrespondiente, that.totalCorrespondiente)
                && Objects.equals(saldoNeto, that.saldoNeto);
    }

    @Override
    public int hashCode() {
        return Objects.hash(persona, totalPagado, totalCorrespondiente, saldoNeto);
    }

    @Override
    public String toString() {
        return persona.getNombre() + ": " + saldoNeto;
    }
}
