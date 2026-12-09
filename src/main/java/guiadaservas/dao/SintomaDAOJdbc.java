package guiadaservas.dao;

import guiadaservas.excecao.ErroPersistenciaException;
import guiadaservas.vo.Sintoma;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// SintomaDAO que guarda os sintomas na tabela sintoma do MySQL.
// Todo SQL usa PreparedStatement (evita SQL injection) e erro de banco vira ErroPersistenciaException.
public class SintomaDAOJdbc implements SintomaDAO {

    @Override
    public Sintoma inserir(Sintoma sintoma) {
        String sql = "INSERT INTO sintoma (nome, descricao) VALUES (?, ?)";
        try (PreparedStatement comando = conexao().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comando.setString(1, sintoma.obterNome());
            comando.setString(2, textoOuVazio(sintoma.obterDescricao()));
            comando.executeUpdate();
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (chaves.next()) {
                    sintoma.definirId(chaves.getInt(1));
                }
            }
            return sintoma;
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao salvar o sintoma.", e);
        }
    }

    @Override
    public Sintoma buscarPorId(int id) {
        String sql = "SELECT id, nome, descricao FROM sintoma WHERE id = ?";
        try (PreparedStatement comando = conexao().prepareStatement(sql)) {
            comando.setInt(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next() ? montarSintoma(resultado) : null;
            }
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao buscar o sintoma.", e);
        }
    }

    @Override
    public List<Sintoma> listarTodos() {
        String sql = "SELECT id, nome, descricao FROM sintoma ORDER BY id";
        List<Sintoma> sintomas = new ArrayList<>();
        try (PreparedStatement comando = conexao().prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                sintomas.add(montarSintoma(resultado));
            }
            return sintomas;
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao listar os sintomas.", e);
        }
    }

    @Override
    public boolean atualizar(Sintoma sintomaAtualizado) {
        String sql = "UPDATE sintoma SET nome = ?, descricao = ? WHERE id = ?";
        try (PreparedStatement comando = conexao().prepareStatement(sql)) {
            comando.setString(1, sintomaAtualizado.obterNome());
            comando.setString(2, textoOuVazio(sintomaAtualizado.obterDescricao()));
            comando.setInt(3, sintomaAtualizado.obterId());
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao atualizar o sintoma.", e);
        }
    }

    @Override
    public boolean excluir(int id) {
        try (PreparedStatement comando = conexao().prepareStatement("DELETE FROM sintoma WHERE id = ?")) {
            comando.setInt(1, id);
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao excluir o sintoma.", e);
        }
    }

    // A comparação ignora acento e maiúscula porque o banco usa a collation utf8mb4_unicode_ci.
    @Override
    public boolean existeNome(String nome, int idIgnorado) {
        String sql = "SELECT COUNT(*) FROM sintoma WHERE nome = ? AND id <> ?";
        try (PreparedStatement comando = conexao().prepareStatement(sql)) {
            comando.setString(1, nome.trim());
            comando.setInt(2, idIgnorado);
            try (ResultSet resultado = comando.executeQuery()) {
                resultado.next();
                return resultado.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao verificar o nome do sintoma.", e);
        }
    }

    private Sintoma montarSintoma(ResultSet resultado) throws SQLException {
        Sintoma sintoma = new Sintoma(resultado.getString("nome"), resultado.getString("descricao"));
        sintoma.definirId(resultado.getInt("id"));
        return sintoma;
    }

    private Connection conexao() {
        return ConexaoBanco.obterInstancia().obterConexao();
    }

    private String textoOuVazio(String texto) {
        return texto == null ? "" : texto;
    }
}
