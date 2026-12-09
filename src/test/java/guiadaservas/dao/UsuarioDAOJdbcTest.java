package guiadaservas.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import guiadaservas.vo.Administrador;
import guiadaservas.vo.Usuario;
import guiadaservas.vo.Visitante;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Testa o UsuarioDAOJdbc de verdade, no banco guiadaservas_teste.
class UsuarioDAOJdbcTest {

    private UsuarioDAOJdbc usuarioDAO;

    @BeforeEach
    void prepararCenario() {
        assumeTrue(BancoDeTeste.disponivel(), "MySQL de teste indisponível: teste pulado");
        BancoDeTeste.limpar();
        usuarioDAO = new UsuarioDAOJdbc();
    }

    @Test
    void insereERecuperaCadaPerfilComASubclasseCerta() {
        Usuario admin = usuarioDAO.inserir(new Administrador(0, "Admin", "admin@teste.com",
                Usuario.gerarHash("123456")));
        Usuario visitante = usuarioDAO.inserir(new Visitante(0, "Maria", "maria@teste.com",
                Usuario.gerarHash("abcdef")));

        assertTrue(usuarioDAO.buscarPorId(admin.obterId()) instanceof Administrador);
        assertTrue(usuarioDAO.buscarPorId(visitante.obterId()) instanceof Visitante);
    }

    @Test
    void buscaPorEmailIgnorandoMaiusculaEAutenticaComASenhaGravada() {
        usuarioDAO.inserir(new Visitante(0, "Maria", "maria@teste.com", Usuario.gerarHash("abcdef")));

        Usuario usuario = usuarioDAO.buscarPorEmail("MARIA@teste.com");

        assertEquals("Maria", usuario.obterNome());
        assertTrue(usuario.autenticar("abcdef"));
        assertFalse(usuario.autenticar("errada"));
        assertNull(usuarioDAO.buscarPorEmail("ninguem@teste.com"));
    }

    @Test
    void listaTodos() {
        usuarioDAO.inserir(new Visitante(0, "Maria", "maria@teste.com", Usuario.gerarHash("abcdef")));
        usuarioDAO.inserir(new Visitante(0, "Ana", "ana@teste.com", Usuario.gerarHash("abcdef")));

        assertEquals(2, usuarioDAO.listarTodos().size());
    }

    @Test
    void atualizaNomeEPerfilMantendoASenha() {
        Usuario salvo = usuarioDAO.inserir(new Visitante(0, "Maria", "maria@teste.com",
                Usuario.gerarHash("abcdef")));
        Usuario editado = new Administrador(salvo.obterId(), "Maria Silva", "maria@teste.com",
                salvo.obterSenhaHash());

        assertTrue(usuarioDAO.atualizar(editado));

        Usuario buscado = usuarioDAO.buscarPorId(salvo.obterId());
        assertTrue(buscado instanceof Administrador);
        assertEquals("Maria Silva", buscado.obterNome());
        assertTrue(buscado.autenticar("abcdef"));
    }

    @Test
    void excluiOUsuario() {
        Usuario salvo = usuarioDAO.inserir(new Visitante(0, "Maria", "maria@teste.com",
                Usuario.gerarHash("abcdef")));

        assertTrue(usuarioDAO.excluir(salvo.obterId()));

        assertNull(usuarioDAO.buscarPorId(salvo.obterId()));
    }

    @Test
    void existeEmailRespeitaOIdIgnorado() {
        Usuario salvo = usuarioDAO.inserir(new Visitante(0, "Maria", "maria@teste.com",
                Usuario.gerarHash("abcdef")));

        assertTrue(usuarioDAO.existeEmail("MARIA@teste.com", 0));
        assertFalse(usuarioDAO.existeEmail("maria@teste.com", salvo.obterId()));
    }
}
