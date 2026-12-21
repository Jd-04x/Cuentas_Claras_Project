package model;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public class Persona {
    private final String id;
    private final String nombre;

    public Persona(String nombre) {
        String limpio = normalizarNombre(nombre);
        if (limpio.isEmpty()) {
            throw new IllegalArgumentException("El nombre del participante no puede estar vacío.");
        }
        this.id = UUID.randomUUID().toString();
        this.nombre = limpio;
    }

    public Persona(String id, String nombre) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El identificador de la persona no puede estar vacío.");
        }
        String limpio = normalizarNombre(nombre);
        if (limpio.isEmpty()) {
            throw new IllegalArgumentException("El nombre del participante no puede estar vacío.");
        }
        this.id = id.trim();
        this.nombre = limpio;
    }

    public static String normalizarNombre(String nombre) {
        if (nombre == null) {
            return "";
        }
        return nombre.trim().replaceAll("\\s+", " ");
    }

    public static String normalizarClave(String nombre) {
        return normalizarNombre(nombre).toLowerCase(Locale.ROOT);
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    private String nombreNormalizado() {
        return normalizarClave(nombre);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Persona persona)) return false;
        return Objects.equals(nombreNormalizado(), persona.nombreNormalizado());
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombreNormalizado());
    }

    @Override
    public String toString() {
        return nombre;
    }
}
