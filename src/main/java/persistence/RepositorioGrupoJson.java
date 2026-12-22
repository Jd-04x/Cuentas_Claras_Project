package persistence;

import model.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RepositorioGrupoJson {

    public void guardar(Grupo grupo, Path rutaArchivo) {
        if (grupo == null) {
            throw new IllegalArgumentException("El grupo a guardar no puede ser nulo.");
        }
        if (rutaArchivo == null) {
            throw new IllegalArgumentException("La ruta del archivo no puede ser nula.");
        }

        String json = aJson(grupo);
        try {
            Path padre = rutaArchivo.toAbsolutePath().getParent();
            if (padre != null && !Files.exists(padre)) {
                Files.createDirectories(padre);
            }
            Files.writeString(rutaArchivo, json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar el archivo JSON: " + e.getMessage(), e);
        }
    }

    public Grupo cargar(Path rutaArchivo) {
        if (rutaArchivo == null) {
            throw new IllegalArgumentException("La ruta del archivo no puede ser nula.");
        }
        if (!Files.exists(rutaArchivo) || !Files.isRegularFile(rutaArchivo)) {
            throw new IllegalArgumentException("El archivo seleccionado no existe: " + rutaArchivo);
        }
        try {
            String contenido = Files.readString(rutaArchivo, StandardCharsets.UTF_8);
            return desdeJson(contenido);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el archivo JSON: " + e.getMessage(), e);
        }
    }

    public String aJson(Grupo grupo) {
        if (grupo == null) {
            throw new IllegalArgumentException("El grupo no puede ser nulo.");
        }

        Map<String, Object> raiz = new LinkedHashMap<>();
        raiz.put("nombre", grupo.getNombre());

        List<Map<String, Object>> listaParticipantes = new ArrayList<>();
        for (Persona p : grupo.getParticipantes()) {
            Map<String, Object> dtoPersona = new LinkedHashMap<>();
            dtoPersona.put("id", p.getId());
            dtoPersona.put("nombre", p.getNombre());
            listaParticipantes.add(dtoPersona);
        }
        raiz.put("participantes", listaParticipantes);

        List<Map<String, Object>> listaGastos = new ArrayList<>();
        for (Gasto g : grupo.getGastos()) {
            Persona pagadorEnGrupo = grupo.buscarParticipantePorNombre(g.getPagador().getNombre());
            Map<String, Object> dtoGasto = new LinkedHashMap<>();
            dtoGasto.put("id", g.getId());
            dtoGasto.put("descripcion", g.getDescripcion());
            dtoGasto.put("montoTotal", g.getMontoTotal().getPesos());
            dtoGasto.put("pagadorId", pagadorEnGrupo.getId());

            EstrategiaDivision est = g.getEstrategia();
            if (est instanceof DivisionEquitativa eq) {
                dtoGasto.put("tipoDivision", "EQUITATIVA");
                List<String> idsSeleccionados = new ArrayList<>();
                for (Persona sel : eq.getSeleccionados()) {
                    idsSeleccionados.add(grupo.buscarParticipantePorNombre(sel.getNombre()).getId());
                }
                dtoGasto.put("seleccionadosIds", idsSeleccionados);

            } else if (est instanceof DivisionPorcentajes pct) {
                dtoGasto.put("tipoDivision", "PORCENTAJES");
                Map<String, Object> mapaPct = new LinkedHashMap<>();
                for (Map.Entry<Persona, Integer> entry : pct.getPorcentajes().entrySet()) {
                    Persona p = grupo.buscarParticipantePorNombre(entry.getKey().getNombre());
                    mapaPct.put(p.getId(), entry.getValue());
                }
                dtoGasto.put("porcentajes", mapaPct);

            } else if (est instanceof DivisionMontosFijos fijos) {
                dtoGasto.put("tipoDivision", "MONTOS");
                Map<String, Object> mapaMontos = new LinkedHashMap<>();
                for (Map.Entry<Persona, Dinero> entry : fijos.getMontosAsignados().entrySet()) {
                    Persona p = grupo.buscarParticipantePorNombre(entry.getKey().getNombre());
                    mapaMontos.put(p.getId(), entry.getValue().getPesos());
                }
                dtoGasto.put("montos", mapaMontos);

            } else {
                // Respaldo genérico por cuotas fijas si existiera otra estrategia personalizada
                dtoGasto.put("tipoDivision", "MONTOS");
                Map<String, Object> mapaMontos = new LinkedHashMap<>();
                for (Map.Entry<Persona, Dinero> entry : g.getCuotas().entrySet()) {
                    Persona p = grupo.buscarParticipantePorNombre(entry.getKey().getNombre());
                    mapaMontos.put(p.getId(), entry.getValue().getPesos());
                }
                dtoGasto.put("montos", mapaMontos);
            }

            listaGastos.add(dtoGasto);
        }
        raiz.put("gastos", listaGastos);

        return JsonUtil.formatear(raiz);
    }

    public Grupo desdeJson(String contenidoJson) {
        Map<String, Object> raiz = JsonUtil.parsearObjeto(contenidoJson);

        String nombreGrupo = exigirTexto(raiz, "nombre", "nombre del grupo");
        List<?> rawParticipantes = exigirLista(raiz, "participantes");

        List<Persona> participantes = new ArrayList<>();
        Map<String, Persona> participantesPorId = new LinkedHashMap<>();

        for (Object item : rawParticipantes) {
            Map<String, Object> objPersona = exigirMapa(item, "participante");
            String id = exigirTexto(objPersona, "id", "id del participante");
            String nombre = exigirTexto(objPersona, "nombre", "nombre del participante");

            if (participantesPorId.containsKey(id)) {
                throw new IllegalArgumentException("Identificador de participante duplicado en el JSON: " + id);
            }
            Persona persona = new Persona(id, nombre);
            participantes.add(persona);
            participantesPorId.put(persona.getId(), persona);
        }

        Grupo grupo = new Grupo(nombreGrupo, participantes);

        Object campoGastos = raiz.get("gastos");
        if (campoGastos == null) {
            return grupo;
        }
        List<?> rawGastos = exigirLista(raiz, "gastos");
        Set<String> idsGastosVistos = new HashSet<>();

        for (Object item : rawGastos) {
            Map<String, Object> objGasto = exigirMapa(item, "gasto");
            String idGasto = exigirTexto(objGasto, "id", "id del gasto");
            if (!idsGastosVistos.add(idGasto)) {
                throw new IllegalArgumentException("Identificador de gasto duplicado en el JSON: " + idGasto);
            }

            String descripcion = exigirTexto(objGasto, "descripcion", "descripción del gasto");
            long montoPesos = exigirEntero(objGasto.get("montoTotal"), "montoTotal");
            Dinero montoTotal = Dinero.positivo(montoPesos);

            String pagadorId = exigirTexto(objGasto, "pagadorId", "pagadorId");
            Persona pagador = resolverParticipante(participantesPorId, pagadorId);

            String tipoDivision = exigirTexto(objGasto, "tipoDivision", "tipoDivision").toUpperCase();
            EstrategiaDivision estrategia = construirEstrategia(tipoDivision, objGasto, participantesPorId);

            Gasto gasto = new Gasto(idGasto, descripcion, montoTotal, pagador, estrategia);
            grupo.registrarGasto(gasto);
        }

        return grupo;
    }

    private EstrategiaDivision construirEstrategia(
            String tipoDivision,
            Map<String, Object> objGasto,
            Map<String, Persona> participantesPorId
    ) {
        return switch (tipoDivision) {
            case "EQUITATIVA" -> {
                List<?> rawIds = exigirLista(objGasto, "seleccionadosIds");
                List<Persona> seleccionados = new ArrayList<>();
                for (Object rawId : rawIds) {
                    if (!(rawId instanceof String idStr)) {
                        throw new IllegalArgumentException("Cada elemento de 'seleccionadosIds' debe ser un texto.");
                    }
                    seleccionados.add(resolverParticipante(participantesPorId, idStr));
                }
                yield new DivisionEquitativa(seleccionados);
            }
            case "PORCENTAJES" -> {
                Map<String, Object> rawPct = exigirMapa(objGasto.get("porcentajes"), "porcentajes");
                Map<Persona, Integer> porcentajes = new LinkedHashMap<>();
                for (Map.Entry<String, Object> entry : rawPct.entrySet()) {
                    Persona p = resolverParticipante(participantesPorId, entry.getKey());
                    long val = exigirEntero(entry.getValue(), "porcentaje de " + p.getNombre());
                    if (val < Integer.MIN_VALUE || val > Integer.MAX_VALUE) {
                        throw new IllegalArgumentException("Porcentaje fuera de rango para " + p.getNombre());
                    }
                    porcentajes.put(p, (int) val);
                }
                yield new DivisionPorcentajes(porcentajes);
            }
            case "MONTOS" -> {
                Map<String, Object> rawMontos = exigirMapa(objGasto.get("montos"), "montos");
                Map<Persona, Dinero> montos = new LinkedHashMap<>();
                for (Map.Entry<String, Object> entry : rawMontos.entrySet()) {
                    Persona p = resolverParticipante(participantesPorId, entry.getKey());
                    long val = exigirEntero(entry.getValue(), "monto fijo de " + p.getNombre());
                    montos.put(p, Dinero.noNegativo(val));
                }
                yield new DivisionMontosFijos(montos);
            }
            default -> throw new IllegalArgumentException("Tipo de división desconocido en JSON: " + tipoDivision);
        };
    }

    private Persona resolverParticipante(Map<String, Persona> participantesPorId, String id) {
        Persona p = participantesPorId.get(id);
        if (p == null) {
            throw new IllegalArgumentException("El participante con id '" + id + "' no pertenece al grupo del archivo JSON.");
        }
        return p;
    }

    private String exigirTexto(Map<String, Object> mapa, String clave, String descripcionCampo) {
        Object val = mapa.get(clave);
        if (!(val instanceof String texto) || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("Falta o es inválido el campo '" + descripcionCampo + "' en el JSON.");
        }
        return texto;
    }

    private List<?> exigirLista(Map<String, Object> mapa, String clave) {
        Object val = mapa.get(clave);
        if (!(val instanceof List<?> lista)) {
            throw new IllegalArgumentException("El campo '" + clave + "' debe ser una lista JSON [...].");
        }
        return lista;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> exigirMapa(Object valor, String nombreCampo) {
        if (!(valor instanceof Map<?, ?> mapa)) {
            throw new IllegalArgumentException("El elemento '" + nombreCampo + "' debe ser un objeto JSON {...}.");
        }
        return (Map<String, Object>) mapa;
    }

    private long exigirEntero(Object valor, String nombreCampo) {
        if (!(valor instanceof Long numeroEntero)) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' debe ser un número entero (sin decimales).");
        }
        return numeroEntero;
    }
}
