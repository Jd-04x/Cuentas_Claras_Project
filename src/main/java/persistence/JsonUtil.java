package persistence;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class JsonUtil {

    private JsonUtil() {}

    public static String formatear(Object valor) {
        StringBuilder sb = new StringBuilder();
        escribirValor(sb, valor, 0);
        sb.append('\n');
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private static void escribirValor(StringBuilder sb, Object valor, int nivel) {
        if (valor == null) {
            sb.append("null");
        } else if (valor instanceof String texto) {
            escribirCadena(sb, texto);
        } else if (valor instanceof Number || valor instanceof Boolean) {
            sb.append(valor);
        } else if (valor instanceof Map<?, ?> mapaRaw) {
            Map<String, Object> mapa = (Map<String, Object>) mapaRaw;
            if (mapa.isEmpty()) {
                sb.append("{}");
                return;
            }
            sb.append("{\n");
            Iterator<Map.Entry<String, Object>> it = mapa.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<String, Object> entry = it.next();
                indentar(sb, nivel + 1);
                escribirCadena(sb, entry.getKey());
                sb.append(": ");
                escribirValor(sb, entry.getValue(), nivel + 1);
                if (it.hasNext()) {
                    sb.append(',');
                }
                sb.append('\n');
            }
            indentar(sb, nivel);
            sb.append('}');
        } else if (valor instanceof List<?> lista) {
            if (lista.isEmpty()) {
                sb.append("[]");
                return;
            }
            sb.append("[\n");
            for (int i = 0; i < lista.size(); i++) {
                indentar(sb, nivel + 1);
                escribirValor(sb, lista.get(i), nivel + 1);
                if (i < lista.size() - 1) {
                    sb.append(',');
                }
                sb.append('\n');
            }
            indentar(sb, nivel);
            sb.append(']');
        } else {
            throw new IllegalArgumentException("Tipo no soportado para serialización JSON: " + valor.getClass());
        }
    }

    private static void indentar(StringBuilder sb, int nivel) {
        sb.append("  ".repeat(Math.max(0, nivel)));
    }

    private static void escribirCadena(StringBuilder sb, String texto) {
        sb.append('"');
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
    }

    public static Map<String, Object> parsearObjeto(String json) {
        if (json == null || json.trim().isEmpty()) {
            throw new IllegalArgumentException("El contenido JSON está vacío.");
        }
        Lector reader = new Lector(json);
        Object raiz = reader.leerValor();
        reader.saltarEspacios();
        if (!reader.fin()) {
            throw new IllegalArgumentException("Contenido inesperado al final del archivo JSON en posición " + reader.pos);
        }
        if (!(raiz instanceof Map<?, ?>)) {
            throw new IllegalArgumentException("La raíz del archivo JSON debe ser un objeto {...}.");
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> resultado = (Map<String, Object>) raiz;
        return resultado;
    }

    private static final class Lector {
        private final String s;
        private int pos;

        private Lector(String s) {
            // Ignorar BOM UTF-8 si existe
            if (!s.isEmpty() && s.charAt(0) == '\uFEFF') {
                this.s = s.substring(1);
            } else {
                this.s = s;
            }
            this.pos = 0;
        }

        private boolean fin() {
            return pos >= s.length();
        }

        private void saltarEspacios() {
            while (!fin()) {
                char c = s.charAt(pos);
                if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                    pos++;
                } else {
                    break;
                }
            }
        }

        private char actual() {
            if (fin()) {
                throw new IllegalArgumentException("Fin inesperado del archivo JSON.");
            }
            return s.charAt(pos);
        }

        private Object leerValor() {
            saltarEspacios();
            char c = actual();
            return switch (c) {
                case '{' -> leerObjeto();
                case '[' -> leerArreglo();
                case '"' -> leerCadena();
                case 't', 'f' -> leerBooleano();
                case 'n' -> leerNulo();
                default -> {
                    if (c == '-' || (c >= '0' && c <= '9')) {
                        yield leerNumero();
                    }
                    throw new IllegalArgumentException("Carácter inesperado '" + c + "' en posición " + pos);
                }
            };
        }

        private Map<String, Object> leerObjeto() {
            esperar('{');
            Map<String, Object> mapa = new LinkedHashMap<>();
            saltarEspacios();
            if (actual() == '}') {
                pos++;
                return mapa;
            }
            while (true) {
                saltarEspacios();
                if (actual() != '"') {
                    throw new IllegalArgumentException("Se esperaba una clave entre comillas en posición " + pos);
                }
                String clave = leerCadena();
                saltarEspacios();
                esperar(':');
                Object valor = leerValor();
                mapa.put(clave, valor);
                saltarEspacios();
                char sep = actual();
                if (sep == '}') {
                    pos++;
                    break;
                }
                if (sep != ',') {
                    throw new IllegalArgumentException("Se esperaba ',' o '}' en posición " + pos);
                }
                pos++;
            }
            return mapa;
        }

        private List<Object> leerArreglo() {
            esperar('[');
            List<Object> lista = new ArrayList<>();
            saltarEspacios();
            if (actual() == ']') {
                pos++;
                return lista;
            }
            while (true) {
                lista.add(leerValor());
                saltarEspacios();
                char sep = actual();
                if (sep == ']') {
                    pos++;
                    break;
                }
                if (sep != ',') {
                    throw new IllegalArgumentException("Se esperaba ',' o ']' en posición " + pos);
                }
                pos++;
            }
            return lista;
        }

        private String leerCadena() {
            esperar('"');
            StringBuilder sb = new StringBuilder();
            while (!fin()) {
                char c = s.charAt(pos++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c == '\\') {
                    if (fin()) {
                        throw new IllegalArgumentException("Secuencia de escape incompleta al final del JSON.");
                    }
                    char esc = s.charAt(pos++);
                    switch (esc) {
                        case '"' -> sb.append('"');
                        case '\\' -> sb.append('\\');
                        case '/' -> sb.append('/');
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        case 'u' -> {
                            if (pos + 4 > s.length()) {
                                throw new IllegalArgumentException("Escape unicode \\uXXXX incompleto en posición " + pos);
                            }
                            String hex = s.substring(pos, pos + 4);
                            try {
                                sb.append((char) Integer.parseInt(hex, 16));
                            } catch (NumberFormatException e) {
                                throw new IllegalArgumentException("Escape unicode inválido \\u" + hex);
                            }
                            pos += 4;
                        }
                        default -> throw new IllegalArgumentException("Escape JSON inválido '\\" + esc + "' en posición " + pos);
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new IllegalArgumentException("Cadena de texto sin cerrar en el archivo JSON.");
        }

        private Number leerNumero() {
            int inicio = pos;
            if (actual() == '-') {
                pos++;
            }
            if (fin() || !Character.isDigit(s.charAt(pos))) {
                throw new IllegalArgumentException("Número inválido en posición " + inicio);
            }
            while (!fin() && Character.isDigit(s.charAt(pos))) {
                pos++;
            }
            boolean esDecimal = false;
            if (!fin() && (s.charAt(pos) == '.' || s.charAt(pos) == 'e' || s.charAt(pos) == 'E')) {
                esDecimal = true;
                while (!fin()) {
                    char c = s.charAt(pos);
                    if (Character.isDigit(c) || c == '.' || c == 'e' || c == 'E' || c == '+' || c == '-') {
                        pos++;
                    } else {
                        break;
                    }
                }
            }
            String token = s.substring(inicio, pos);
            try {
                if (esDecimal) {
                    return Double.parseDouble(token);
                }
                return Long.parseLong(token);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Número fuera de rango o mal formado: " + token);
            }
        }

        private Boolean leerBooleano() {
            if (s.startsWith("true", pos)) {
                pos += 4;
                return Boolean.TRUE;
            }
            if (s.startsWith("false", pos)) {
                pos += 5;
                return Boolean.FALSE;
            }
            throw new IllegalArgumentException("Valor booleano inválido en posición " + pos);
        }

        private Object leerNulo() {
            if (s.startsWith("null", pos)) {
                pos += 4;
                return null;
            }
            throw new IllegalArgumentException("Token inesperado en posición " + pos);
        }

        private void esperar(char esperado) {
            char c = actual();
            if (c != esperado) {
                throw new IllegalArgumentException("Se esperaba '" + esperado + "' pero se encontró '" + c + "' en posición " + pos);
            }
            pos++;
        }
    }
}
