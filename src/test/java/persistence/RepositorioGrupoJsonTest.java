package persistence;

import model.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RepositorioGrupoJsonTest {

    private final RepositorioGrupoJson repositorio = new RepositorioGrupoJson();

    @Test
    @DisplayName("RF-10: Guarda y carga en disco un grupo completo preservando IDs, 3 estrategias, caracteres especiales y liquidación")
    void rf10GuardarYCargarGrupoCompletoRoundTrip(@TempDir Path tempDir) {
        Grupo original = Grupo.crearDesdeNombres(
                "Paseo \"San Andrés\" \\ 2026",
                List.of("Ana María", "José Ñáñez", "Luis")
        );
        Persona ana = original.getParticipantes().get(0);
        Persona jose = original.getParticipantes().get(1);
        Persona luis = original.getParticipantes().get(2);

        // Gasto 1: Equitativa con residuo
        Gasto g1 = new Gasto("Taxis\nAeropuerto", Dinero.positivo(100_000), ana,
                new DivisionEquitativa(List.of(ana, jose, luis)));

        // Gasto 2: Porcentajes con 0% y residuo por redondeo
        Map<Persona, Integer> pcts = new LinkedHashMap<>();
        pcts.put(ana, 50);
        pcts.put(jose, 25);
        pcts.put(luis, 25);
        Gasto g2 = new Gasto("Propina \"especial\"", Dinero.positivo(10), jose, new DivisionPorcentajes(pcts));

        // Gasto 3: Montos fijos con $0
        Map<Persona, Dinero> montos = new LinkedHashMap<>();
        montos.put(ana, new Dinero(65_000));
        montos.put(jose, new Dinero(35_000));
        montos.put(luis, Dinero.CERO);
        Gasto g3 = new Gasto("Cena playa", Dinero.positivo(100_000), luis, new DivisionMontosFijos(montos));

        original.registrarGasto(g1);
        original.registrarGasto(g2);
        original.registrarGasto(g3);

        Path archivo = tempDir.resolve("subcarpeta/paseo_san_andres.json");
        repositorio.guardar(original, archivo);
        assertTrue(Files.exists(archivo));

        Grupo cargado = repositorio.cargar(archivo);

        assertEquals(original.getNombre(), cargado.getNombre());
        assertEquals(3, cargado.getParticipantes().size());
        for (int i = 0; i < 3; i++) {
            assertEquals(original.getParticipantes().get(i).getId(), cargado.getParticipantes().get(i).getId());
            assertEquals(original.getParticipantes().get(i).getNombre(), cargado.getParticipantes().get(i).getNombre());
        }

        assertEquals(3, cargado.getGastos().size());
        assertInstanceOf(DivisionEquitativa.class, cargado.getGastos().get(0).getEstrategia());
        assertInstanceOf(DivisionPorcentajes.class, cargado.getGastos().get(1).getEstrategia());
        assertInstanceOf(DivisionMontosFijos.class, cargado.getGastos().get(2).getEstrategia());

        // Verifica identidad referencial entre los participantes del grupo cargado y el pagador del gasto
        assertSame(cargado.getParticipantes().get(0), cargado.getGastos().get(0).getPagador());

        for (int i = 0; i < 3; i++) {
            assertEquals(original.getGastos().get(i).getId(), cargado.getGastos().get(i).getId());
            assertEquals(original.getGastos().get(i).getDescripcion(), cargado.getGastos().get(i).getDescripcion());
            assertEquals(original.getGastos().get(i).getMontoTotal(), cargado.getGastos().get(i).getMontoTotal());
            assertEquals(original.getGastos().get(i).getCuotas(), cargado.getGastos().get(i).getCuotas());
        }

        LiquidadorDeudas liquidador = new LiquidadorDeudas();
        assertEquals(liquidador.calcularSaldos(original), liquidador.calcularSaldos(cargado));
        assertEquals(liquidador.calcularLiquidacionMinima(original), liquidador.calcularLiquidacionMinima(cargado));
    }

    @Test
    @DisplayName("RF-10: Guarda y carga correctamente un grupo válido sin gastos registrados")
    void rf10GrupoSinGastos(@TempDir Path tempDir) {
        Grupo sinGastos = Grupo.crearDesdeNombres("Apto", List.of("Ana", "José"));
        Path archivo = tempDir.resolve("apto.json");

        repositorio.guardar(sinGastos, archivo);
        Grupo cargado = repositorio.cargar(archivo);

        assertEquals("Apto", cargado.getNombre());
        assertEquals(2, cargado.getParticipantes().size());
        assertTrue(cargado.getGastos().isEmpty());
    }

    @Test
    @DisplayName("RF-10: Rechaza archivos inexistentes, JSON corrupto y datos de negocio adulterados")
    void rf10RechazaArchivosCorruptosODatosAdulterados(@TempDir Path tempDir) throws IOException {
        assertThrows(IllegalArgumentException.class, () -> repositorio.guardar(null, tempDir.resolve("x.json")));
        assertThrows(IllegalArgumentException.class, () -> repositorio.cargar(null));
        assertThrows(IllegalArgumentException.class, () -> repositorio.cargar(tempDir.resolve("no_existe.json")));

        // Sintaxis JSON rota o vacía
        assertThrows(IllegalArgumentException.class, () -> repositorio.desdeJson(""));
        assertThrows(IllegalArgumentException.class, () -> repositorio.desdeJson("{\"nombre\": \"Paseo\""));
        assertThrows(IllegalArgumentException.class, () -> repositorio.desdeJson("[1, 2, 3]"));
        assertThrows(IllegalArgumentException.class, () -> repositorio.desdeJson("{\"nombre\": \"A\"} basura"));

        // Menos de 2 participantes en el JSON
        String unParticipante = """
                {
                  "nombre": "Paseo",
                  "participantes": [
                    { "id": "p1", "nombre": "Ana" }
                  ],
                  "gastos": []
                }
                """;
        assertThrows(IllegalArgumentException.class, () -> repositorio.desdeJson(unParticipante));

        // Participantes con nombres duplicados (ignorando mayúsculas/espacios extra)
        String nombresDuplicados = """
                {
                  "nombre": "Paseo",
                  "participantes": [
                    { "id": "p1", "nombre": "Juan   Pérez" },
                    { "id": "p2", "nombre": "juan pérez" }
                  ],
                  "gastos": []
                }
                """;
        assertThrows(IllegalArgumentException.class, () -> repositorio.desdeJson(nombresDuplicados));

        // Monto con decimales en JSON (violación de COP entero)
        String montoDecimal = """
                {
                  "nombre": "Paseo",
                  "participantes": [
                    { "id": "p1", "nombre": "Ana" },
                    { "id": "p2", "nombre": "José" }
                  ],
                  "gastos": [
                    {
                      "id": "g1",
                      "descripcion": "Cena",
                      "montoTotal": 1500.50,
                      "pagadorId": "p1",
                      "tipoDivision": "EQUITATIVA",
                      "seleccionadosIds": ["p1", "p2"]
                    }
                  ]
                }
                """;
        assertThrows(IllegalArgumentException.class, () -> repositorio.desdeJson(montoDecimal));

        // Pagador que no pertenece al grupo
        String pagadorInexistente = """
                {
                  "nombre": "Paseo",
                  "participantes": [
                    { "id": "p1", "nombre": "Ana" },
                    { "id": "p2", "nombre": "José" }
                  ],
                  "gastos": [
                    {
                      "id": "g1",
                      "descripcion": "Cena",
                      "montoTotal": 20000,
                      "pagadorId": "p99",
                      "tipoDivision": "EQUITATIVA",
                      "seleccionadosIds": ["p1", "p2"]
                    }
                  ]
                }
                """;
        assertThrows(IllegalArgumentException.class, () -> repositorio.desdeJson(pagadorInexistente));

        // Porcentajes adulterados en archivo que no suman 100%
        Path archivoAdulterado = tempDir.resolve("adulterado.json");
        Files.writeString(archivoAdulterado, """
                {
                  "nombre": "Paseo",
                  "participantes": [
                    { "id": "p1", "nombre": "Ana" },
                    { "id": "p2", "nombre": "José" }
                  ],
                  "gastos": [
                    {
                      "id": "g1",
                      "descripcion": "Cena",
                      "montoTotal": 20000,
                      "pagadorId": "p1",
                      "tipoDivision": "PORCENTAJES",
                      "porcentajes": { "p1": 60, "p2": 30 }
                    }
                  ]
                }
                """, StandardCharsets.UTF_8);
        assertThrows(IllegalArgumentException.class, () -> repositorio.cargar(archivoAdulterado));
    }
}
