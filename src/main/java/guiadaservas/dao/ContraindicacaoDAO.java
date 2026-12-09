package guiadaservas.dao;

import guiadaservas.vo.Contraindicacao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// Cuida da tabela contraindicacao. Como a contraindicação faz parte da erva (composição),
// quem usa esta classe é o ErvaDAOJdbc, dentro da mesma transação que grava a erva.
// Por isso os métodos deixam a SQLException subir: o ErvaDAOJdbc desfaz tudo se algo falhar.
public class ContraindicacaoDAO {

    public void inserir(int idErva, Contraindicacao contraindicacao) throws SQLException {
        Connection conexao = ConexaoBanco.obterInstancia().obterConexao();
        String sql = "INSERT INTO contraindicacao (erva_id, descricao, grupo_risco) VALUES (?, ?, ?)";
        try (PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comando.setInt(1, idErva);
            comando.setString(2, contraindicacao.obterDescricao());
            comando.setString(3, contraindicacao.obterGrupoRisco());
            comando.executeUpdate();
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (chaves.next()) {
                    contraindicacao.definirId(chaves.getInt(1));
                }
            }
        }
    }

    public List<Contraindicacao> listarPorErva(int idErva) throws SQLException {
        Connection conexao = ConexaoBanco.obterInstancia().obterConexao();
        String sql = "SELECT id, descricao, grupo_risco FROM contraindicacao WHERE erva_id = ? ORDER BY id";
        List<Contraindicacao> contraindicacoes = new ArrayList<>();
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, idErva);
            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    Contraindicacao contraindicacao = new Contraindicacao(
                            resultado.getString("descricao"), resultado.getString("grupo_risco"));
                    contraindicacao.definirId(resultado.getInt("id"));
                    contraindicacoes.add(contraindicacao);
                }
            }
        }
        return contraindicacoes;
    }

    public void excluirPorErva(int idErva) throws SQLException {
        Connection conexao = ConexaoBanco.obterInstancia().obterConexao();
        try (PreparedStatement comando = conexao.prepareStatement(
                "DELETE FROM contraindicacao WHERE erva_id = ?")) {
            comando.setInt(1, idErva);
            comando.executeUpdate();
        }
    }
}
