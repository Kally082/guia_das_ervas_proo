package guiadaservas.dao;

import guiadaservas.excecao.ErroPersistenciaException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// Singleton: só existe uma ConexaoBanco no sistema. Ela lê a configuração uma vez
// (config/banco.properties) e guarda uma única conexão com o MySQL, que todos os DAOs
// reaproveitam. Assim não ficam conexões duplicadas abertas e a senha fica num lugar só.
public class ConexaoBanco {

    private static final String ARQUIVO_PADRAO = "config/banco.properties";

    private static ConexaoBanco instancia;

    private Properties configuracao;
    private String nomeDoBanco;
    private Connection conexao;

    // Construtor privado: ninguém de fora consegue criar outra ConexaoBanco.
    private ConexaoBanco() {
        carregarConfiguracao();
    }

    public static synchronized ConexaoBanco obterInstancia() {
        if (instancia == null) {
            instancia = new ConexaoBanco();
        }
        return instancia;
    }

    public synchronized Connection obterConexao() {
        try {
            if (conexao == null || conexao.isClosed() || !conexao.isValid(2)) {
                conexao = DriverManager.getConnection(montarUrl(), configuracao.getProperty("usuario"),
                        configuracao.getProperty("senha", ""));
            }
            return conexao;
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Falha na conexão: " + e.getMessage(), e);
        }
    }

    public String obterNomeDoBanco() {
        return nomeDoBanco;
    }

    public synchronized void fechar() {
        try {
            if (conexao != null && !conexao.isClosed()) {
                conexao.close();
            }
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao fechar a conexão com o MySQL.", e);
        }
    }

    // Os testes de DAO rodam com -Dguiadaservas.teste=true (configurado no pom.xml) e usam
    // o banco de teste, para nunca mexer nos dados de verdade.
    private void carregarConfiguracao() {
        String arquivo = System.getProperty("guiadaservas.config", ARQUIVO_PADRAO);
        Path caminho = Path.of(arquivo);
        if (!Files.exists(caminho)) {
            throw new ErroPersistenciaException("Arquivo de configuração não encontrado: " + arquivo
                    + ". Copie config/banco.properties.exemplo para config/banco.properties e preencha.");
        }

        configuracao = new Properties();
        try (InputStream entrada = Files.newInputStream(caminho)) {
            configuracao.load(entrada);
        } catch (IOException e) {
            throw new ErroPersistenciaException("Não foi possível ler o arquivo " + arquivo + ".", e);
        }

        boolean modoDeTeste = Boolean.getBoolean("guiadaservas.teste");
        nomeDoBanco = configuracao.getProperty(modoDeTeste ? "bancoTeste" : "banco");
        if (nomeDoBanco == null || nomeDoBanco.isBlank()) {
            throw new ErroPersistenciaException("O arquivo " + arquivo + " precisa ter a chave "
                    + (modoDeTeste ? "bancoTeste" : "banco") + ".");
        }
    }

    private String montarUrl() {
        String servidor = configuracao.getProperty("servidor", "localhost");
        String porta = configuracao.getProperty("porta", "3306");
        return "jdbc:mysql://" + servidor + ":" + porta + "/" + nomeDoBanco
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8";
    }
}
