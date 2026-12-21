package view;

import java.util.List;

public interface Vista {
    void actualizarParticipantes(List<String> participantes);
    void mostrarError(String mensaje);
    void mostrarInfo(String mensaje);

    default boolean confirmarAccion(String mensaje) {
        return true;
    }

    default void mostrarPestanaGasto() {}

    default void mostrarPestanaHistorial() {}
}
