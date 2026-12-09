package guiadaservas.bo;

import guiadaservas.dao.UsuarioDAO;
import guiadaservas.excecao.AcessoNegadoException;
import guiadaservas.excecao.CampoObrigatorioException;
import guiadaservas.excecao.CredenciaisInvalidasException;
import guiadaservas.excecao.EmailDuplicadoException;
import guiadaservas.excecao.GuiaDasErvasException;
import guiadaservas.excecao.UsuarioNaoEncontradoException;
import guiadaservas.vo.Administrador;
import guiadaservas.vo.Usuario;
import guiadaservas.vo.Visitante;
import java.util.List;

// Regras dos usuários: criar conta, fazer login e, só para o Administrador,
// cadastrar, editar e excluir outros usuários.
public class UsuarioBO {

    private static final int TAMANHO_MINIMO_DA_SENHA = 6;

    private UsuarioDAO usuarioDAO;

    public UsuarioBO(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    // Qualquer pessoa pode criar a própria conta, mas sempre como Visitante.
    public Visitante criarConta(String nome, String email, String senha) throws GuiaDasErvasException {
        validarNomeEEmail(nome, email, 0);
        validarSenha(senha);

        Visitante visitante = new Visitante(0, nome.trim(), email.trim(), Usuario.gerarHash(senha));
        usuarioDAO.inserir(visitante);
        return visitante;
    }

    public Usuario autenticar(String email, String senha) throws CredenciaisInvalidasException {
        Usuario usuario = usuarioDAO.buscarPorEmail(email);
        if (usuario == null || !usuario.autenticar(senha)) {
            throw new CredenciaisInvalidasException();
        }
        return usuario;
    }

    public Usuario cadastrar(Usuario quemPede, String nome, String email, String senha,
                             boolean ehAdministrador) throws GuiaDasErvasException {
        exigirAdministrador(quemPede);
        validarNomeEEmail(nome, email, 0);
        validarSenha(senha);

        String senhaHash = Usuario.gerarHash(senha);
        Usuario novo = criarUsuario(0, nome.trim(), email.trim(), senhaHash, ehAdministrador);
        usuarioDAO.inserir(novo);
        return novo;
    }

    // Edita nome, e-mail e perfil. A senha continua a mesma.
    public void atualizar(Usuario quemPede, int id, String nome, String email,
                          boolean ehAdministrador) throws GuiaDasErvasException {
        exigirAdministrador(quemPede);
        Usuario atual = buscarPorId(id);
        validarNomeEEmail(nome, email, id);

        Usuario atualizado = criarUsuario(id, nome.trim(), email.trim(), atual.obterSenhaHash(),
                ehAdministrador);
        usuarioDAO.atualizar(atualizado);
    }

    public void excluir(Usuario quemPede, int id) throws GuiaDasErvasException {
        exigirAdministrador(quemPede);
        buscarPorId(id);
        usuarioDAO.excluir(id);
    }

    public List<Usuario> listarTodos(Usuario quemPede) throws AcessoNegadoException {
        exigirAdministrador(quemPede);
        return usuarioDAO.listarTodos();
    }

    private Usuario buscarPorId(int id) throws UsuarioNaoEncontradoException {
        Usuario usuario = usuarioDAO.buscarPorId(id);
        if (usuario == null) {
            throw new UsuarioNaoEncontradoException(id);
        }
        return usuario;
    }

    // A BO não sabe qual é o tipo de quem pede: pergunta pra ele (polimorfismo).
    private void exigirAdministrador(Usuario quemPede) throws AcessoNegadoException {
        if (quemPede == null || !quemPede.podeGerenciarCadastros()) {
            throw new AcessoNegadoException();
        }
    }

    private Usuario criarUsuario(int id, String nome, String email, String senhaHash,
                                 boolean ehAdministrador) {
        if (ehAdministrador) {
            return new Administrador(id, nome, email, senhaHash);
        }
        return new Visitante(id, nome, email, senhaHash);
    }

    private void validarNomeEEmail(String nome, String email, int idIgnorado)
            throws GuiaDasErvasException {
        if (nome == null || nome.isBlank()) {
            throw new CampoObrigatorioException("nome");
        }
        if (email == null || !email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new CampoObrigatorioException("e-mail válido");
        }
        if (usuarioDAO.existeEmail(email, idIgnorado)) {
            throw new EmailDuplicadoException(email.trim());
        }
    }

    private void validarSenha(String senha) throws CampoObrigatorioException {
        if (senha == null || senha.length() < TAMANHO_MINIMO_DA_SENHA) {
            throw new CampoObrigatorioException("senha com pelo menos " + TAMANHO_MINIMO_DA_SENHA
                    + " caracteres");
        }
    }
}
