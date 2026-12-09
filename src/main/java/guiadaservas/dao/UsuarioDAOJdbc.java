package guiadaservas.dao;

import guiadaservas.excecao.ErroPersistenciaException;
import guiadaservas.vo.Administrador;
import guiadaservas.vo.Usuario;
import guiadaservas.vo.Visitante;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// UsuarioDAO que guarda os usuários na tabela usuario do MySQL.
// O perfil ("Administrador" ou "Visitante") fica numa coluna e, ao ler, vira a subclasse certa.
public class UsuarioDAOJdbc implements UsuarioDAO {

    private static final String COLUNAS = "id, nome, email, senha_hash, perfil";
    private static final String PERFIL_ADMINISTRADOR = "Administrador";

    @Override
    public Usuario inserir(Usuario usuario) {
        String sql = "INSERT INTO usuario (nome, email, senha_hash, perfil) VALUES (?, ?, ?, ?)";
        try (PreparedStatement comando = conexao().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencherCampos(comando, usuario);
            comando.executeUpdate();
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (chaves.next()) {
                    usuario.definirId(chaves.getInt(1));
                }
            }
            return usuario;
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao salvar o usuário.", e);
        }
    }

    @Override
    public Usuario buscarPorId(int id) {
        String sql = "SELECT " + COLUNAS + " FROM usuario WHERE id = ?";
        try (PreparedStatement comando = conexao().prepareStatement(sql)) {
            comando.setInt(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next() ? montarUsuario(resultado) : null;
            }
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao buscar o usuário.", e);
        }
    }

    @Override
    public Usuario buscarPorEmail(String email) {
        if (email == null) {
            return null;
        }
        String sql = "SELECT " + COLUNAS + " FROM usuario WHERE email = ?";
        try (PreparedStatement comando = conexao().prepareStatement(sql)) {
            comando.setString(1, email.trim());
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next() ? montarUsuario(resultado) : null;
            }
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao buscar o usuário pelo e-mail.", e);
        }
    }

    @Override
    public List<Usuario> listarTodos() {
        String sql = "SELECT " + COLUNAS + " FROM usuario ORDER BY id";
        List<Usuario> usuarios = new ArrayList<>();
        try (PreparedStatement comando = conexao().prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                usuarios.add(montarUsuario(resultado));
            }
            return usuarios;
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao listar os usuários.", e);
        }
    }

    @Override
    public boolean atualizar(Usuario usuarioAtualizado) {
        String sql = "UPDATE usuario SET nome = ?, email = ?, senha_hash = ?, perfil = ? WHERE id = ?";
        try (PreparedStatement comando = conexao().prepareStatement(sql)) {
            preencherCampos(comando, usuarioAtualizado);
            comando.setInt(5, usuarioAtualizado.obterId());
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao atualizar o usuário.", e);
        }
    }

    @Override
    public boolean excluir(int id) {
        try (PreparedStatement comando = conexao().prepareStatement("DELETE FROM usuario WHERE id = ?")) {
            comando.setInt(1, id);
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao excluir o usuário.", e);
        }
    }

    @Override
    public boolean existeEmail(String email, int idIgnorado) {
        String sql = "SELECT COUNT(*) FROM usuario WHERE email = ? AND id <> ?";
        try (PreparedStatement comando = conexao().prepareStatement(sql)) {
            comando.setString(1, email.trim());
            comando.setInt(2, idIgnorado);
            try (ResultSet resultado = comando.executeQuery()) {
                resultado.next();
                return resultado.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao verificar o e-mail.", e);
        }
    }

    private void preencherCampos(PreparedStatement comando, Usuario usuario) throws SQLException {
        comando.setString(1, usuario.obterNome());
        comando.setString(2, usuario.obterEmail());
        comando.setString(3, usuario.obterSenhaHash());
        comando.setString(4, usuario.obterPerfil());
    }

    private Usuario montarUsuario(ResultSet resultado) throws SQLException {
        int id = resultado.getInt("id");
        String nome = resultado.getString("nome");
        String email = resultado.getString("email");
        String senhaHash = resultado.getString("senha_hash");
        if (PERFIL_ADMINISTRADOR.equals(resultado.getString("perfil"))) {
            return new Administrador(id, nome, email, senhaHash);
        }
        return new Visitante(id, nome, email, senhaHash);
    }

    private Connection conexao() {
        return ConexaoBanco.obterInstancia().obterConexao();
    }
}
