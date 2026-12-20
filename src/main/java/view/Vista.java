package view;

import java.util.List;

public interface Vista {
    void actualizarParticipantes(List<String> participantes);
    void mostrarError(String mensaje);
    void mostrarInfo(String mensaje);
}