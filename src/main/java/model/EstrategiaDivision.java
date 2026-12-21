package model;

import java.util.Map;

public interface EstrategiaDivision {
    Map<Persona, Dinero> dividir(Dinero montoTotal);
}