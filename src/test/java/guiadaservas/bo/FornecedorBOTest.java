package guiadaservas.bo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import guiadaservas.dao.ErvaDAO;
import guiadaservas.dao.ErvaDAOMemoria;
import guiadaservas.dao.FornecedorDAOMemoria;
import guiadaservas.excecao.FornecedorInvalidoException;
import guiadaservas.excecao.FornecedorNaoEncontradoException;
import guiadaservas.excecao.GuiaDasErvasException;
import guiadaservas.vo.Erva;
import guiadaservas.vo.Fornecedor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Testa as regras da FornecedorBO sem banco: os DAOs em memória já resolvem.
class FornecedorBOTest {

    private ErvaDAO ervaDAO;
    private FornecedorBO fornecedorBO;

    @BeforeEach
    void prepararCenario() {
        ervaDAO = new ErvaDAOMemoria();
        fornecedorBO = new FornecedorBO(new FornecedorDAOMemoria(), ervaDAO);
    }

    @Test
    void cadastraFornecedorValidoEGeraId() throws GuiaDasErvasException {
        Fornecedor fornecedor = fornecedorBO.cadastrar(criarFornecedor("Casa das Ervas"));

        assertEquals(1, fornecedor.obterId());
        assertEquals(1, fornecedorBO.listarTodos().size());
    }

    @Test
    void naoCadastraFornecedorSemNome() {
        Fornecedor semNome = new Fornecedor("  ", "(00) 00000-0000", "https://exemplo.com.br", "Cidade");

        assertThrows(FornecedorInvalidoException.class, () -> fornecedorBO.cadastrar(semNome));
    }

    @Test
    void naoCadastraFornecedorSemNenhumContato() {
        Fornecedor semContato = new Fornecedor("Casa das Ervas", "", "", "Cidade");

        assertThrows(FornecedorInvalidoException.class, () -> fornecedorBO.cadastrar(semContato));
    }

    @Test
    void naoCadastraSiteSemHttp() {
        Fornecedor siteErrado = new Fornecedor("Casa das Ervas", "", "exemplo.com.br", "Cidade");

        assertThrows(FornecedorInvalidoException.class, () -> fornecedorBO.cadastrar(siteErrado));
    }

    @Test
    void aceitaFornecedorSoComTelefone() throws GuiaDasErvasException {
        Fornecedor soTelefone = new Fornecedor("Casa das Ervas", "(00) 00000-0000", "", "Cidade");

        assertEquals(1, fornecedorBO.cadastrar(soTelefone).obterId());
    }

    @Test
    void naoCadastraNomeRepetido() throws GuiaDasErvasException {
        fornecedorBO.cadastrar(criarFornecedor("Casa das Ervas"));

        assertThrows(FornecedorInvalidoException.class,
                () -> fornecedorBO.cadastrar(criarFornecedor("casa das ervas")));
    }

    @Test
    void atualizaFornecedorETambemAsErvasLigadasAEle() throws GuiaDasErvasException {
        Fornecedor casa = fornecedorBO.cadastrar(criarFornecedor("Casa das Ervas"));
        Erva erva = criarErvaComFornecedor(casa);

        Fornecedor casaEditada = new Fornecedor("Casa das Ervas Naturais", "(11) 11111-1111",
                "https://novo.com.br", "Outra Cidade");
        casaEditada.definirId(casa.obterId());
        fornecedorBO.atualizar(casaEditada);

        assertEquals("Casa das Ervas Naturais",
                erva.obterFornecedores().iterator().next().obterNome());
    }

    @Test
    void excluirFornecedorTiraEleDasErvas() throws GuiaDasErvasException {
        Fornecedor casa = fornecedorBO.cadastrar(criarFornecedor("Casa das Ervas"));
        Erva erva = criarErvaComFornecedor(casa);

        fornecedorBO.excluir(casa.obterId());

        assertTrue(erva.obterFornecedores().isEmpty());
        assertThrows(FornecedorNaoEncontradoException.class,
                () -> fornecedorBO.buscarPorId(casa.obterId()));
    }

    @Test
    void relacionaFornecedorComErva() throws GuiaDasErvasException {
        Fornecedor casa = fornecedorBO.cadastrar(criarFornecedor("Casa das Ervas"));
        Erva erva = ervaDAO.inserir(new Erva("Camomila", "Matricaria chamomilla", "Função.", "Uso.",
                "Infusão.", "1 xícara.", "foto.jpg", "Fonte de teste"));

        fornecedorBO.relacionarComErva(casa.obterId(), erva.obterId());

        assertTrue(erva.obterFornecedores().contains(casa));
    }

    private Fornecedor criarFornecedor(String nome) {
        return new Fornecedor(nome, "(00) 00000-0000", "https://exemplo.com.br", "Cidade Exemplo");
    }

    // Guarda a erva direto no DAO: aqui o que importa é o fornecedor, não as regras da ErvaBO.
    private Erva criarErvaComFornecedor(Fornecedor fornecedor) {
        Erva erva = new Erva("Camomila", "Matricaria chamomilla", "Função.", "Uso.",
                "Infusão.", "1 xícara.", "foto.jpg", "Fonte de teste");
        erva.adicionarFornecedor(fornecedor);
        return ervaDAO.inserir(erva);
    }
}
