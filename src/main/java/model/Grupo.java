package model;


import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class Grupo {
    private final String nombre;
    private final List<Persona> participantes;
    private final List<Gasto> gastos = new ArrayList<>();


    public Grupo(String nombre, List<Persona> participantes) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del grupo no puede estar vacío.");
        }
        if (participantes == null || participantes.size() < 2) {
            throw new IllegalArgumentException("El grupo debe tener al menos 2 participantes.");
        }

        Set<Persona> unicos = new LinkedHashSet<>();
        for (Persona persona : participantes) {
            if (persona == null) {
                throw new IllegalArgumentException("No se permiten participantes nulos.");
            }
            if (!unicos.add(persona)) {
                throw new IllegalArgumentException("Participante duplicado en el grupo: " + persona.getNombre());
            }
        }

        this.nombre = nombre.trim().replaceAll("\\s+", " ");
        this.participantes = List.copyOf(unicos);
    }

    public static Grupo crearDesdeNombres(String nombreGrupo, List<String> nombresParticipantes) {
        if (nombresParticipantes == null) {
            throw new IllegalArgumentException("La lista de participantes no puede ser nula.");
        }
        List<Persona> personas = new ArrayList<>();
        for (String nombre : nombresParticipantes) {
            personas.add(new Persona(nombre));
        }
        return new Grupo(nombreGrupo, personas);
    }

    public void registrarGasto(Gasto gasto) {
        validarGastoEnGrupo(gasto);
        this.gastos.add(gasto);
    }

    public void editarGasto(String idGasto, Gasto nuevoGasto) {
        if (idGasto == null || idGasto.trim().isEmpty()) {
            throw new IllegalArgumentException("El identificador del gasto no puede estar vacío.");
        }
        validarGastoEnGrupo(nuevoGasto);

        String idBuscado = idGasto.trim();
        for (int i = 0; i < gastos.size(); i++) {
            if (gastos.get(i).getId().equals(idBuscado)) {
                Gasto actualizado = new Gasto(
                        idBuscado,
                        nuevoGasto.getDescripcion(),
                        nuevoGasto.getMontoTotal(),
                        nuevoGasto.getPagador(),
                        nuevoGasto.getEstrategia()
                );
                gastos.set(i, actualizado);
                return;
            }
        }
        throw new IllegalArgumentException("No existe un gasto con el identificador: " + idGasto);
    }

    public void eliminarGasto(String idGasto) {
        if (idGasto == null || idGasto.trim().isEmpty()) {
            throw new IllegalArgumentException("El identificador del gasto no puede estar vacío.");
        }
        String idBuscado = idGasto.trim();
        boolean eliminado = gastos.removeIf(g -> g.getId().equals(idBuscado));
        if (!eliminado) {
            throw new IllegalArgumentException("No existe un gasto con el identificador: " + idGasto);
        }
    }

    public Gasto buscarGastoPorId(String idGasto) {
        if (idGasto == null || idGasto.trim().isEmpty()) {
            throw new IllegalArgumentException("El identificador del gasto no puede estar vacío.");
        }
        String idBuscado = idGasto.trim();
        for (Gasto gasto : gastos) {
            if (gasto.getId().equals(idBuscado)) {
                return gasto;
            }
        }
        throw new IllegalArgumentException("No existe un gasto con el identificador: " + idGasto);
    }

    private void validarGastoEnGrupo(Gasto gasto) {
        if (gasto == null) {
            throw new IllegalArgumentException("El gasto no puede ser nulo.");
        }
        if (!contieneParticipante(gasto.getPagador())) {
            throw new IllegalArgumentException("El pagador no pertenece al grupo: " + gasto.getPagador().getNombre());
        }
        for (Persona participante : gasto.getCuotas().keySet()) {
            if (!contieneParticipante(participante)) {
                throw new IllegalArgumentException("El participante no pertenece al grupo: " + participante.getNombre());
            }
        }
    }

    public Persona buscarParticipantePorNombre(String nombre) {
        String clave = Persona.normalizarClave(nombre);
        if (!clave.isEmpty()) {
            for (Persona participante : participantes) {
                if (Persona.normalizarClave(participante.getNombre()).equals(clave)) {
                    return participante;
                }
            }
        }
        throw new IllegalArgumentException("El participante no pertenece al grupo: " + nombre);
    }

    public List<Gasto> getGastos() {
        return Collections.unmodifiableList(gastos);
    }

    public String getNombre() {
        return nombre;
    }

    public List<Persona> getParticipantes() {
        return Collections.unmodifiableList(participantes);
    }

    public boolean contieneParticipante(Persona persona) {
        return persona != null && participantes.contains(persona);
    }
}