package guiadaservas.visao;

import guiadaservas.bo.ErvaBO;
import guiadaservas.bo.FornecedorBO;
import guiadaservas.bo.SintomaBO;
import guiadaservas.bo.UsuarioBO;
import guiadaservas.dao.ConexaoBanco;
import guiadaservas.dao.ErvaDAO;
import guiadaservas.dao.ErvaDAOJdbc;
import guiadaservas.dao.ErvaDAOMemoria;
import guiadaservas.dao.FornecedorDAO;
import guiadaservas.dao.FornecedorDAOJdbc;
import guiadaservas.dao.FornecedorDAOMemoria;
import guiadaservas.dao.SintomaDAO;
import guiadaservas.dao.SintomaDAOJdbc;
import guiadaservas.dao.SintomaDAOMemoria;
import guiadaservas.dao.UsuarioDAO;
import guiadaservas.dao.UsuarioDAOJdbc;
import guiadaservas.dao.UsuarioDAOMemoria;
import guiadaservas.excecao.ErroPersistenciaException;
import guiadaservas.excecao.GuiaDasErvasException;
import java.io.IOException;
import java.util.NoSuchElementException;

// Ponto de partida do sistema: escolhe onde guardar os dados (MySQL ou memória), monta as camadas
// (DAO, BO e telas) e abre a tela inicial no terminal.
public class Principal {

    public static void main(String[] args) {
        boolean usandoBanco = conectarAoBanco();

        ErvaDAO ervaDAO;
        SintomaDAO sintomaDAO;
        FornecedorDAO fornecedorDAO;
        UsuarioDAO usuarioDAO;
        if (usandoBanco) {
            ervaDAO = new ErvaDAOJdbc();
            sintomaDAO = new SintomaDAOJdbc();
            fornecedorDAO = new FornecedorDAOJdbc();
            usuarioDAO = new UsuarioDAOJdbc();
        } else {
            ervaDAO = new ErvaDAOMemoria();
            sintomaDAO = new SintomaDAOMemoria();
            fornecedorDAO = new FornecedorDAOMemoria();
            usuarioDAO = new UsuarioDAOMemoria();
        }

        ErvaBO ervaBO = new ErvaBO(ervaDAO);
        SintomaBO sintomaBO = new SintomaBO(sintomaDAO, ervaDAO);
        FornecedorBO fornecedorBO = new FornecedorBO(fornecedorDAO, ervaDAO);
        UsuarioBO usuarioBO = new UsuarioBO(usuarioDAO);

        try {
            DadosDeExemplo.carregar(usuarioDAO, ervaBO, sintomaBO, fornecedorBO);
        } catch (IOException | GuiaDasErvasException | ErroPersistenciaException e) {
            System.out.println("Não foi possível carregar os dados de exemplo: " + e.getMessage());
        }

        Entrada entrada = new Entrada();
        TelaConsulta telaConsulta = new TelaConsulta(entrada, ervaBO);
        TelaAdministracao telaAdministracao = new TelaAdministracao(entrada,
                new TelaErvas(entrada, ervaBO, sintomaBO, fornecedorBO),
                new TelaSintomas(entrada, sintomaBO, ervaBO),
                new TelaFornecedores(entrada, fornecedorBO, ervaBO),
                new TelaUsuarios(entrada, usuarioBO));
        TelaInicial telaInicial = new TelaInicial(entrada, usuarioBO, telaConsulta, telaAdministracao);

        System.out.println("Para testar como administrador:");
        System.out.println("  e-mail: " + DadosDeExemplo.EMAIL_DO_ADMINISTRADOR);
        System.out.println("  senha:  " + DadosDeExemplo.SENHA_DO_ADMINISTRADOR);

        try {
            telaInicial.iniciar();
        } catch (NoSuchElementException e) {
            // A entrada do terminal acabou (por exemplo, Ctrl+Z ou Ctrl+D): encerra sem erro.
            System.out.println("\nEntrada encerrada. Até logo!");
        } finally {
            if (usandoBanco) {
                ConexaoBanco.obterInstancia().fechar();
            }
        }
    }

    // Tenta abrir a conexão com o MySQL. Se não der (MySQL desligado, senha errada, arquivo de
    // configuração faltando), avisa o motivo e segue só com dados em memória.
    private static boolean conectarAoBanco() {
        try {
            ConexaoBanco banco = ConexaoBanco.obterInstancia();
            banco.obterConexao();
            System.out.println("Conectado ao MySQL (banco \"" + banco.obterNomeDoBanco() + "\").");
            return true;
        } catch (ErroPersistenciaException e) {
            System.out.println("Não consegui usar o MySQL. " + e.getMessage());
            System.out.println("O sistema vai rodar só com dados em memória (eles somem ao fechar).");
            return false;
        }
    }
}
