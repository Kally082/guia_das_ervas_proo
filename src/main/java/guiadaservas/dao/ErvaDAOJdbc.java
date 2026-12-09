package guiadaservas.dao;

import guiadaservas.excecao.ErroPersistenciaException;
import guiadaservas.vo.Contraindicacao;
import guiadaservas.vo.Erva;
import guiadaservas.vo.Fornecedor;
import guiadaservas.vo.Sintoma;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// ErvaDAO que guarda as ervas no MySQL. Uma erva mexe em várias tabelas (erva, contraindicacao,
// erva_sintoma e erva_fornecedor), então inserir, atualizar e excluir rodam numa transação:
// ou grava tudo, ou não grava nada.
public class ErvaDAOJdbc implements ErvaDAO {

    private static final String COLUNAS = "id, nome_popular, nome_cientifico, funcao, uso_tradicional, "
            + "modo_preparo, modo_uso, caminho_foto, referencia_cientifica";

    private ContraindicacaoDAO contraindicacaoDAO = new ContraindicacaoDAO();

    @Override
    public Erva inserir(Erva erva) {
        Connection conexao = conexao();
        String sql = "INSERT INTO erva (nome_popular, nome_cientifico, funcao, uso_tradicional, "
                + "modo_preparo, modo_uso, caminho_foto, referencia_cientifica) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            conexao.setAutoCommit(false);
            try (PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                preencherCampos(comando, erva);
                comando.executeUpdate();
                try (ResultSet chaves = comando.getGeneratedKeys()) {
                    if (chaves.next()) {
                        erva.definirId(chaves.getInt(1));
                    }
                }
            }
            gravarRelacionamentos(conexao, erva);
            conexao.commit();
            return erva;
        } catch (SQLException e) {
            desfazer(conexao);
            erva.definirId(0);
            throw new ErroPersistenciaException("Erro ao salvar a erva.", e);
        } finally {
            voltarAoModoAutomatico(conexao);
        }
    }

    @Override
    public Erva buscarPorId(int id) {
        String sql = "SELECT " + COLUNAS + " FROM erva WHERE id = ?";
        try {
            Erva erva = null;
            try (PreparedStatement comando = conexao().prepareStatement(sql)) {
                comando.setInt(1, id);
                try (ResultSet resultado = comando.executeQuery()) {
                    if (resultado.next()) {
                        erva = montarErva(resultado);
                    }
                }
            }
            if (erva != null) {
                carregarRelacionamentos(erva);
            }
            return erva;
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao buscar a erva.", e);
        }
    }

    @Override
    public List<Erva> listarTodas() {
        String sql = "SELECT " + COLUNAS + " FROM erva ORDER BY id";
        try {
            List<Erva> ervas = new ArrayList<>();
            try (PreparedStatement comando = conexao().prepareStatement(sql);
                 ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    ervas.add(montarErva(resultado));
                }
            }
            for (Erva erva : ervas) {
                carregarRelacionamentos(erva);
            }
            return ervas;
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao listar as ervas.", e);
        }
    }

    // Atualiza os campos da erva e refaz as ligações (contraindicações, sintomas e fornecedores).
    @Override
    public boolean atualizar(Erva ervaAtualizada) {
        Connection conexao = conexao();
        String sql = "UPDATE erva SET nome_popular = ?, nome_cientifico = ?, funcao = ?, uso_tradicional = ?, "
                + "modo_preparo = ?, modo_uso = ?, caminho_foto = ?, referencia_cientifica = ? WHERE id = ?";
        try {
            conexao.setAutoCommit(false);
            int linhas;
            try (PreparedStatement comando = conexao.prepareStatement(sql)) {
                preencherCampos(comando, ervaAtualizada);
                comando.setInt(9, ervaAtualizada.obterId());
                linhas = comando.executeUpdate();
            }
            if (linhas == 0) {
                conexao.rollback();
                return false;
            }
            apagarRelacionamentos(conexao, ervaAtualizada.obterId());
            gravarRelacionamentos(conexao, ervaAtualizada);
            conexao.commit();
            return true;
        } catch (SQLException e) {
            desfazer(conexao);
            throw new ErroPersistenciaException("Erro ao atualizar a erva.", e);
        } finally {
            voltarAoModoAutomatico(conexao);
        }
    }

    // As contraindicações e as ligações com sintomas e fornecedores somem junto (ON DELETE CASCADE).
    @Override
    public boolean excluir(int id) {
        try (PreparedStatement comando = conexao().prepareStatement("DELETE FROM erva WHERE id = ?")) {
            comando.setInt(1, id);
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao excluir a erva.", e);
        }
    }

    // A busca ignora acento e maiúscula porque o banco usa a collation utf8mb4_unicode_ci.
    @Override
    public List<Erva> buscarPorNome(String termo) {
        String sql = "SELECT id FROM erva WHERE nome_popular LIKE ? ESCAPE '!' "
                + "OR nome_cientifico LIKE ? ESCAPE '!' ORDER BY id";
        String padrao = "%" + escaparCuringas(termo.trim()) + "%";
        try (PreparedStatement comando = conexao().prepareStatement(sql)) {
            comando.setString(1, padrao);
            comando.setString(2, padrao);
            return buscarErvasPelosIds(comando);
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao pesquisar ervas pelo nome.", e);
        }
    }

    @Override
    public List<Erva> buscarPorSintoma(String termo) {
        String sql = "SELECT DISTINCT e.id FROM erva e "
                + "JOIN erva_sintoma es ON es.erva_id = e.id "
                + "JOIN sintoma s ON s.id = es.sintoma_id "
                + "WHERE s.nome LIKE ? ESCAPE '!' ORDER BY e.id";
        try (PreparedStatement comando = conexao().prepareStatement(sql)) {
            comando.setString(1, "%" + escaparCuringas(termo.trim()) + "%");
            return buscarErvasPelosIds(comando);
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao pesquisar ervas pelo sintoma.", e);
        }
    }

    @Override
    public boolean existeNomeCientifico(String nomeCientifico, int idIgnorado) {
        String sql = "SELECT COUNT(*) FROM erva WHERE nome_cientifico = ? AND id <> ?";
        try (PreparedStatement comando = conexao().prepareStatement(sql)) {
            comando.setString(1, nomeCientifico.trim());
            comando.setInt(2, idIgnorado);
            try (ResultSet resultado = comando.executeQuery()) {
                resultado.next();
                return resultado.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao verificar o nome científico.", e);
        }
    }

    // Roda uma consulta que devolve só ids e carrega cada erva completa (com as ligações).
    private List<Erva> buscarErvasPelosIds(PreparedStatement consulta) throws SQLException {
        List<Integer> ids = new ArrayList<>();
        try (ResultSet resultado = consulta.executeQuery()) {
            while (resultado.next()) {
                ids.add(resultado.getInt(1));
            }
        }
        List<Erva> ervas = new ArrayList<>();
        for (int id : ids) {
            ervas.add(buscarPorId(id));
        }
        return ervas;
    }

    private void gravarRelacionamentos(Connection conexao, Erva erva) throws SQLException {
        for (Contraindicacao contraindicacao : erva.obterContraindicacoes()) {
            contraindicacaoDAO.inserir(erva.obterId(), contraindicacao);
        }
        try (PreparedStatement comando = conexao.prepareStatement(
                "INSERT INTO erva_sintoma (erva_id, sintoma_id) VALUES (?, ?)")) {
            for (Sintoma sintoma : erva.obterSintomas()) {
                comando.setInt(1, erva.obterId());
                comando.setInt(2, sintoma.obterId());
                comando.executeUpdate();
            }
        }
        try (PreparedStatement comando = conexao.prepareStatement(
                "INSERT INTO erva_fornecedor (erva_id, fornecedor_id) VALUES (?, ?)")) {
            for (Fornecedor fornecedor : erva.obterFornecedores()) {
                comando.setInt(1, erva.obterId());
                comando.setInt(2, fornecedor.obterId());
                comando.executeUpdate();
            }
        }
    }

    private void apagarRelacionamentos(Connection conexao, int idErva) throws SQLException {
        contraindicacaoDAO.excluirPorErva(idErva);
        try (PreparedStatement comando = conexao.prepareStatement("DELETE FROM erva_sintoma WHERE erva_id = ?")) {
            comando.setInt(1, idErva);
            comando.executeUpdate();
        }
        try (PreparedStatement comando = conexao.prepareStatement(
                "DELETE FROM erva_fornecedor WHERE erva_id = ?")) {
            comando.setInt(1, idErva);
            comando.executeUpdate();
        }
    }

    private void carregarRelacionamentos(Erva erva) throws SQLException {
        Connection conexao = conexao();

        for (Contraindicacao contraindicacao : contraindicacaoDAO.listarPorErva(erva.obterId())) {
            erva.adicionarContraindicacao(contraindicacao);
        }

        String sqlSintomas = "SELECT s.id, s.nome, s.descricao FROM sintoma s "
                + "JOIN erva_sintoma es ON es.sintoma_id = s.id WHERE es.erva_id = ? ORDER BY s.id";
        try (PreparedStatement comando = conexao.prepareStatement(sqlSintomas)) {
            comando.setInt(1, erva.obterId());
            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    Sintoma sintoma = new Sintoma(resultado.getString("nome"), resultado.getString("descricao"));
                    sintoma.definirId(resultado.getInt("id"));
                    erva.adicionarSintoma(sintoma);
                }
            }
        }

        String sqlFornecedores = "SELECT f.id, f.nome, f.telefone, f.site, f.cidade FROM fornecedor f "
                + "JOIN erva_fornecedor ef ON ef.fornecedor_id = f.id WHERE ef.erva_id = ? ORDER BY f.id";
        try (PreparedStatement comando = conexao.prepareStatement(sqlFornecedores)) {
            comando.setInt(1, erva.obterId());
            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    Fornecedor fornecedor = new Fornecedor(resultado.getString("nome"),
                            resultado.getString("telefone"), resultado.getString("site"),
                            resultado.getString("cidade"));
                    fornecedor.definirId(resultado.getInt("id"));
                    erva.adicionarFornecedor(fornecedor);
                }
            }
        }
    }

    private void preencherCampos(PreparedStatement comando, Erva erva) throws SQLException {
        comando.setString(1, erva.obterNomePopular());
        comando.setString(2, erva.obterNomeCientifico());
        comando.setString(3, erva.obterFuncao());
        comando.setString(4, textoOuVazio(erva.obterUsoTradicional()));
        comando.setString(5, erva.obterModoPreparo());
        comando.setString(6, erva.obterModoUso());
        comando.setString(7, erva.obterCaminhoFoto());
        comando.setString(8, erva.obterReferenciaCientifica());
    }

    private Erva montarErva(ResultSet resultado) throws SQLException {
        Erva erva = new Erva(
                resultado.getString("nome_popular"),
                resultado.getString("nome_cientifico"),
                resultado.getString("funcao"),
                resultado.getString("uso_tradicional"),
                resultado.getString("modo_preparo"),
                resultado.getString("modo_uso"),
                resultado.getString("caminho_foto"),
                resultado.getString("referencia_cientifica"));
        erva.definirId(resultado.getInt("id"));
        return erva;
    }

    // No LIKE, % e _ são curingas. Aqui eles viram texto comum, usando ! como escape.
    private String escaparCuringas(String texto) {
        return texto.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }

    private void desfazer(Connection conexao) {
        try {
            conexao.rollback();
        } catch (SQLException e) {
            // se nem o rollback funcionou, a conexão está com problema e será refeita na próxima chamada
        }
    }

    private void voltarAoModoAutomatico(Connection conexao) {
        try {
            conexao.setAutoCommit(true);
        } catch (SQLException e) {
            // idem: a próxima chamada ao ConexaoBanco abre uma conexão nova
        }
    }

    private Connection conexao() {
        return ConexaoBanco.obterInstancia().obterConexao();
    }

    private String textoOuVazio(String texto) {
        return texto == null ? "" : texto;
    }
}
