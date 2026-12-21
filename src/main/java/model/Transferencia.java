package model;

import java.util.Objects;

public final class Transferencia {
    private final Persona deudor;
    private final Persona acreedor;
    private final Dinero monto;
    private boolean pagada;

    public Transferencia(Persona deudor, Persona acreedor, Dinero monto) {
        if (deudor == null || acreedor == null) {
            throw new IllegalArgumentException("El deudor y el acreedor no pueden ser nulos.");
        }
        if (deudor.equals(acreedor)) {
            throw new IllegalArgumentException("El deudor y el acreedor no pueden ser la misma persona.");
        }
        if (monto == null || !monto.esPositivo()) {
            throw new IllegalArgumentException("El monto de la transferencia debe ser mayor a $0.");
        }
        this.deudor = deudor;
        this.acreedor = acreedor;
        this.monto = monto;
        this.pagada = false;
    }

    public void marcarPagada() {
        this.pagada = true;
    }

    public Persona getDeudor() {
        return deudor;
    }

    public Persona getAcreedor() {
        return acreedor;
    }

    public Dinero getMonto() {
        return monto;
    }

    public boolean isPagada() {
        return pagada;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Transferencia that)) return false;
        return pagada == that.pagada
                && Objects.equals(deudor, that.deudor)
                && Objects.equals(acreedor, that.acreedor)
                && Objects.equals(monto, that.monto);
    }

    @Override
    public int hashCode() {
        return Objects.hash(deudor, acreedor, monto, pagada);
    }

    @Override
    public String toString() {
        return deudor.getNombre() + " le paga " + monto + " a " + acreedor.getNombre();
    }
}
