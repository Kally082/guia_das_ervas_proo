package guiadaservas.dao;

import guiadaservas.excecao.ErroPersistenciaException;
import guiadaservas.vo.Fornecedor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// FornecedorDAO que guarda os fornecedores na tabela fornecedor do MySQL.
// Ao excluir um fornecedor, o próprio banco apaga as ligações dele com as ervas (ON DELETE CASCADE).
public class FornecedorDAOJdbc implements FornecedorDAO {

    private static final String COLUNAS = "id, nome, telefone, site, cidade";

    @Override
    public Fornecedor inserir(Fornecedor fornecedor) {
        String sql = "INSERT INTO fornecedor (nome, telefone, site, cidade) VALUES (?, ?, ?, ?)";
        try (PreparedStatement comando = conexao().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencherCampos(comando, fornecedor);
            comando.executeUpdate();
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (chaves.next()) {
                    fornecedor.definirId(chaves.getInt(1));
                }
            }
            return fornecedor;
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao salvar o fornecedor.", e);
        }
    }

    @Override
    public Fornecedor buscarPorId(int id) {
        String sql = "SELECT " + COLUNAS + " FROM fornecedor WHERE id = ?";
        try (PreparedStatement comando = conexao().prepareStatement(sql)) {
            comando.setInt(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next() ? montarFornecedor(resultado) : null;
            }
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao buscar o fornecedor.", e);
        }
    }

    @Override
    public List<Fornecedor> listarTodos() {
        String sql = "SELECT " + COLUNAS + " FROM fornecedor ORDER BY id";
        List<Fornecedor> fornecedores = new ArrayList<>();
        try (PreparedStatement comando = conexao().prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                fornecedores.add(montarFornecedor(resultado));
            }
            return fornecedores;
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao listar os fornecedores.", e);
        }
    }

    @Override
    public boolean atualizar(Fornecedor fornecedorAtualizado) {
        String sql = "UPDATE fornecedor SET nome = ?, telefone = ?, site = ?, cidade = ? WHERE id = ?";
        try (PreparedStatement comando = conexao().prepareStatement(sql)) {
            preencherCampos(comando, fornecedorAtualizado);
            comando.setInt(5, fornecedorAtualizado.obterId());
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao atualizar o fornecedor.", e);
        }
    }

    @Override
    public boolean excluir(int id) {
        try (PreparedStatement comando = conexao().prepareStatement("DELETE FROM fornecedor WHERE id = ?")) {
            comando.setInt(1, id);
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao excluir o fornecedor.", e);
        }
    }

    @Override
    public boolean existeNome(String nome, int idIgnorado) {
        String sql = "SELECT COUNT(*) FROM fornecedor WHERE nome = ? AND id <> ?";
        try (PreparedStatement comando = conexao().prepareStatement(sql)) {
            comando.setString(1, nome.trim());
            comando.setInt(2, idIgnorado);
            try (ResultSet resultado = comando.executeQuery()) {
                resultado.next();
                return resultado.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao verificar o nome do fornecedor.", e);
        }
    }

    // Telefone, site e cidade vazios são guardados como texto vazio (nunca NULL),
    // porque o resto do sistema usa isBlank() nesses campos.
    private void preencherCampos(PreparedStatement comando, Fornecedor fornecedor) throws SQLException {
        comando.setString(1, fornecedor.obterNome());
        comando.setString(2, textoOuVazio(fornecedor.obterTelefone()));
        comando.setString(3, textoOuVazio(fornecedor.obterSite()));
        comando.setString(4, textoOuVazio(fornecedor.obterCidade()));
    }

    private Fornecedor montarFornecedor(ResultSet resultado) throws SQLException {
        Fornecedor fornecedor = new Fornecedor(resultado.getString("nome"), resultado.getString("telefone"),
                resultado.getString("site"), resultado.getString("cidade"));
        fornecedor.definirId(resultado.getInt("id"));
        return fornecedor;
    }

    private Connection conexao() {
        return ConexaoBanco.obterInstancia().obterConexao();
    }

    private String textoOuVazio(String texto) {
        return texto == null ? "" : texto;
    }
}
