package guiadaservas.dao;

import guiadaservas.excecao.ErroPersistenciaException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

// Ajuda dos testes de DAO: confere se o banco de teste está acessível e limpa as tabelas antes de cada teste.
// Se o MySQL não estiver ligado ou configurado, os testes de DAO são pulados (não falham).
class BancoDeTeste {

    private static final String[] TABELAS = {
            "erva_fornecedor", "erva_sintoma", "contraindicacao", "erva", "sintoma", "fornecedor", "usuario"};

    private BancoDeTeste() {
    }

    static boolean disponivel() {
        try {
            ConexaoBanco banco = ConexaoBanco.obterInstancia();
            banco.obterConexao();
            // Trava de segurança: nunca limpa um banco que não termina com _teste.
            return banco.obterNomeDoBanco().endsWith("_teste");
        } catch (ErroPersistenciaException e) {
            return false;
        }
    }

    static void limpar() {
        Connection conexao = ConexaoBanco.obterInstancia().obterConexao();
        try (Statement comando = conexao.createStatement()) {
            comando.execute("SET FOREIGN_KEY_CHECKS = 0");
            for (String tabela : TABELAS) {
                comando.execute("TRUNCATE TABLE " + tabela);
            }
            comando.execute("SET FOREIGN_KEY_CHECKS = 1");
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao limpar o banco de teste.", e);
        }
    }
}
