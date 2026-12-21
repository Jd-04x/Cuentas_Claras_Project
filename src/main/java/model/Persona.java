package model;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public class Persona {
    private final String id;
    private final String nombre;

    public Persona(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del participante no puede estar vacío.");
        }
        this.id = UUID.randomUUID().toString();
        this.nombre = nombre.trim();
    }

    public Persona(String id, String nombre) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El identificador de la persona no puede estar vacío.");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del participante no puede estar vacío.");
        }
        this.id = id.trim();
        this.nombre = nombre.trim();
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    private String nombreNormalizado() {
        return nombre.trim().toLowerCase(Locale.ROOT);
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
