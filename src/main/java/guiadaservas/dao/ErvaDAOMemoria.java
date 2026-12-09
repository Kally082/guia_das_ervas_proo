package guiadaservas.dao;

import guiadaservas.util.Texto;
import guiadaservas.vo.Erva;
import guiadaservas.vo.Sintoma;
import java.util.ArrayList;
import java.util.List;

// Versão do ErvaDAO que guarda as ervas em memória (numa lista), sem banco.
// Serve para rodar o sistema sem o MySQL e para testar as regras da BO de forma isolada.
public class ErvaDAOMemoria implements ErvaDAO {

    private List<Erva> ervas = new ArrayList<>();
    private int proximoId = 1;

    @Override
    public Erva inserir(Erva erva) {
        erva.definirId(proximoId);
        proximoId++;
        ervas.add(erva);
        return erva;
    }

    @Override
    public Erva buscarPorId(int id) {
        for (Erva erva : ervas) {
            if (erva.obterId() == id) {
                return erva;
            }
        }
        return null;
    }

    @Override
    public List<Erva> listarTodas() {
        return new ArrayList<>(ervas);
    }

    @Override
    public boolean atualizar(Erva ervaAtualizada) {
        for (int i = 0; i < ervas.size(); i++) {
            if (ervas.get(i).obterId() == ervaAtualizada.obterId()) {
                ervas.set(i, ervaAtualizada);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean excluir(int id) {
        return ervas.removeIf(erva -> erva.obterId() == id);
    }

    @Override
    public List<Erva> buscarPorNome(String termo) {
        String busca = Texto.normalizar(termo);
        List<Erva> resultado = new ArrayList<>();
        for (Erva erva : ervas) {
            boolean achouNomePopular = Texto.normalizar(erva.obterNomePopular()).contains(busca);
            boolean achouNomeCientifico = Texto.normalizar(erva.obterNomeCientifico()).contains(busca);
            if (achouNomePopular || achouNomeCientifico) {
                resultado.add(erva);
            }
        }
        return resultado;
    }

    @Override
    public List<Erva> buscarPorSintoma(String termo) {
        String busca = Texto.normalizar(termo);
        List<Erva> resultado = new ArrayList<>();
        for (Erva erva : ervas) {
            for (Sintoma sintoma : erva.obterSintomas()) {
                if (Texto.normalizar(sintoma.obterNome()).contains(busca)) {
                    resultado.add(erva);
                    break;
                }
            }
        }
        return resultado;
    }

    // O idIgnorado serve para a edição: a erva não conta como duplicada dela mesma.
    @Override
    public boolean existeNomeCientifico(String nomeCientifico, int idIgnorado) {
        String procurado = Texto.normalizar(nomeCientifico);
        for (Erva erva : ervas) {
            boolean ehOutraErva = erva.obterId() != idIgnorado;
            if (ehOutraErva && Texto.normalizar(erva.obterNomeCientifico()).equals(procurado)) {
                return true;
            }
        }
        return false;
    }
}
