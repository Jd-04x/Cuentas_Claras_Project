package model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LiquidadorDeudas {

    public List<SaldoParticipante> calcularSaldos(Grupo grupo) {
        if (grupo == null) {
            throw new IllegalArgumentException("El grupo no puede ser nulo.");
        }

        Map<Persona, Dinero> pagadoPorPersona = new LinkedHashMap<>();
        Map<Persona, Dinero> correspondientePorPersona = new LinkedHashMap<>();

        for (Persona participante : grupo.getParticipantes()) {
            pagadoPorPersona.put(participante, Dinero.CERO);
            correspondientePorPersona.put(participante, Dinero.CERO);
        }

        for (Gasto gasto : grupo.getGastos()) {
            Persona pagador = grupo.buscarParticipantePorNombre(gasto.getPagador().getNombre());
            pagadoPorPersona.put(pagador, pagadoPorPersona.get(pagador).sumar(gasto.getMontoTotal()));

            for (Map.Entry<Persona, Dinero> entry : gasto.getCuotas().entrySet()) {
                Persona participante = grupo.buscarParticipantePorNombre(entry.getKey().getNombre());
                correspondientePorPersona.put(
                        participante,
                        correspondientePorPersona.get(participante).sumar(entry.getValue())
                );
            }
        }

        List<SaldoParticipante> saldos = new ArrayList<>();
        long sumaSaldosNetos = 0;
        for (Persona participante : grupo.getParticipantes()) {
            SaldoParticipante sp = new SaldoParticipante(
                    participante,
                    pagadoPorPersona.get(participante),
                    correspondientePorPersona.get(participante)
            );
            sumaSaldosNetos = Math.addExact(sumaSaldosNetos, sp.getSaldoNeto().getPesos());
            saldos.add(sp);
        }
        if (sumaSaldosNetos != 0L) {
            throw new IllegalStateException("Invariante violada: la suma de saldos del grupo debe ser $0, pero fue " + sumaSaldosNetos);
        }
        return List.copyOf(saldos);
    }

    public List<Transferencia> calcularLiquidacionMinima(Grupo grupo) {
        List<SaldoParticipante> saldos = calcularSaldos(grupo);

        List<NodoSaldo> deudores = new ArrayList<>();
        List<NodoSaldo> acreedores = new ArrayList<>();

        for (SaldoParticipante sp : saldos) {
            long neto = sp.getSaldoNeto().getPesos();
            if (neto < 0) {
                deudores.add(new NodoSaldo(sp.getPersona(), Math.negateExact(neto)));
            } else if (neto > 0) {
                acreedores.add(new NodoSaldo(sp.getPersona(), neto));
            }
        }

        Comparator<NodoSaldo> ordenVoraz = Comparator
                .comparingLong(NodoSaldo::getMonto).reversed()
                .thenComparing(n -> Persona.normalizarClave(n.persona.getNombre()));

        List<Transferencia> transferencias = new ArrayList<>();

        while (!deudores.isEmpty() && !acreedores.isEmpty()) {
            deudores.sort(ordenVoraz);
            acreedores.sort(ordenVoraz);

            NodoSaldo mayorDeudor = deudores.get(0);
            NodoSaldo mayorAcreedor = acreedores.get(0);

            long pago = Math.min(mayorDeudor.monto, mayorAcreedor.monto);
            transferencias.add(new Transferencia(
                    mayorDeudor.persona,
                    mayorAcreedor.persona,
                    Dinero.positivo(pago)
            ));

            mayorDeudor.monto -= pago;
            mayorAcreedor.monto -= pago;

            if (mayorDeudor.monto == 0) {
                deudores.remove(0);
            }
            if (mayorAcreedor.monto == 0) {
                acreedores.remove(0);
            }
        }

        return List.copyOf(transferencias);
    }

    private static final class NodoSaldo {
        private final Persona persona;
        private long monto;

        private NodoSaldo(Persona persona, long monto) {
            this.persona = persona;
            this.monto = monto;
        }

        private long getMonto() {
            return monto;
        }
    }
}
