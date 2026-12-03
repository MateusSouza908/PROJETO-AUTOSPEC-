package autospec.util;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Utilitario minimo de JSON, so para o que o sistema precisa (sem biblioteca externa).
public final class Json {

    private static final Pattern CAMPO = Pattern.compile(
            "\"(\\w+)\"\\s*:\\s*(?:\"((?:[^\"\\\\]|\\\\.)*)\"|(-?[0-9.]+)|null)");

    private Json() {
    }

    // Transforma um texto Java em texto JSON (com aspas e caracteres escapados).
    public static String texto(String valor) {
        if (valor == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder("\"");
        for (char c : valor.toCharArray()) {
            switch (c) {
                case '"':  sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.append('"').toString();
    }

    // Le um objeto JSON simples ({"campo":"texto","outro":12}) e devolve campo -> valor.
    public static Map<String, String> lerObjeto(String json) {
        Map<String, String> campos = new HashMap<>();
        Matcher m = CAMPO.matcher(json == null ? "" : json);
        while (m.find()) {
            String valor;
            if (m.group(2) != null) {
                valor = desfazerEscape(m.group(2));
            } else if (m.group(3) != null) {
                valor = m.group(3);
            } else {
                valor = "";
            }
            campos.put(m.group(1), valor);
        }
        return campos;
    }

    private static String desfazerEscape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char n = s.charAt(++i);
                switch (n) {
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case 'u':
                        if (i + 4 < s.length()) {
                            sb.append((char) Integer.parseInt(s.substring(i + 1, i + 5), 16));
                            i += 4;
                        }
                        break;
                    default: sb.append(n);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
