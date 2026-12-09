package guiadaservas.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import guiadaservas.vo.Sintoma;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Testa o SintomaDAOJdbc de verdade, no banco guiadaservas_teste.
class SintomaDAOJdbcTest {

    private SintomaDAOJdbc sintomaDAO;

    @BeforeEach
    void prepararCenario() {
        assumeTrue(BancoDeTeste.disponivel(), "MySQL de teste indisponível: teste pulado");
        BancoDeTeste.limpar();
        sintomaDAO = new SintomaDAOJdbc();
    }

    @Test
    void insereGeraIdEBuscaPorId() {
        Sintoma salvo = sintomaDAO.inserir(new Sintoma("Cólica", "Desconforto abdominal."));

        assertTrue(salvo.obterId() > 0);
        Sintoma buscado = sintomaDAO.buscarPorId(salvo.obterId());
        assertEquals("Cólica", buscado.obterNome());
        assertEquals("Desconforto abdominal.", buscado.obterDescricao());
    }

    @Test
    void buscarPorIdInexistenteDevolveNulo() {
        assertNull(sintomaDAO.buscarPorId(9999));
    }

    @Test
    void listaTodosEmOrdemDeCadastro() {
        sintomaDAO.inserir(new Sintoma("Cólica", ""));
        sintomaDAO.inserir(new Sintoma("Enjoo", ""));

        assertEquals(2, sintomaDAO.listarTodos().size());
        assertEquals("Cólica", sintomaDAO.listarTodos().get(0).obterNome());
    }

    @Test
    void atualizaNomeEDescricao() {
        Sintoma salvo = sintomaDAO.inserir(new Sintoma("Cólica", "Antiga."));
        Sintoma editado = new Sintoma("Cólica intestinal", "Nova.");
        editado.definirId(salvo.obterId());

        assertTrue(sintomaDAO.atualizar(editado));

        assertEquals("Cólica intestinal", sintomaDAO.buscarPorId(salvo.obterId()).obterNome());
        assertFalse(sintomaDAO.atualizar(criarComId(9999)));
    }

    @Test
    void excluiORegistro() {
        Sintoma salvo = sintomaDAO.inserir(new Sintoma("Enjoo", ""));

        assertTrue(sintomaDAO.excluir(salvo.obterId()));

        assertNull(sintomaDAO.buscarPorId(salvo.obterId()));
        assertFalse(sintomaDAO.excluir(salvo.obterId()));
    }

    @Test
    void existeNomeIgnoraAcentoEMaiusculaEORespeitaOIdIgnorado() {
        Sintoma salvo = sintomaDAO.inserir(new Sintoma("Cólica", ""));

        assertTrue(sintomaDAO.existeNome("COLICA", 0));
        assertFalse(sintomaDAO.existeNome("COLICA", salvo.obterId()));
        assertFalse(sintomaDAO.existeNome("Enjoo", 0));
    }

    private Sintoma criarComId(int id) {
        Sintoma sintoma = new Sintoma("Qualquer", "");
        sintoma.definirId(id);
        return sintoma;
    }
}
