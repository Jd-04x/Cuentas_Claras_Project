package model;

import controller.ControladorPrincipal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DominioCuentasClarasTest {

    // ==================== RF-01: Crear grupo con participantes ====================

    @Test
    @DisplayName("RF-01: Crea grupo válido normalizando espacios extra en grupo y participantes")
    void rf01CrearGrupoValidoConNormalizacion() {
        Grupo grupo = Grupo.crearDesdeNombres("  Paseo   Cartagena  ", List.of("  Ana   María ", "José   Luis", "  Marta "));
        assertEquals("Paseo Cartagena", grupo.getNombre());
        assertEquals(3, grupo.getParticipantes().size());
        assertEquals("Ana María", grupo.getParticipantes().get(0).getNombre());
        assertEquals("José Luis", grupo.getParticipantes().get(1).getNombre());
        assertEquals("Marta", grupo.getParticipantes().get(2).getNombre());
    }

    @Test
    @DisplayName("RF-01: Rechaza nombres de grupo nulos o vacíos y menos de 2 participantes")
    void rf01RechazaNombreGrupoVacioOMenosDeDosParticipantes() {
        assertThrows(IllegalArgumentException.class, () -> new Grupo(null, List.of(new Persona("Ana"), new Persona("José"))));
        assertThrows(IllegalArgumentException.class, () -> Grupo.crearDesdeNombres("", List.of("Ana", "José")));
        assertThrows(IllegalArgumentException.class, () -> Grupo.crearDesdeNombres("   \t  ", List.of("Ana", "José")));
        assertThrows(IllegalArgumentException.class, () -> new Grupo("Paseo", null));
        assertThrows(IllegalArgumentException.class, () -> Grupo.crearDesdeNombres("Paseo", null));
        assertThrows(IllegalArgumentException.class, () -> Grupo.crearDesdeNombres("Paseo", List.of()));
        assertThrows(IllegalArgumentException.class, () -> Grupo.crearDesdeNombres("Paseo", List.of("Ana")));
    }

    @Test
    @DisplayName("RF-01: Rechaza participantes nulos, vacíos o duplicados ignorando mayúsculas y espacios extra")
    void rf01RechazaParticipantesInvalidosODuplicados() {
        assertThrows(IllegalArgumentException.class, () -> new Persona(null));
        assertThrows(IllegalArgumentException.class, () -> new Persona("   "));
        assertThrows(IllegalArgumentException.class, () -> new Grupo("Apto", Arrays.asList(new Persona("Ana"), null)));

        assertThrows(IllegalArgumentException.class, () -> Grupo.crearDesdeNombres("Apto", List.of("Ana", "Ana")));
        assertThrows(IllegalArgumentException.class, () -> Grupo.crearDesdeNombres("Apto", List.of("Ana", "ANA")));
        assertThrows(IllegalArgumentException.class, () -> Grupo.crearDesdeNombres("Apto", List.of("  Ana  ", "ana")));
        assertThrows(IllegalArgumentException.class,
                () -> Grupo.crearDesdeNombres("Apto", List.of("Juan   Carlos   Pérez", "  juan carlos pérez ")));
    }

    // ==================== RF-02: Registrar gasto y Dinero ====================

    @Test
    @DisplayName("RF-02: Valida descripción, monto positivo (> 0 COP), pagador, participantes e invariante de cuotas")
    void rf02ValidacionesCompletasDeGasto() {
        Grupo grupo = Grupo.crearDesdeNombres("Casa", List.of("Ana", "José", "Luis"));
        Persona ana = grupo.buscarParticipantePorNombre("Ana");
        Persona jose = grupo.buscarParticipantePorNombre("José");
        Persona externo = new Persona("Pedro");

        assertThrows(IllegalArgumentException.class,
                () -> new Gasto(null, Dinero.positivo(10_000), ana, new DivisionEquitativa(List.of(ana))));
        assertThrows(IllegalArgumentException.class,
                () -> new Gasto("   ", Dinero.positivo(10_000), ana, new DivisionEquitativa(List.of(ana))));
        assertThrows(IllegalArgumentException.class,
                () -> new Gasto("Cena", null, ana, new DivisionEquitativa(List.of(ana))));
        assertThrows(IllegalArgumentException.class,
                () -> new Gasto("Cena", Dinero.CERO, ana, new DivisionEquitativa(List.of(ana))));
        assertThrows(IllegalArgumentException.class,
                () -> new Gasto("Cena", new Dinero(-1), ana, new DivisionEquitativa(List.of(ana))));
        assertThrows(IllegalArgumentException.class,
                () -> new Gasto("Cena", Dinero.positivo(10_000), null, new DivisionEquitativa(List.of(ana))));
        assertThrows(IllegalArgumentException.class,
                () -> new Gasto("Cena", Dinero.positivo(10_000), ana, null));

        // Estrategia maliciosa cuya suma no coincide con el total -> Gasto la bloquea
        EstrategiaDivision estrategiaInconsistente = monto -> Map.of(ana, new Dinero(monto.getPesos() - 1));
        assertThrows(IllegalStateException.class,
                () -> new Gasto("Inconsistente", Dinero.positivo(10_000), ana, estrategiaInconsistente));

        assertThrows(IllegalArgumentException.class, () -> grupo.registrarGasto(null));

        Gasto pagadorExterno = new Gasto("Pan", Dinero.positivo(5_000), externo, new DivisionEquitativa(List.of(ana)));
        assertThrows(IllegalArgumentException.class, () -> grupo.registrarGasto(pagadorExterno));

        Gasto participanteExterno = new Gasto("Pan", Dinero.positivo(5_000), ana, new DivisionEquitativa(List.of(ana, externo)));
        assertThrows(IllegalArgumentException.class, () -> grupo.registrarGasto(participanteExterno));

        Gasto valido = new Gasto("  Cena   viernes ", Dinero.positivo(50_000), ana, new DivisionEquitativa(List.of(ana, jose)));
        grupo.registrarGasto(valido);
        assertEquals(1, grupo.getGastos().size());
        assertEquals("Cena viernes", valido.getDescripcion());
        assertFalse(valido.getCuotas().containsKey(grupo.buscarParticipantePorNombre("Luis")));
    }

    @Test
    @DisplayName("RF-02 y RF-05: Parseo estricto de montos enteros COP (con y sin separador de miles)")
    void parseoEstrictoDeMontosCop() {
        assertEquals(new Dinero(1), ControladorPrincipal.parsearMontoEnteroCop("1", "Monto"));
        assertEquals(new Dinero(80_000), ControladorPrincipal.parsearMontoEnteroCop("80000", "Monto"));
        assertEquals(new Dinero(80_000), ControladorPrincipal.parsearMontoEnteroCop("80.000", "Monto"));
        assertEquals(new Dinero(1_250_000), ControladorPrincipal.parsearMontoEnteroCop("1.250.000", "Monto"));

        assertThrows(IllegalArgumentException.class, () -> ControladorPrincipal.parsearMontoEnteroCop(null, "Monto"));
        assertThrows(IllegalArgumentException.class, () -> ControladorPrincipal.parsearMontoEnteroCop("  ", "Monto"));
        assertThrows(IllegalArgumentException.class, () -> ControladorPrincipal.parsearMontoEnteroCop("0", "Monto"));
        assertThrows(IllegalArgumentException.class, () -> ControladorPrincipal.parsearMontoEnteroCop("-1000", "Monto"));
        assertThrows(IllegalArgumentException.class, () -> ControladorPrincipal.parsearMontoEnteroCop("-1.000", "Monto"));
        assertThrows(IllegalArgumentException.class, () -> ControladorPrincipal.parsearMontoEnteroCop("1500,50", "Monto"));
        assertThrows(IllegalArgumentException.class, () -> ControladorPrincipal.parsearMontoEnteroCop("1500.50", "Monto"));
        assertThrows(IllegalArgumentException.class, () -> ControladorPrincipal.parsearMontoEnteroCop("00.000", "Monto"));
        assertThrows(IllegalArgumentException.class, () -> ControladorPrincipal.parsearMontoEnteroCop("10.00", "Monto"));
        assertThrows(IllegalArgumentException.class, () -> ControladorPrincipal.parsearMontoEnteroCop("abc", "Monto"));
        assertThrows(NumberFormatException.class,
                () -> ControladorPrincipal.parsearMontoEnteroCop("99999999999999999999999999", "Monto"));

        assertEquals(Dinero.CERO, ControladorPrincipal.parsearMontoNoNegativoCop("0", "Cuota"));
        assertEquals(new Dinero(35_000), ControladorPrincipal.parsearMontoNoNegativoCop("35.000", "Cuota"));
        assertThrows(IllegalArgumentException.class, () -> ControladorPrincipal.parsearMontoNoNegativoCop("-1", "Cuota"));
        assertThrows(IllegalArgumentException.class, () -> ControladorPrincipal.parsearMontoNoNegativoCop("10,5", "Cuota"));
    }

    // ==================== RF-03: División equitativa ====================

    @Test
    @DisplayName("RF-03: División equitativa exacta, todos los residuos posibles (0..N-1), 1 participante y monto mínimo $1")
    void rf03DivisionEquitativaTodosLosCasos() {
        Persona p1 = new Persona("Ana");
        Persona p2 = new Persona("José");
        Persona p3 = new Persona("Luis");
        Persona p4 = new Persona("Marta");

        DivisionEquitativa uno = new DivisionEquitativa(List.of(p1));
        assertEquals(Map.of(p1, new Dinero(75_000)), uno.dividir(Dinero.positivo(75_000)));

        DivisionEquitativa cuatro = new DivisionEquitativa(List.of(p1, p2, p3, p4));

        Map<Persona, Dinero> r0 = cuatro.dividir(Dinero.positivo(80_000));
        assertEquals(List.of(20_000L, 20_000L, 20_000L, 20_000L),
                r0.values().stream().map(Dinero::getPesos).toList());

        Map<Persona, Dinero> rMin = cuatro.dividir(Dinero.positivo(1));
        assertEquals(List.of(1L, 0L, 0L, 0L),
                rMin.values().stream().map(Dinero::getPesos).toList());
        assertEquals(1L, rMin.values().stream().mapToLong(Dinero::getPesos).sum());

        Map<Persona, Dinero> r2 = cuatro.dividir(Dinero.positivo(100_002));
        assertEquals(List.of(25_001L, 25_001L, 25_000L, 25_000L),
                r2.values().stream().map(Dinero::getPesos).toList());

        Map<Persona, Dinero> r3 = cuatro.dividir(Dinero.positivo(100_003));
        assertEquals(List.of(25_001L, 25_001L, 25_001L, 25_000L),
                r3.values().stream().map(Dinero::getPesos).toList());
        assertEquals(100_003L, r3.values().stream().mapToLong(Dinero::getPesos).sum());

        for (int i = 0; i < 10; i++) {
            assertEquals(r3, cuatro.dividir(Dinero.positivo(100_003)));
        }

        assertThrows(IllegalArgumentException.class, () -> new DivisionEquitativa(null));
        assertThrows(IllegalArgumentException.class, () -> new DivisionEquitativa(List.of()));
        assertThrows(IllegalArgumentException.class, () -> new DivisionEquitativa(Arrays.asList(p1, null)));
        assertThrows(IllegalArgumentException.class, () -> cuatro.dividir(null));
        assertThrows(IllegalArgumentException.class, () -> cuatro.dividir(Dinero.CERO));
    }

    // ==================== RF-04: División por porcentajes ====================

    @Test
    @DisplayName("RF-04: Porcentajes exactos, 0%, 100% a uno solo, redondeos múltiples, montos enormes y validaciones")
    void rf04DivisionPorPorcentajesTodosLosCasos() {
        Persona ana = new Persona("Ana");
        Persona jose = new Persona("José");
        Persona luis = new Persona("Luis");
        Persona marta = new Persona("Marta");

        Map<Persona, Integer> cienAUno = new LinkedHashMap<>();
        cienAUno.put(ana, 0);
        cienAUno.put(jose, 100);
        cienAUno.put(luis, 0);
        Map<Persona, Dinero> c1 = new DivisionPorcentajes(cienAUno).dividir(Dinero.positivo(55_555));
        assertEquals(new Dinero(0), c1.get(ana));
        assertEquals(new Dinero(55_555), c1.get(jose));
        assertEquals(new Dinero(0), c1.get(luis));

        Map<Persona, Integer> cincuentaVeinticinco = new LinkedHashMap<>();
        cincuentaVeinticinco.put(ana, 50);
        cincuentaVeinticinco.put(jose, 25);
        cincuentaVeinticinco.put(luis, 25);
        Map<Persona, Dinero> c2 = new DivisionPorcentajes(cincuentaVeinticinco).dividir(Dinero.positivo(10));
        assertEquals(new Dinero(5), c2.get(ana));
        assertEquals(new Dinero(3), c2.get(jose));
        assertEquals(new Dinero(2), c2.get(luis));

        Map<Persona, Integer> distintosRestos = new LinkedHashMap<>();
        distintosRestos.put(ana, 10);
        distintosRestos.put(jose, 30);
        distintosRestos.put(luis, 33);
        distintosRestos.put(marta, 27);
        Map<Persona, Dinero> c3 = new DivisionPorcentajes(distintosRestos).dividir(Dinero.positivo(10));
        assertEquals(new Dinero(1), c3.get(ana));
        assertEquals(new Dinero(3), c3.get(jose));
        assertEquals(new Dinero(3), c3.get(luis));
        assertEquals(new Dinero(3), c3.get(marta));
        assertEquals(10L, c3.values().stream().mapToLong(Dinero::getPesos).sum());

        Map<Persona, Integer> tercios = new LinkedHashMap<>();
        tercios.put(ana, 33);
        tercios.put(jose, 33);
        tercios.put(luis, 34);
        long montoEnorme = Long.MAX_VALUE - 7;
        Map<Persona, Dinero> c5 = new DivisionPorcentajes(tercios).dividir(Dinero.positivo(montoEnorme));
        long sumaEnorme = c5.get(ana).sumar(c5.get(jose)).sumar(c5.get(luis)).getPesos();
        assertEquals(montoEnorme, sumaEnorme);

        assertThrows(IllegalArgumentException.class, () -> new DivisionPorcentajes(null));
        assertThrows(IllegalArgumentException.class, () -> new DivisionPorcentajes(Map.of()));
        assertThrows(IllegalArgumentException.class, () -> new DivisionPorcentajes(Map.of(ana, 99)));
        assertThrows(IllegalArgumentException.class, () -> new DivisionPorcentajes(Map.of(ana, 101)));

        Map<Persona, Integer> duplicadoIdentidad = new IdentityHashMap<>();
        duplicadoIdentidad.put(new Persona("Ana"), 50);
        duplicadoIdentidad.put(new Persona("ana"), 50);
        assertThrows(IllegalArgumentException.class, () -> new DivisionPorcentajes(duplicadoIdentidad));
    }

    // ==================== RF-05: División por montos fijos ====================

    @Test
    @DisplayName("RF-05: Montos fijos exactos >= 0, varios en $0, rechazo de negativos, duplicados y sumas que no cuadran")
    void rf05DivisionPorMontosFijosTodosLosCasos() {
        Persona ana = new Persona("Ana");
        Persona jose = new Persona("José");
        Persona luis = new Persona("Luis");

        Map<Persona, Dinero> fijos = new LinkedHashMap<>();
        fijos.put(ana, new Dinero(0));
        fijos.put(jose, new Dinero(65_000));
        fijos.put(luis, new Dinero(35_000));

        DivisionMontosFijos estrategia = new DivisionMontosFijos(fijos);
        Map<Persona, Dinero> cuotas = estrategia.dividir(Dinero.positivo(100_000));
        assertEquals(new Dinero(0), cuotas.get(ana));
        assertEquals(new Dinero(65_000), cuotas.get(jose));
        assertEquals(new Dinero(35_000), cuotas.get(luis));

        assertThrows(IllegalArgumentException.class, () -> estrategia.dividir(Dinero.positivo(99_999)));
        assertThrows(IllegalArgumentException.class, () -> estrategia.dividir(Dinero.positivo(100_001)));

        Map<Persona, Dinero> duplicadoIdentidad = new IdentityHashMap<>();
        duplicadoIdentidad.put(new Persona("Ana"), new Dinero(50_000));
        duplicadoIdentidad.put(new Persona("ANA"), new Dinero(50_000));
        assertThrows(IllegalArgumentException.class, () -> new DivisionMontosFijos(duplicadoIdentidad));
    }

    // ==================== RF-06: Calcular saldos individuales ====================

    @Test
    @DisplayName("RF-06: Calcula saldos individuales combinando estrategias y garantiza suma exacta = 0 en todo caso")
    void rf06CalcularSaldosIndividualesGarantizaSumaCero() {
        Grupo grupo = Grupo.crearDesdeNombres("Apartamento", List.of("Ana", "José", "Luis", "Marta"));
        Persona ana = grupo.buscarParticipantePorNombre("Ana");
        Persona jose = grupo.buscarParticipantePorNombre("José");
        Persona luis = grupo.buscarParticipantePorNombre("Luis");
        Persona marta = grupo.buscarParticipantePorNombre("Marta");
        LiquidadorDeudas liquidador = new LiquidadorDeudas();

        assertThrows(IllegalArgumentException.class, () -> liquidador.calcularSaldos(null));

        // Grupo sin gastos -> todos en $0, suma = 0
        List<SaldoParticipante> saldosIniciales = liquidador.calcularSaldos(grupo);
        assertEquals(4, saldosIniciales.size());
        assertTrue(saldosIniciales.stream().allMatch(s -> s.getSaldoNeto().esCero()));

        // Gasto 1 (Equitativo con residuo): Ana paga $100.000 entre Ana, José y Luis (33.334, 33.333, 33.333)
        grupo.registrarGasto(new Gasto("Mercado", Dinero.positivo(100_000), ana,
                new DivisionEquitativa(List.of(ana, jose, luis))));

        // Gasto 2 (Porcentajes): José paga $50.000 -> Luis 60% (30.000), Marta 40% (20.000), José no consume (0%)
        Map<Persona, Integer> pcts = new LinkedHashMap<>();
        pcts.put(luis, 60);
        pcts.put(marta, 40);
        pcts.put(jose, 0);
        grupo.registrarGasto(new Gasto("Internet", Dinero.positivo(50_000), jose, new DivisionPorcentajes(pcts)));

        // Gasto 3 (Montos fijos): Marta paga $40.000 -> Ana 15.000, Marta 25.000
        Map<Persona, Dinero> fijos = new LinkedHashMap<>();
        fijos.put(ana, new Dinero(15_000));
        fijos.put(marta, new Dinero(25_000));
        grupo.registrarGasto(new Gasto("Aseo", Dinero.positivo(40_000), marta, new DivisionMontosFijos(fijos)));

        List<SaldoParticipante> saldos = liquidador.calcularSaldos(grupo);
        // Ana: pagó 100.000, le toca 33.334 + 15.000 = 48.334 -> neto +51.666
        assertEquals(new Dinero(100_000), saldos.get(0).getTotalPagado());
        assertEquals(new Dinero(48_334), saldos.get(0).getTotalCorrespondiente());
        assertEquals(new Dinero(51_666), saldos.get(0).getSaldoNeto());

        // José: pagó 50.000, le toca 33.333 -> neto +16.667
        assertEquals(new Dinero(16_667), saldos.get(1).getSaldoNeto());

        // Luis: pagó 0, le toca 33.333 + 30.000 = 63.333 -> neto -63.333
        assertEquals(new Dinero(-63_333), saldos.get(2).getSaldoNeto());

        // Marta: pagó 40.000, le toca 20.000 + 25.000 = 45.000 -> neto -5.000
        assertEquals(new Dinero(-5_000), saldos.get(3).getSaldoNeto());

        long sumaTotalSaldos = saldos.stream().mapToLong(s -> s.getSaldoNeto().getPesos()).sum();
        assertEquals(0L, sumaTotalSaldos);
    }

    // ==================== RF-07: Liquidación mínima de deudas ====================

    @Test
    @DisplayName("RF-07: Liquidación voraz determinista deja todos los saldos en 0, <= N-1 pagos y desempate alfabético")
    void rf07LiquidacionVorazDeterministaDejaSaldosEnCero() {
        LiquidadorDeudas liquidador = new LiquidadorDeudas();

        // Caso 1: Paseo de 4 amigos (ejemplo del README)
        Grupo paseo = Grupo.crearDesdeNombres("Paseo", List.of("Ana", "José", "Luis", "Marta"));
        Persona ana = paseo.buscarParticipantePorNombre("Ana");
        Persona jose = paseo.buscarParticipantePorNombre("José");
        Persona luis = paseo.buscarParticipantePorNombre("Luis");
        Persona marta = paseo.buscarParticipantePorNombre("Marta");
        List<Persona> todos = List.of(jose, ana, luis, marta);

        paseo.registrarGasto(new Gasto("Gasolina", Dinero.positivo(80_000), jose, new DivisionEquitativa(todos)));
        paseo.registrarGasto(new Gasto("Hotel", Dinero.positivo(240_000), ana, new DivisionEquitativa(todos)));
        paseo.registrarGasto(new Gasto("Comida", Dinero.positivo(100_000), luis, new DivisionEquitativa(todos)));
        paseo.registrarGasto(new Gasto("Cerveza", Dinero.positivo(36_000), marta,
                new DivisionEquitativa(List.of(jose, luis, marta))));

        List<Transferencia> pagosPaseo = liquidador.calcularLiquidacionMinima(paseo);
        assertEquals(3, pagosPaseo.size());
        assertEquals(marta, pagosPaseo.get(0).getDeudor());
        assertEquals(ana, pagosPaseo.get(0).getAcreedor());
        assertEquals(new Dinero(81_000), pagosPaseo.get(0).getMonto());
        assertEquals(jose, pagosPaseo.get(1).getDeudor());
        assertEquals(new Dinero(37_000), pagosPaseo.get(1).getMonto());
        assertEquals(luis, pagosPaseo.get(2).getDeudor());
        assertEquals(new Dinero(17_000), pagosPaseo.get(2).getMonto());
        verificarTransferenciasSaldanTodoACero(liquidador.calcularSaldos(paseo), pagosPaseo);

        // Caso 2: Empate exacto entre múltiples acreedores y deudores -> desempate alfabético determinista
        // Beto (+50k), Zoe (+50k), Carlos (-50k), Diana (-50k)
        Grupo empate = Grupo.crearDesdeNombres("Empate", List.of("Zoe", "Diana", "Beto", "Carlos"));
        Persona zoe = empate.buscarParticipantePorNombre("Zoe");
        Persona diana = empate.buscarParticipantePorNombre("Diana");
        Persona beto = empate.buscarParticipantePorNombre("Beto");
        Persona carlos = empate.buscarParticipantePorNombre("Carlos");

        empate.registrarGasto(new Gasto("G1", Dinero.positivo(100_000), beto, new DivisionEquitativa(List.of(beto, carlos))));
        empate.registrarGasto(new Gasto("G2", Dinero.positivo(100_000), zoe, new DivisionEquitativa(List.of(zoe, diana))));

        List<Transferencia> pagosEmpate = liquidador.calcularLiquidacionMinima(empate);
        assertEquals(2, pagosEmpate.size());
        // Por orden alfabético ante empate en $50.000: Carlos -> Beto primero, luego Diana -> Zoe
        assertEquals(carlos, pagosEmpate.get(0).getDeudor());
        assertEquals(beto, pagosEmpate.get(0).getAcreedor());
        assertEquals(new Dinero(50_000), pagosEmpate.get(0).getMonto());

        assertEquals(diana, pagosEmpate.get(1).getDeudor());
        assertEquals(zoe, pagosEmpate.get(1).getAcreedor());
        assertEquals(new Dinero(50_000), pagosEmpate.get(1).getMonto());

        assertEquals(pagosEmpate, liquidador.calcularLiquidacionMinima(empate));
        verificarTransferenciasSaldanTodoACero(liquidador.calcularSaldos(empate), pagosEmpate);

        // Caso 3: Todos a mano -> 0 transferencias
        Grupo aMano = Grupo.crearDesdeNombres("Parejos", List.of("Ana", "José"));
        Persona a = aMano.buscarParticipantePorNombre("Ana");
        Persona j = aMano.buscarParticipantePorNombre("José");
        aMano.registrarGasto(new Gasto("Ida", Dinero.positivo(20_000), a, new DivisionEquitativa(List.of(a, j))));
        aMano.registrarGasto(new Gasto("Vuelta", Dinero.positivo(20_000), j, new DivisionEquitativa(List.of(a, j))));
        assertTrue(liquidador.calcularLiquidacionMinima(aMano).isEmpty());
    }

    // ==================== RF-08 y RF-09: Editar y eliminar gasto con recálculo ====================

    @Test
    @DisplayName("RF-08 y RF-09: Editar y eliminar gastos conserva integridad y recalcula saldos y transferencias")
    void rf08YRf09EditarYEliminarRecalculaSaldosYTransferencias() {
        Grupo grupo = Grupo.crearDesdeNombres("Viaje", List.of("Ana", "José", "Luis"));
        Persona ana = grupo.buscarParticipantePorNombre("Ana");
        Persona jose = grupo.buscarParticipantePorNombre("José");
        Persona luis = grupo.buscarParticipantePorNombre("Luis");
        List<Persona> todos = grupo.getParticipantes();
        LiquidadorDeudas liquidador = new LiquidadorDeudas();

        Gasto g1 = new Gasto("Almuerzo", Dinero.positivo(60_000), ana, new DivisionEquitativa(todos));
        Gasto g2 = new Gasto("Taxis", Dinero.positivo(30_000), jose, new DivisionEquitativa(todos));
        grupo.registrarGasto(g1);
        grupo.registrarGasto(g2);

        // Inicialmente: Ana (+30k), José (0), Luis (-30k) -> 1 pago: Luis -> Ana $30.000
        List<Transferencia> pagosIniciales = liquidador.calcularLiquidacionMinima(grupo);
        assertEquals(1, pagosIniciales.size());
        assertEquals(luis, pagosIniciales.get(0).getDeudor());
        assertEquals(ana, pagosIniciales.get(0).getAcreedor());
        assertEquals(new Dinero(30_000), pagosIniciales.get(0).getMonto());

        // RF-08: Editar g2 (cambiar pagador a Luis, monto a $90.000 y estrategia a Montos Fijos)
        String idG2 = g2.getId();
        Map<Persona, Dinero> nuevosMontos = new LinkedHashMap<>();
        nuevosMontos.put(ana, new Dinero(30_000));
        nuevosMontos.put(jose, new Dinero(30_000));
        nuevosMontos.put(luis, new Dinero(30_000));
        Gasto g2Editado = new Gasto("Taxis y peajes", Dinero.positivo(90_000), luis, new DivisionMontosFijos(nuevosMontos));

        grupo.editarGasto(idG2, g2Editado);
        assertEquals(idG2, grupo.buscarGastoPorId(idG2).getId());
        assertEquals("Taxis y peajes", grupo.buscarGastoPorId(idG2).getDescripcion());

        // Recálculo tras edición:
        // Ana: pagó 60k, le toca 20k + 30k = 50k -> +10k
        // José: pagó 0, le toca 20k + 30k = 50k -> -50k
        // Luis: pagó 90k, le toca 20k + 30k = 50k -> +40k
        List<SaldoParticipante> saldosTrasEditar = liquidador.calcularSaldos(grupo);
        assertEquals(new Dinero(10_000), saldosTrasEditar.get(0).getSaldoNeto());
        assertEquals(new Dinero(-50_000), saldosTrasEditar.get(1).getSaldoNeto());
        assertEquals(new Dinero(40_000), saldosTrasEditar.get(2).getSaldoNeto());
        List<Transferencia> pagosTrasEditar = liquidador.calcularLiquidacionMinima(grupo);
        assertEquals(2, pagosTrasEditar.size());
        verificarTransferenciasSaldanTodoACero(saldosTrasEditar, pagosTrasEditar);

        // RF-09: Eliminar g1 -> queda solo g2Editado (Luis pagó 90k: 30k c/u -> Ana -30k, José -30k, Luis +60k)
        grupo.eliminarGasto(g1.getId());
        assertEquals(1, grupo.getGastos().size());

        List<SaldoParticipante> saldosTrasEliminar = liquidador.calcularSaldos(grupo);
        assertEquals(new Dinero(-30_000), saldosTrasEliminar.get(0).getSaldoNeto());
        assertEquals(new Dinero(-30_000), saldosTrasEliminar.get(1).getSaldoNeto());
        assertEquals(new Dinero(60_000), saldosTrasEliminar.get(2).getSaldoNeto());

        List<Transferencia> pagosTrasEliminar = liquidador.calcularLiquidacionMinima(grupo);
        assertEquals(2, pagosTrasEliminar.size());
        verificarTransferenciasSaldanTodoACero(saldosTrasEliminar, pagosTrasEliminar);

        // Validaciones de ID inválido en editar/eliminar/buscar
        assertThrows(IllegalArgumentException.class, () -> grupo.buscarGastoPorId(" "));
        assertThrows(IllegalArgumentException.class, () -> grupo.editarGasto(null, g2Editado));
        assertThrows(IllegalArgumentException.class, () -> grupo.editarGasto("inexistente", g2Editado));
        assertThrows(IllegalArgumentException.class, () -> grupo.eliminarGasto(null));
        assertThrows(IllegalArgumentException.class, () -> grupo.eliminarGasto("inexistente"));
    }

    private static void verificarTransferenciasSaldanTodoACero(
            List<SaldoParticipante> saldos,
            List<Transferencia> transferencias
    ) {
        Map<Persona, Long> balance = new HashMap<>();
        for (SaldoParticipante sp : saldos) {
            balance.put(sp.getPersona(), sp.getSaldoNeto().getPesos());
        }
        for (Transferencia t : transferencias) {
            // El deudor entrega dinero (su deuda negativa sube hacia 0) y el acreedor lo recibe (su saldo positivo baja hacia 0)
            balance.put(t.getDeudor(), balance.get(t.getDeudor()) + t.getMonto().getPesos());
            balance.put(t.getAcreedor(), balance.get(t.getAcreedor()) - t.getMonto().getPesos());
        }
        for (Map.Entry<Persona, Long> entry : balance.entrySet()) {
            assertEquals(0L, entry.getValue(), "El participante " + entry.getKey().getNombre() + " no quedó en $0");
        }
    }
}
