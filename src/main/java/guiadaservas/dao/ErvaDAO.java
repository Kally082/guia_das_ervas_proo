package guiadaservas.dao;

import guiadaservas.vo.Erva;
import guiadaservas.vo.Sintoma;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

// Guarda as ervas. Por enquanto tudo fica em memória (numa lista), sem banco.
// Quando o MySQL entrar, só este arquivo muda: os métodos continuam os mesmos, mas com JDBC.
public class ErvaDAO {

    private List<Erva> ervas = new ArrayList<>();
    private int proximoId = 1;

    public Erva inserir(Erva erva) {
        erva.definirId(proximoId);
        proximoId++;
        ervas.add(erva);
        return erva;
    }

    public Erva buscarPorId(int id) {
        for (Erva erva : ervas) {
            if (erva.obterId() == id) {
                return erva;
            }
        }
        return null;
    }

    public List<Erva> listarTodas() {
        return new ArrayList<>(ervas);
    }

    public boolean atualizar(Erva ervaAtualizada) {
        for (int i = 0; i < ervas.size(); i++) {
            if (ervas.get(i).obterId() == ervaAtualizada.obterId()) {
                ervas.set(i, ervaAtualizada);
                return true;
            }
        }
        return false;
    }

    public boolean excluir(int id) {
        return ervas.removeIf(erva -> erva.obterId() == id);
    }

    public List<Erva> buscarPorNome(String termo) {
        String busca = normalizar(termo);
        List<Erva> resultado = new ArrayList<>();
        for (Erva erva : ervas) {
            boolean achouNomePopular = normalizar(erva.obterNomePopular()).contains(busca);
            boolean achouNomeCientifico = normalizar(erva.obterNomeCientifico()).contains(busca);
            if (achouNomePopular || achouNomeCientifico) {
                resultado.add(erva);
            }
        }
        return resultado;
    }

    public List<Erva> buscarPorSintoma(String termo) {
        String busca = normalizar(termo);
        List<Erva> resultado = new ArrayList<>();
        for (Erva erva : ervas) {
            for (Sintoma sintoma : erva.obterSintomas()) {
                if (normalizar(sintoma.obterNome()).contains(busca)) {
                    resultado.add(erva);
                    break;
                }
            }
        }
        return resultado;
    }

    // O idIgnorado serve para a edição: a erva não conta como duplicada dela mesma.
    public boolean existeNomeCientifico(String nomeCientifico, int idIgnorado) {
        String procurado = normalizar(nomeCientifico);
        for (Erva erva : ervas) {
            boolean ehOutraErva = erva.obterId() != idIgnorado;
            if (ehOutraErva && normalizar(erva.obterNomeCientifico()).equals(procurado)) {
                return true;
            }
        }
        return false;
    }

    // Tira acento e maiúscula pra "colica" achar "Cólica".
    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return semAcento.trim().toLowerCase();
    }
}
