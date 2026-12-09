package guiadaservas.bo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import guiadaservas.dao.UsuarioDAO;
import guiadaservas.dao.UsuarioDAOMemoria;
import guiadaservas.excecao.AcessoNegadoException;
import guiadaservas.excecao.CampoObrigatorioException;
import guiadaservas.excecao.CredenciaisInvalidasException;
import guiadaservas.excecao.EmailDuplicadoException;
import guiadaservas.excecao.GuiaDasErvasException;
import guiadaservas.excecao.UsuarioNaoEncontradoException;
import guiadaservas.vo.Administrador;
import guiadaservas.vo.Usuario;
import guiadaservas.vo.Visitante;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Testa as regras da UsuarioBO sem banco: o DAO em memória já resolve.
class UsuarioBOTest {

    private UsuarioDAO usuarioDAO;
    private UsuarioBO usuarioBO;
    private Usuario administrador;

    @BeforeEach
    void prepararCenario() {
        usuarioDAO = new UsuarioDAOMemoria();
        usuarioBO = new UsuarioBO(usuarioDAO);
        administrador = usuarioDAO.inserir(new Administrador(0, "Admin", "admin@teste.com",
                Usuario.gerarHash("123456")));
    }

    @Test
    void criaContaSempreComoVisitante() throws GuiaDasErvasException {
        Visitante visitante = usuarioBO.criarConta("Maria", "maria@teste.com", "abcdef");

        assertEquals("Visitante", visitante.obterPerfil());
        assertTrue(visitante.obterId() > 0);
    }

    @Test
    void naoCriaContaComEmailRepetido() {
        assertThrows(EmailDuplicadoException.class,
                () -> usuarioBO.criarConta("Outro", "ADMIN@teste.com", "abcdef"));
    }

    @Test
    void naoCriaContaComSenhaCurtaOuEmailInvalido() {
        assertThrows(CampoObrigatorioException.class,
                () -> usuarioBO.criarConta("Maria", "maria@teste.com", "123"));
        assertThrows(CampoObrigatorioException.class,
                () -> usuarioBO.criarConta("Maria", "email-sem-arroba", "abcdef"));
    }

    @Test
    void autenticaComEmailESenhaCertos() throws GuiaDasErvasException {
        Usuario usuario = usuarioBO.autenticar("admin@teste.com", "123456");

        assertEquals("Administrador", usuario.obterPerfil());
    }

    @Test
    void naoAutenticaComSenhaOuEmailErrados() {
        assertThrows(CredenciaisInvalidasException.class,
                () -> usuarioBO.autenticar("admin@teste.com", "errada"));
        assertThrows(CredenciaisInvalidasException.class,
                () -> usuarioBO.autenticar("ninguem@teste.com", "123456"));
    }

    @Test
    void visitanteNaoPodeCadastrarNemListarUsuarios() throws GuiaDasErvasException {
        Visitante visitante = usuarioBO.criarConta("Maria", "maria@teste.com", "abcdef");

        assertThrows(AcessoNegadoException.class,
                () -> usuarioBO.cadastrar(visitante, "Novo", "novo@teste.com", "abcdef", true));
        assertThrows(AcessoNegadoException.class, () -> usuarioBO.listarTodos(visitante));
    }

    @Test
    void administradorCadastraOutroAdministrador() throws GuiaDasErvasException {
        Usuario novo = usuarioBO.cadastrar(administrador, "Ana", "ana@teste.com", "abcdef", true);

        assertEquals("Administrador", novo.obterPerfil());
        assertEquals(2, usuarioBO.listarTodos(administrador).size());
    }

    @Test
    void administradorAtualizaPerfilMantendoASenha() throws GuiaDasErvasException {
        Visitante visitante = usuarioBO.criarConta("Maria", "maria@teste.com", "abcdef");

        usuarioBO.atualizar(administrador, visitante.obterId(), "Maria Silva", "maria@teste.com", true);

        Usuario atualizado = usuarioBO.autenticar("maria@teste.com", "abcdef");
        assertEquals("Administrador", atualizado.obterPerfil());
        assertEquals("Maria Silva", atualizado.obterNome());
    }

    @Test
    void administradorExcluiUsuarioEDepoisNaoEncontraMais() throws GuiaDasErvasException {
        Visitante visitante = usuarioBO.criarConta("Maria", "maria@teste.com", "abcdef");

        usuarioBO.excluir(administrador, visitante.obterId());

        assertThrows(UsuarioNaoEncontradoException.class,
                () -> usuarioBO.excluir(administrador, visitante.obterId()));
    }
}
