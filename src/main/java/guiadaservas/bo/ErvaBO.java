package guiadaservas.bo;

import guiadaservas.dao.ErvaDAO;
import guiadaservas.estrategia.EstrategiaPesquisa;
import guiadaservas.estrategia.PesquisaPorErva;
import guiadaservas.estrategia.PesquisaPorSintoma;
import guiadaservas.excecao.CampoObrigatorioException;
import guiadaservas.excecao.ContraindicacaoObrigatoriaException;
import guiadaservas.excecao.ErvaDuplicadaException;
import guiadaservas.excecao.ErvaNaoEncontradaException;
import guiadaservas.excecao.FotoInvalidaException;
import guiadaservas.excecao.GuiaDasErvasException;
import guiadaservas.excecao.PesquisaInvalidaException;
import guiadaservas.excecao.ReferenciaCientificaObrigatoriaException;
import guiadaservas.vo.Erva;
import guiadaservas.vo.Fornecedor;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ErvaBO {

    private static final Set<String> FORMATOS_DE_FOTO = Set.of("jpg", "jpeg", "png");

    private ErvaDAO ervaDAO;
    private EstrategiaPesquisa estrategia;

    public ErvaBO(ErvaDAO ervaDAO) {
        this.ervaDAO = ervaDAO;
        this.estrategia = new PesquisaPorErva(ervaDAO);
    }

    public Erva cadastrar(Erva erva) throws GuiaDasErvasException {
        validarRegras(erva, 0);
        return ervaDAO.inserir(erva);
    }

    public void atualizar(Erva erva) throws GuiaDasErvasException {
        buscarPorId(erva.obterId());
        validarRegras(erva, erva.obterId());
        ervaDAO.atualizar(erva);
    }

    public void excluir(int id) throws ErvaNaoEncontradaException {
        boolean excluiu = ervaDAO.excluir(id);
        if (!excluiu) {
            throw new ErvaNaoEncontradaException("Não existe erva com o id " + id + ".");
        }
    }

    public Erva buscarPorId(int id) throws ErvaNaoEncontradaException {
        Erva erva = ervaDAO.buscarPorId(id);
        if (erva == null) {
            throw new ErvaNaoEncontradaException("Não existe erva com o id " + id + ".");
        }
        return erva;
    }

    public List<Erva> listarTodas() {
        return ervaDAO.listarTodas();
    }

    public void definirEstrategia(EstrategiaPesquisa estrategia) {
        this.estrategia = estrategia;
    }

    public List<Erva> pesquisar(String termo) throws GuiaDasErvasException {
        if (termo == null || termo.isBlank()) {
            throw new PesquisaInvalidaException();
        }
        List<Erva> resultado = estrategia.pesquisar(termo);
        if (resultado.isEmpty()) {
            throw new ErvaNaoEncontradaException("Nenhuma erva encontrada para \"" + termo + "\".");
        }
        return resultado;
    }

    public List<Erva> pesquisarPorErva(String termo) throws GuiaDasErvasException {
        definirEstrategia(new PesquisaPorErva(ervaDAO));
        return pesquisar(termo);
    }

    public List<Erva> pesquisarPorSintoma(String termo) throws GuiaDasErvasException {
        definirEstrategia(new PesquisaPorSintoma(ervaDAO));
        return pesquisar(termo);
    }

    public List<Fornecedor> obterFornecedores(int idErva) throws ErvaNaoEncontradaException {
        Erva erva = buscarPorId(idErva);
        return new ArrayList<>(erva.obterFornecedores());
    }

    // O idIgnorado é 0 no cadastro e o id da própria erva na edição.
    private void validarRegras(Erva erva, int idIgnorado) throws GuiaDasErvasException {
        exigirTexto(erva.obterNomePopular(), "nome popular");
        exigirTexto(erva.obterNomeCientifico(), "nome científico");
        exigirTexto(erva.obterFuncao(), "função");
        exigirTexto(erva.obterModoPreparo(), "modo de preparo");
        exigirTexto(erva.obterModoUso(), "modo de uso");

        if (estaVazio(erva.obterReferenciaCientifica())) {
            throw new ReferenciaCientificaObrigatoriaException();
        }
        if (!erva.possuiContraindicacoes()) {
            throw new ContraindicacaoObrigatoriaException();
        }
        if (erva.obterSintomas().isEmpty()) {
            throw new CampoObrigatorioException("sintomas (ao menos um)");
        }

        validarFoto(erva.obterCaminhoFoto());

        if (ervaDAO.existeNomeCientifico(erva.obterNomeCientifico(), idIgnorado)) {
            throw new ErvaDuplicadaException(erva.obterNomeCientifico());
        }
    }

    private void validarFoto(String caminho) throws FotoInvalidaException {
        if (estaVazio(caminho)) {
            throw new FotoInvalidaException("a foto é obrigatória.");
        }

        String minusculo = caminho.toLowerCase();
        int posicaoDoPonto = minusculo.lastIndexOf('.');
        String extensao = posicaoDoPonto >= 0 ? minusculo.substring(posicaoDoPonto + 1) : "";
        if (!FORMATOS_DE_FOTO.contains(extensao)) {
            throw new FotoInvalidaException("use uma imagem JPG ou PNG.");
        }

        try {
            if (!Files.exists(Path.of(caminho))) {
                throw new FotoInvalidaException("o arquivo da foto não foi encontrado.");
            }
        } catch (InvalidPathException e) {
            throw new FotoInvalidaException("o caminho do arquivo não é válido.");
        }
    }

    private void exigirTexto(String valor, String nomeDoCampo) throws CampoObrigatorioException {
        if (estaVazio(valor)) {
            throw new CampoObrigatorioException(nomeDoCampo);
        }
    }

    private boolean estaVazio(String texto) {
        return texto == null || texto.isBlank();
    }
}
