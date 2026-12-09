package guiadaservas.visao;

import guiadaservas.bo.UsuarioBO;
import guiadaservas.excecao.ErroPersistenciaException;
import guiadaservas.excecao.GuiaDasErvasException;
import guiadaservas.vo.Usuario;

// Primeira tela: entrar com e-mail e senha ou criar uma conta de visitante.
// Depois do login, mostra o menu do usuário (o Administrador ganha a opção de administração).
public class TelaInicial {

    private Entrada entrada;
    private UsuarioBO usuarioBO;
    private TelaConsulta telaConsulta;
    private TelaAdministracao telaAdministracao;

    public TelaInicial(Entrada entrada, UsuarioBO usuarioBO, TelaConsulta telaConsulta,
                       TelaAdministracao telaAdministracao) {
        this.entrada = entrada;
        this.usuarioBO = usuarioBO;
        this.telaConsulta = telaConsulta;
        this.telaAdministracao = telaAdministracao;
    }

    public void iniciar() {
        boolean continuar = true;
        while (continuar) {
            entrada.mostrarTitulo("GUIA DAS ERVAS");
            System.out.println("1 - Entrar");
            System.out.println("2 - Criar conta");
            System.out.println("0 - Sair");

            int opcao = entrada.lerNumero("Escolha:");
            try {
                switch (opcao) {
                    case 1 -> entrar();
                    case 2 -> criarConta();
                    case 0 -> continuar = false;
                    default -> entrada.mostrarErro("Opção inválida.");
                }
            } catch (ErroPersistenciaException e) {
                avisarProblemaNoBanco(e);
            }
        }
        System.out.println("Até logo!");
    }

    private void entrar() {
        String email = entrada.lerTexto("E-mail:");
        String senha = entrada.lerTexto("Senha:");
        try {
            Usuario usuario = usuarioBO.autenticar(email, senha);
            abrirMenuDoUsuario(usuario);
        } catch (GuiaDasErvasException e) {
            entrada.mostrarErro(e.getMessage());
        }
    }

    private void criarConta() {
        entrada.mostrarTitulo("CRIAR CONTA");
        String nome = entrada.lerTexto("Nome:");
        String email = entrada.lerTexto("E-mail:");
        String senha = entrada.lerTexto("Senha (mínimo 6 caracteres):");
        try {
            usuarioBO.criarConta(nome, email, senha);
            entrada.mostrarSucesso("Conta criada! Agora é só entrar com o seu e-mail e senha.");
        } catch (GuiaDasErvasException e) {
            entrada.mostrarErro(e.getMessage());
        }
    }

    private void abrirMenuDoUsuario(Usuario usuario) {
        boolean continuar = true;
        while (continuar) {
            entrada.mostrarTitulo("MENU - " + usuario.obterNome() + " (" + usuario.obterPerfil() + ")");
            System.out.println("1 - Pesquisar por erva");
            System.out.println("2 - Pesquisar por sintoma");
            System.out.println("3 - Ver todas as ervas");
            // Quem decide se mostra a administração é o próprio usuário (polimorfismo).
            if (usuario.podeGerenciarCadastros()) {
                System.out.println("4 - Administração");
            }
            System.out.println("0 - Sair da conta");

            int opcao = entrada.lerNumero("Escolha:");
            try {
                switch (opcao) {
                    case 1 -> telaConsulta.pesquisarPorErva();
                    case 2 -> telaConsulta.pesquisarPorSintoma();
                    case 3 -> telaConsulta.listarTodas();
                    case 4 -> {
                        if (usuario.podeGerenciarCadastros()) {
                            telaAdministracao.abrir(usuario);
                        } else {
                            entrada.mostrarErro("Opção inválida.");
                        }
                    }
                    case 0 -> continuar = false;
                    default -> entrada.mostrarErro("Opção inválida.");
                }
            } catch (ErroPersistenciaException e) {
                avisarProblemaNoBanco(e);
            }
        }
    }

    // Falha de banco (MySQL caiu, por exemplo) não derruba o programa: avisa e volta ao menu.
    private void avisarProblemaNoBanco(ErroPersistenciaException e) {
        entrada.mostrarErro("Problema com o banco de dados: " + e.getMessage());
        if (e.getCause() != null) {
            entrada.mostrarErro("Detalhe: " + e.getCause().getMessage());
        }
    }
}
