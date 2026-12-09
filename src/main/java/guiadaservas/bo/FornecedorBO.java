package guiadaservas.bo;

import guiadaservas.dao.ErvaDAO;
import guiadaservas.dao.FornecedorDAO;
import guiadaservas.excecao.ErvaNaoEncontradaException;
import guiadaservas.excecao.FornecedorInvalidoException;
import guiadaservas.excecao.FornecedorNaoEncontradoException;
import guiadaservas.excecao.GuiaDasErvasException;
import guiadaservas.vo.Erva;
import guiadaservas.vo.Fornecedor;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

// Regras dos fornecedores: precisa de nome e de um jeito de contato (telefone ou site),
// o site tem que ser um endereço válido e o nome não pode se repetir.
public class FornecedorBO {

    private FornecedorDAO fornecedorDAO;
    private ErvaDAO ervaDAO;

    public FornecedorBO(FornecedorDAO fornecedorDAO, ErvaDAO ervaDAO) {
        this.fornecedorDAO = fornecedorDAO;
        this.ervaDAO = ervaDAO;
    }

    public Fornecedor cadastrar(Fornecedor fornecedor) throws GuiaDasErvasException {
        validar(fornecedor, 0);
        return fornecedorDAO.inserir(fornecedor);
    }

    public Fornecedor buscarPorId(int id) throws FornecedorNaoEncontradoException {
        Fornecedor fornecedor = fornecedorDAO.buscarPorId(id);
        if (fornecedor == null) {
            throw new FornecedorNaoEncontradoException(id);
        }
        return fornecedor;
    }

    public List<Fornecedor> listarTodos() {
        return fornecedorDAO.listarTodos();
    }

    // O fornecedor novo precisa vir com o mesmo id do que está sendo editado.
    // As ervas ligadas ao fornecedor antigo passam a apontar para o novo.
    public void atualizar(Fornecedor fornecedorNovo) throws GuiaDasErvasException {
        Fornecedor fornecedorAntigo = buscarPorId(fornecedorNovo.obterId());
        validar(fornecedorNovo, fornecedorNovo.obterId());
        fornecedorDAO.atualizar(fornecedorNovo);

        for (Erva erva : ervaDAO.listarTodas()) {
            if (erva.obterFornecedores().contains(fornecedorAntigo)) {
                erva.substituirFornecedor(fornecedorAntigo, fornecedorNovo);
            }
        }
    }

    // Ao excluir, o fornecedor sai também da lista das ervas que ele atendia.
    public void excluir(int id) throws FornecedorNaoEncontradoException {
        Fornecedor fornecedor = buscarPorId(id);
        for (Erva erva : ervaDAO.listarTodas()) {
            erva.removerFornecedor(fornecedor);
        }
        fornecedorDAO.excluir(id);
    }

    // Liga um fornecedor já cadastrado a uma erva já cadastrada.
    public void relacionarComErva(int idFornecedor, int idErva) throws GuiaDasErvasException {
        Fornecedor fornecedor = buscarPorId(idFornecedor);
        Erva erva = ervaDAO.buscarPorId(idErva);
        if (erva == null) {
            throw new ErvaNaoEncontradaException("Não existe erva com o id " + idErva + ".");
        }
        erva.adicionarFornecedor(fornecedor);
        ervaDAO.atualizar(erva);
    }

    // O idIgnorado é 0 no cadastro e o id do próprio fornecedor na edição.
    private void validar(Fornecedor fornecedor, int idIgnorado) throws FornecedorInvalidoException {
        if (estaVazio(fornecedor.obterNome())) {
            throw new FornecedorInvalidoException("informe o nome.");
        }

        boolean semTelefone = estaVazio(fornecedor.obterTelefone());
        boolean semSite = estaVazio(fornecedor.obterSite());
        if (semTelefone && semSite) {
            throw new FornecedorInvalidoException("informe ao menos um contato (telefone ou site).");
        }
        if (!semSite && !siteEhValido(fornecedor.obterSite())) {
            throw new FornecedorInvalidoException("o site precisa começar com http:// ou https://.");
        }

        if (fornecedorDAO.existeNome(fornecedor.obterNome(), idIgnorado)) {
            throw new FornecedorInvalidoException("já existe um fornecedor com esse nome.");
        }
    }

    private boolean siteEhValido(String site) {
        try {
            URI endereco = new URI(site.trim());
            String esquema = endereco.getScheme();
            boolean esquemaCerto = "http".equalsIgnoreCase(esquema) || "https".equalsIgnoreCase(esquema);
            return esquemaCerto && endereco.getHost() != null;
        } catch (URISyntaxException e) {
            return false;
        }
    }

    private boolean estaVazio(String texto) {
        return texto == null || texto.isBlank();
    }
}
