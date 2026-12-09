package guiadaservas.bo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import guiadaservas.dao.ErvaDAO;
import guiadaservas.dao.ErvaDAOMemoria;
import guiadaservas.dao.SintomaDAOMemoria;
import guiadaservas.excecao.CampoObrigatorioException;
import guiadaservas.excecao.GuiaDasErvasException;
import guiadaservas.excecao.SintomaDuplicadoException;
import guiadaservas.excecao.SintomaEmUsoException;
import guiadaservas.excecao.SintomaNaoEncontradoException;
import guiadaservas.vo.Erva;
import guiadaservas.vo.Sintoma;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Testa as regras da SintomaBO sem banco: os DAOs em memória já resolvem.
class SintomaBOTest {

    private ErvaDAO ervaDAO;
    private SintomaBO sintomaBO;

    @BeforeEach
    void prepararCenario() {
        ervaDAO = new ErvaDAOMemoria();
        sintomaBO = new SintomaBO(new SintomaDAOMemoria(), ervaDAO);
    }

    @Test
    void cadastraSintomaEGeraId() throws GuiaDasErvasException {
        Sintoma sintoma = sintomaBO.cadastrar(new Sintoma("Cólica", "Desconforto abdominal."));

        assertEquals(1, sintoma.obterId());
        assertEquals(1, sintomaBO.listarTodos().size());
    }

    @Test
    void naoCadastraSintomaSemNome() {
        assertThrows(CampoObrigatorioException.class,
                () -> sintomaBO.cadastrar(new Sintoma("   ", "Sem nome.")));
    }

    @Test
    void naoCadastraSintomaRepetidoIgnorandoAcentoEMaiuscula() throws GuiaDasErvasException {
        sintomaBO.cadastrar(new Sintoma("Cólica", "Desconforto abdominal."));

        assertThrows(SintomaDuplicadoException.class,
                () -> sintomaBO.cadastrar(new Sintoma("COLICA", "Repetido.")));
    }

    @Test
    void atualizaSintomaEAtualizaTambemAsErvasQueOUsam() throws GuiaDasErvasException {
        Sintoma colica = sintomaBO.cadastrar(new Sintoma("Cólica", "Desconforto abdominal."));
        Erva erva = criarErvaComSintoma(colica);

        Sintoma colicaEditada = new Sintoma("Cólica intestinal", "Texto novo.");
        colicaEditada.definirId(colica.obterId());
        sintomaBO.atualizar(colicaEditada);

        assertEquals("Cólica intestinal", sintomaBO.buscarPorId(colica.obterId()).obterNome());
        assertEquals("Cólica intestinal", erva.obterSintomas().iterator().next().obterNome());
    }

    @Test
    void naoExcluiSintomaQueAindaEstaEmUso() throws GuiaDasErvasException {
        Sintoma colica = sintomaBO.cadastrar(new Sintoma("Cólica", "Desconforto abdominal."));
        criarErvaComSintoma(colica);

        assertThrows(SintomaEmUsoException.class, () -> sintomaBO.excluir(colica.obterId()));
    }

    @Test
    void excluiSintomaLivreEDepoisNaoEncontraMais() throws GuiaDasErvasException {
        Sintoma enjoo = sintomaBO.cadastrar(new Sintoma("Enjoo", "Mal-estar."));

        sintomaBO.excluir(enjoo.obterId());

        assertThrows(SintomaNaoEncontradoException.class, () -> sintomaBO.buscarPorId(enjoo.obterId()));
    }

    @Test
    void relacionaSintomaComErva() throws GuiaDasErvasException {
        Sintoma enjoo = sintomaBO.cadastrar(new Sintoma("Enjoo", "Mal-estar."));
        Erva erva = criarErvaComSintoma(sintomaBO.cadastrar(new Sintoma("Cólica", "Abdominal.")));

        sintomaBO.relacionarComErva(enjoo.obterId(), erva.obterId());

        assertEquals(2, erva.obterSintomas().size());
        assertTrue(erva.obterSintomas().contains(enjoo));
    }

    // Guarda a erva direto no DAO: aqui o que importa é o sintoma, não as regras da ErvaBO.
    private Erva criarErvaComSintoma(Sintoma sintoma) {
        Erva erva = new Erva("Camomila", "Matricaria chamomilla", "Função de teste.", "Uso de teste.",
                "Infusão.", "1 xícara.", "foto.jpg", "Fonte de teste");
        erva.adicionarSintoma(sintoma);
        return ervaDAO.inserir(erva);
    }
}
