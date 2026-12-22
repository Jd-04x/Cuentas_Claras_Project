package view;

import java.nio.file.Path;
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

    default Path seleccionarArchivoGuardar(String nombreSugerido) {
        return null;
    }

    default Path seleccionarArchivoAbrir() {
        return null;
    }

    default void registrarAccionGuardar(Runnable accion) {}

    default void registrarAccionCargar(Runnable accion) {}
}
