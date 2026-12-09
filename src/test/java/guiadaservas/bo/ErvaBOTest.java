package guiadaservas.bo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import guiadaservas.dao.ErvaDAO;
import guiadaservas.dao.ErvaDAOMemoria;
import guiadaservas.excecao.ContraindicacaoObrigatoriaException;
import guiadaservas.excecao.ErvaDuplicadaException;
import guiadaservas.excecao.ErvaNaoEncontradaException;
import guiadaservas.excecao.FotoInvalidaException;
import guiadaservas.excecao.GuiaDasErvasException;
import guiadaservas.excecao.PesquisaInvalidaException;
import guiadaservas.excecao.ReferenciaCientificaObrigatoriaException;
import guiadaservas.vo.Contraindicacao;
import guiadaservas.vo.Erva;
import guiadaservas.vo.Sintoma;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// Testa as regras da ErvaBO sem banco: o DAO em memória já resolve.
class ErvaBOTest {

    @TempDir
    Path pastaTemporaria;

    private ErvaBO ervaBO;
    private String caminhoDaFoto;

    @BeforeEach
    void prepararCenario() throws IOException {
        ervaBO = new ErvaBO(new ErvaDAOMemoria());
        caminhoDaFoto = Files.createFile(pastaTemporaria.resolve("erva.jpg")).toString();
    }

    @Test
    void cadastraErvaValidaEGeraId() throws GuiaDasErvasException {
        Erva erva = ervaBO.cadastrar(criarErvaValida("Camomila", "Matricaria chamomilla"));

        assertEquals(1, erva.obterId());
        assertEquals(1, ervaBO.listarTodas().size());
    }

    @Test
    void naoCadastraErvaSemReferenciaCientifica() {
        Erva erva = criarErvaValida("Camomila", "Matricaria chamomilla", "");

        assertThrows(ReferenciaCientificaObrigatoriaException.class, () -> ervaBO.cadastrar(erva));
    }

    @Test
    void naoCadastraErvaSemContraindicacao() {
        Erva erva = new Erva("Camomila", "Matricaria chamomilla", "Calmante suave.", "Chá antigo.",
                "Infusão.", "1 xícara.", caminhoDaFoto, "Fonte de teste");
        erva.adicionarSintoma(new Sintoma("Cólica", ""));

        assertThrows(ContraindicacaoObrigatoriaException.class, () -> ervaBO.cadastrar(erva));
    }

    @Test
    void naoCadastraFotoInexistenteNemFormatoErrado() {
        Erva fotoQueNaoExiste = criarErvaValida("Camomila", "Matricaria chamomilla");
        fotoQueNaoExiste = comFoto(fotoQueNaoExiste, pastaTemporaria.resolve("nao-existe.jpg").toString());
        Erva formatoErrado = comFoto(criarErvaValida("Gengibre", "Zingiber officinale"), "foto.gif");

        Erva erva1 = fotoQueNaoExiste;
        assertThrows(FotoInvalidaException.class, () -> ervaBO.cadastrar(erva1));
        assertThrows(FotoInvalidaException.class, () -> ervaBO.cadastrar(formatoErrado));
    }

    @Test
    void naoCadastraNomeCientificoRepetido() throws GuiaDasErvasException {
        ervaBO.cadastrar(criarErvaValida("Camomila", "Matricaria chamomilla"));
        Erva repetida = criarErvaValida("Camomila Alemã", "matricaria chamomilla");

        assertThrows(ErvaDuplicadaException.class, () -> ervaBO.cadastrar(repetida));
    }

    @Test
    void pesquisaPorSintomaIgnoraAcentoEMaiuscula() throws GuiaDasErvasException {
        ervaBO.cadastrar(criarErvaValida("Camomila", "Matricaria chamomilla"));

        List<Erva> resultado = ervaBO.pesquisarPorSintoma("COLICA");

        assertEquals(1, resultado.size());
        assertEquals("Camomila", resultado.get(0).obterNomePopular());
    }

    @Test
    void pesquisaPorErvaAchaPeloNomePopularOuCientifico() throws GuiaDasErvasException {
        ervaBO.cadastrar(criarErvaValida("Camomila", "Matricaria chamomilla"));

        assertTrue(ervaBO.pesquisarPorErva("camo").size() == 1);
        assertTrue(ervaBO.pesquisarPorErva("matricaria").size() == 1);
    }

    @Test
    void pesquisaComTermoVazioLancaExcecao() {
        assertThrows(PesquisaInvalidaException.class, () -> ervaBO.pesquisarPorErva("  "));
    }

    @Test
    void pesquisaSemResultadoLancaExcecao() {
        assertThrows(ErvaNaoEncontradaException.class, () -> ervaBO.pesquisarPorSintoma("dor de dente"));
    }

    @Test
    void excluiErvaEDepoisNaoEncontraMais() throws GuiaDasErvasException {
        Erva erva = ervaBO.cadastrar(criarErvaValida("Camomila", "Matricaria chamomilla"));

        ervaBO.excluir(erva.obterId());

        assertThrows(ErvaNaoEncontradaException.class, () -> ervaBO.buscarPorId(erva.obterId()));
    }

    private Erva criarErvaValida(String nomePopular, String nomeCientifico) {
        return criarErvaValida(nomePopular, nomeCientifico, "Fonte de teste");
    }

    private Erva criarErvaValida(String nomePopular, String nomeCientifico, String referencia) {
        Erva erva = new Erva(nomePopular, nomeCientifico, "Função de teste.", "Uso tradicional de teste.",
                "Infusão.", "1 xícara por dia.", caminhoDaFoto, referencia);
        erva.adicionarContraindicacao(new Contraindicacao("Alergia de teste.", "Pessoas alérgicas"));
        erva.adicionarSintoma(new Sintoma("Cólica", "Desconforto abdominal."));
        return erva;
    }

    // Monta uma cópia da erva trocando só a foto.
    private Erva comFoto(Erva original, String novoCaminho) {
        Erva copia = new Erva(original.obterNomePopular(), original.obterNomeCientifico(),
                original.obterFuncao(), original.obterUsoTradicional(), original.obterModoPreparo(),
                original.obterModoUso(), novoCaminho, original.obterReferenciaCientifica());
        copia.adicionarContraindicacao(new Contraindicacao("Alergia de teste.", "Pessoas alérgicas"));
        copia.adicionarSintoma(new Sintoma("Cólica", "Desconforto abdominal."));
        return copia;
    }
}
