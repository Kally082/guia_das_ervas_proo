package guiadaservas.bo;

import guiadaservas.dao.ErvaDAO;
import guiadaservas.dao.SintomaDAO;
import guiadaservas.excecao.CampoObrigatorioException;
import guiadaservas.excecao.ErvaNaoEncontradaException;
import guiadaservas.excecao.GuiaDasErvasException;
import guiadaservas.excecao.SintomaDuplicadoException;
import guiadaservas.excecao.SintomaEmUsoException;
import guiadaservas.excecao.SintomaNaoEncontradoException;
import guiadaservas.vo.Erva;
import guiadaservas.vo.Sintoma;
import java.util.List;

// Regras dos sintomas: nome obrigatório e sem repetição, e nada de apagar um sintoma
// que ainda está sendo usado por alguma erva (toda erva precisa de ao menos um).
public class SintomaBO {

    private SintomaDAO sintomaDAO;
    private ErvaDAO ervaDAO;

    public SintomaBO(SintomaDAO sintomaDAO, ErvaDAO ervaDAO) {
        this.sintomaDAO = sintomaDAO;
        this.ervaDAO = ervaDAO;
    }

    public Sintoma cadastrar(Sintoma sintoma) throws GuiaDasErvasException {
        validar(sintoma, 0);
        return sintomaDAO.inserir(sintoma);
    }

    public Sintoma buscarPorId(int id) throws SintomaNaoEncontradoException {
        Sintoma sintoma = sintomaDAO.buscarPorId(id);
        if (sintoma == null) {
            throw new SintomaNaoEncontradoException(id);
        }
        return sintoma;
    }

    public List<Sintoma> listarTodos() {
        return sintomaDAO.listarTodos();
    }

    // O sintoma novo precisa vir com o mesmo id do que está sendo editado.
    // As ervas que usavam o sintoma antigo passam a usar o novo.
    public void atualizar(Sintoma sintomaNovo) throws GuiaDasErvasException {
        Sintoma sintomaAntigo = buscarPorId(sintomaNovo.obterId());
        validar(sintomaNovo, sintomaNovo.obterId());
        sintomaDAO.atualizar(sintomaNovo);

        for (Erva erva : ervaDAO.listarTodas()) {
            if (erva.obterSintomas().contains(sintomaAntigo)) {
                erva.substituirSintoma(sintomaAntigo, sintomaNovo);
            }
        }
    }

    public void excluir(int id) throws GuiaDasErvasException {
        Sintoma sintoma = buscarPorId(id);

        int ervasUsando = 0;
        for (Erva erva : ervaDAO.listarTodas()) {
            if (erva.obterSintomas().contains(sintoma)) {
                ervasUsando++;
            }
        }
        if (ervasUsando > 0) {
            throw new SintomaEmUsoException(sintoma.obterNome(), ervasUsando);
        }

        sintomaDAO.excluir(id);
    }

    // Liga um sintoma já cadastrado a uma erva já cadastrada.
    public void relacionarComErva(int idSintoma, int idErva) throws GuiaDasErvasException {
        Sintoma sintoma = buscarPorId(idSintoma);
        Erva erva = ervaDAO.buscarPorId(idErva);
        if (erva == null) {
            throw new ErvaNaoEncontradaException("Não existe erva com o id " + idErva + ".");
        }
        erva.adicionarSintoma(sintoma);
        ervaDAO.atualizar(erva);
    }

    // O idIgnorado é 0 no cadastro e o id do próprio sintoma na edição.
    private void validar(Sintoma sintoma, int idIgnorado) throws GuiaDasErvasException {
        String nome = sintoma.obterNome();
        if (nome == null || nome.isBlank()) {
            throw new CampoObrigatorioException("nome do sintoma");
        }
        if (sintomaDAO.existeNome(nome, idIgnorado)) {
            throw new SintomaDuplicadoException(nome);
        }
    }
}
