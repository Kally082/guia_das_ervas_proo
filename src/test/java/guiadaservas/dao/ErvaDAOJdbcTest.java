package guiadaservas.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import guiadaservas.excecao.ErroPersistenciaException;
import guiadaservas.vo.Contraindicacao;
import guiadaservas.vo.Erva;
import guiadaservas.vo.Fornecedor;
import guiadaservas.vo.Sintoma;
import java.sql.SQLException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Testa o ErvaDAOJdbc de verdade, no banco guiadaservas_teste, incluindo as ligações com
// contraindicações, sintomas e fornecedores e a transação (tudo ou nada).
class ErvaDAOJdbcTest {

    private ErvaDAOJdbc ervaDAO;
    private Sintoma colica;
    private Sintoma enjoo;
    private Fornecedor casaDasErvas;

    @BeforeEach
    void prepararCenario() {
        assumeTrue(BancoDeTeste.disponivel(), "MySQL de teste indisponível: teste pulado");
        BancoDeTeste.limpar();
        ervaDAO = new ErvaDAOJdbc();
        colica = new SintomaDAOJdbc().inserir(new Sintoma("Cólica", "Desconforto abdominal."));
        enjoo = new SintomaDAOJdbc().inserir(new Sintoma("Enjoo", "Mal-estar."));
        casaDasErvas = new FornecedorDAOJdbc().inserir(new Fornecedor("Casa das Ervas",
                "(00) 00000-0000", "https://exemplo.com.br", "Cidade Exemplo"));
    }

    @Test
    void insereEBuscaPorIdTrazendoTodasAsLigacoes() {
        Erva salva = ervaDAO.inserir(criarCamomila());

        Erva buscada = ervaDAO.buscarPorId(salva.obterId());

        assertTrue(salva.obterId() > 0);
        assertEquals("Camomila", buscada.obterNomePopular());
        assertEquals("Matricaria chamomilla", buscada.obterNomeCientifico());
        assertEquals(2, buscada.obterContraindicacoes().size());
        assertEquals(1, buscada.obterSintomas().size());
        assertEquals(1, buscada.obterFornecedores().size());
        assertEquals("Cólica", buscada.obterSintomas().iterator().next().obterNome());
    }

    @Test
    void buscarPorIdInexistenteDevolveNulo() {
        assertNull(ervaDAO.buscarPorId(9999));
    }

    @Test
    void listaTodasComAsLigacoes() {
        ervaDAO.inserir(criarCamomila());
        ervaDAO.inserir(criarGengibre());

        assertEquals(2, ervaDAO.listarTodas().size());
        assertEquals("Camomila", ervaDAO.listarTodas().get(0).obterNomePopular());
        assertEquals(1, ervaDAO.listarTodas().get(1).obterContraindicacoes().size());
    }

    @Test
    void atualizaOsCamposERefazAsLigacoes() {
        Erva salva = ervaDAO.inserir(criarCamomila());

        Erva editada = new Erva("Camomila-alemã", "Matricaria chamomilla", "Função nova.", "", "Preparo.",
                "Uso.", "imagens/camomila.jpg", "Fonte nova");
        editada.definirId(salva.obterId());
        editada.adicionarContraindicacao(new Contraindicacao("Só uma agora.", "Alérgicos"));
        editada.adicionarSintoma(enjoo);

        assertTrue(ervaDAO.atualizar(editada));

        Erva buscada = ervaDAO.buscarPorId(salva.obterId());
        assertEquals("Camomila-alemã", buscada.obterNomePopular());
        assertEquals(1, buscada.obterContraindicacoes().size());
        assertEquals("Enjoo", buscada.obterSintomas().iterator().next().obterNome());
        assertTrue(buscada.obterFornecedores().isEmpty());
    }

    @Test
    void atualizarErvaInexistenteDevolveFalso() {
        Erva fantasma = criarCamomila();
        fantasma.definirId(9999);

        assertFalse(ervaDAO.atualizar(fantasma));
    }

    @Test
    void excluirApagaAErvaEAsContraindicacoes() throws SQLException {
        Erva salva = ervaDAO.inserir(criarCamomila());

        assertTrue(ervaDAO.excluir(salva.obterId()));

        assertNull(ervaDAO.buscarPorId(salva.obterId()));
        assertTrue(new ContraindicacaoDAO().listarPorErva(salva.obterId()).isEmpty());
        // O sintoma e o fornecedor continuam existindo: só a ligação com a erva some.
        assertEquals(2, new SintomaDAOJdbc().listarTodos().size());
        assertEquals(1, new FornecedorDAOJdbc().listarTodos().size());
    }

    @Test
    void buscaPorNomeIgnoraAcentoEMaiuscula() {
        ervaDAO.inserir(criarCamomila());
        ervaDAO.inserir(criarGengibre());

        assertEquals(1, ervaDAO.buscarPorNome("CAMOMILA").size());
        assertEquals(1, ervaDAO.buscarPorNome("matricaria").size());
        assertEquals(1, ervaDAO.buscarPorNome("gengi").size());
        assertTrue(ervaDAO.buscarPorNome("hortelã").isEmpty());
    }

    @Test
    void buscaPorNomeTrataPorcentoEUnderlineComoTextoComum() {
        ervaDAO.inserir(criarCamomila());

        assertTrue(ervaDAO.buscarPorNome("%").isEmpty());
        assertTrue(ervaDAO.buscarPorNome("_").isEmpty());
    }

    @Test
    void buscaPorSintomaIgnoraAcentoEMaiuscula() {
        ervaDAO.inserir(criarCamomila());
        ervaDAO.inserir(criarGengibre());

        assertEquals(1, ervaDAO.buscarPorSintoma("COLICA").size());
        assertEquals("Camomila", ervaDAO.buscarPorSintoma("colica").get(0).obterNomePopular());
        assertTrue(ervaDAO.buscarPorSintoma("dor de dente").isEmpty());
    }

    @Test
    void existeNomeCientificoRespeitaOIdIgnorado() {
        Erva salva = ervaDAO.inserir(criarCamomila());

        assertTrue(ervaDAO.existeNomeCientifico("MATRICARIA CHAMOMILLA", 0));
        assertFalse(ervaDAO.existeNomeCientifico("Matricaria chamomilla", salva.obterId()));
    }

    @Test
    void naoInsereNomeCientificoRepetido() {
        ervaDAO.inserir(criarCamomila());

        assertThrows(ErroPersistenciaException.class, () -> ervaDAO.inserir(criarCamomila()));
    }

    @Test
    void seUmaLigacaoFalharNadaDaErvaFicaGravado() {
        Erva comSintomaInexistente = criarGengibre();
        Sintoma fantasma = new Sintoma("Fantasma", "");
        fantasma.definirId(9999);
        comSintomaInexistente.adicionarSintoma(fantasma);

        assertThrows(ErroPersistenciaException.class, () -> ervaDAO.inserir(comSintomaInexistente));

        assertTrue(ervaDAO.listarTodas().isEmpty());
        assertEquals(0, comSintomaInexistente.obterId());
    }

    private Erva criarCamomila() {
        Erva erva = new Erva("Camomila", "Matricaria chamomilla", "Calmante suave.", "Chá antigo.",
                "Infusão.", "1 xícara.", "imagens/camomila.jpg", "Fonte de teste");
        erva.adicionarContraindicacao(new Contraindicacao("Alergia à família da margarida.", "Alérgicos"));
        erva.adicionarContraindicacao(new Contraindicacao("Procurar orientação na gestação.", "Gestantes"));
        erva.adicionarSintoma(colica);
        erva.adicionarFornecedor(casaDasErvas);
        return erva;
    }

    private Erva criarGengibre() {
        Erva erva = new Erva("Gengibre", "Zingiber officinale", "Alivia enjoo.", "Chá quente.",
                "Decocção.", "1 xícara.", "imagens/gengibre.jpg", "Fonte de teste");
        erva.adicionarContraindicacao(new Contraindicacao("Orientação em uso de anticoagulantes.",
                "Anticoagulantes"));
        erva.adicionarSintoma(enjoo);
        return erva;
    }
}
