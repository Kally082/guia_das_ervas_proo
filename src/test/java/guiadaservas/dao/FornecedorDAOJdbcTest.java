package guiadaservas.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import guiadaservas.vo.Fornecedor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Testa o FornecedorDAOJdbc de verdade, no banco guiadaservas_teste.
class FornecedorDAOJdbcTest {

    private FornecedorDAOJdbc fornecedorDAO;

    @BeforeEach
    void prepararCenario() {
        assumeTrue(BancoDeTeste.disponivel(), "MySQL de teste indisponível: teste pulado");
        BancoDeTeste.limpar();
        fornecedorDAO = new FornecedorDAOJdbc();
    }

    @Test
    void insereGeraIdEBuscaPorId() {
        Fornecedor salvo = fornecedorDAO.inserir(new Fornecedor("Casa das Ervas", "(00) 00000-0000",
                "https://exemplo.com.br", "Cidade Exemplo"));

        Fornecedor buscado = fornecedorDAO.buscarPorId(salvo.obterId());
        assertTrue(salvo.obterId() > 0);
        assertEquals("Casa das Ervas", buscado.obterNome());
        assertEquals("https://exemplo.com.br", buscado.obterSite());
        assertEquals("Cidade Exemplo", buscado.obterCidade());
    }

    @Test
    void telefoneOuSiteVaziosVoltamComoTextoVazioENuncaNulo() {
        Fornecedor salvo = fornecedorDAO.inserir(new Fornecedor("Mercadinho", "(00) 11111-1111", null, null));

        Fornecedor buscado = fornecedorDAO.buscarPorId(salvo.obterId());
        assertEquals("", buscado.obterSite());
        assertEquals("", buscado.obterCidade());
    }

    @Test
    void listaTodos() {
        fornecedorDAO.inserir(new Fornecedor("Casa das Ervas", "(00) 00000-0000", "", ""));
        fornecedorDAO.inserir(new Fornecedor("Mercadinho", "(00) 11111-1111", "", ""));

        assertEquals(2, fornecedorDAO.listarTodos().size());
    }

    @Test
    void atualizaOsDados() {
        Fornecedor salvo = fornecedorDAO.inserir(new Fornecedor("Casa das Ervas", "(00) 00000-0000", "", ""));
        Fornecedor editado = new Fornecedor("Casa das Ervas Naturais", "(11) 11111-1111",
                "https://novo.com.br", "Outra Cidade");
        editado.definirId(salvo.obterId());

        assertTrue(fornecedorDAO.atualizar(editado));

        Fornecedor buscado = fornecedorDAO.buscarPorId(salvo.obterId());
        assertEquals("Casa das Ervas Naturais", buscado.obterNome());
        assertEquals("https://novo.com.br", buscado.obterSite());
    }

    @Test
    void excluiORegistro() {
        Fornecedor salvo = fornecedorDAO.inserir(new Fornecedor("Casa das Ervas", "(00) 00000-0000", "", ""));

        assertTrue(fornecedorDAO.excluir(salvo.obterId()));

        assertNull(fornecedorDAO.buscarPorId(salvo.obterId()));
    }

    @Test
    void existeNomeIgnoraMaiusculaEORespeitaOIdIgnorado() {
        Fornecedor salvo = fornecedorDAO.inserir(new Fornecedor("Casa das Ervas", "(00) 00000-0000", "", ""));

        assertTrue(fornecedorDAO.existeNome("casa das ervas", 0));
        assertFalse(fornecedorDAO.existeNome("casa das ervas", salvo.obterId()));
    }
}
