package guiadaservas.util;

import java.text.Normalizer;

// Ajuda com texto usada pelos DAOs: tira acento e maiúscula pra "colica" achar "Cólica".
public class Texto {

    // Não precisa criar objeto, é só chamar Texto.normalizar(...)
    private Texto() {
    }

    public static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return semAcento.trim().toLowerCase();
    }
}
