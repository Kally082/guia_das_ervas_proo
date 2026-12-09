package guiadaservas.dao;

import guiadaservas.util.Texto;
import guiadaservas.vo.Sintoma;
import java.util.ArrayList;
import java.util.List;

// Versão do SintomaDAO que guarda os sintomas em memória, sem banco.
// Serve para rodar o sistema sem o MySQL e para testar as regras da BO de forma isolada.
public class SintomaDAOMemoria implements SintomaDAO {

    private List<Sintoma> sintomas = new ArrayList<>();
    private int proximoId = 1;

    @Override
    public Sintoma inserir(Sintoma sintoma) {
        sintoma.definirId(proximoId);
        proximoId++;
        sintomas.add(sintoma);
        return sintoma;
    }

    @Override
    public Sintoma buscarPorId(int id) {
        for (Sintoma sintoma : sintomas) {
            if (sintoma.obterId() == id) {
                return sintoma;
            }
        }
        return null;
    }

    @Override
    public List<Sintoma> listarTodos() {
        return new ArrayList<>(sintomas);
    }

    @Override
    public boolean atualizar(Sintoma sintomaAtualizado) {
        for (int i = 0; i < sintomas.size(); i++) {
            if (sintomas.get(i).obterId() == sintomaAtualizado.obterId()) {
                sintomas.set(i, sintomaAtualizado);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean excluir(int id) {
        return sintomas.removeIf(sintoma -> sintoma.obterId() == id);
    }

    // O idIgnorado serve para a edição: o sintoma não conta como repetido dele mesmo.
    @Override
    public boolean existeNome(String nome, int idIgnorado) {
        String procurado = Texto.normalizar(nome);
        for (Sintoma sintoma : sintomas) {
            boolean ehOutroSintoma = sintoma.obterId() != idIgnorado;
            if (ehOutroSintoma && Texto.normalizar(sintoma.obterNome()).equals(procurado)) {
                return true;
            }
        }
        return false;
    }
}
