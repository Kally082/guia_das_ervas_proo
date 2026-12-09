package guiadaservas.visao;

import guiadaservas.vo.Usuario;

// Menu do Administrador: daqui ele chega às telas de ervas, sintomas, fornecedores e usuários.
public class TelaAdministracao {

    private Entrada entrada;
    private TelaErvas telaErvas;
    private TelaSintomas telaSintomas;
    private TelaFornecedores telaFornecedores;
    private TelaUsuarios telaUsuarios;

    public TelaAdministracao(Entrada entrada, TelaErvas telaErvas, TelaSintomas telaSintomas,
                             TelaFornecedores telaFornecedores, TelaUsuarios telaUsuarios) {
        this.entrada = entrada;
        this.telaErvas = telaErvas;
        this.telaSintomas = telaSintomas;
        this.telaFornecedores = telaFornecedores;
        this.telaUsuarios = telaUsuarios;
    }

    public void abrir(Usuario administrador) {
        boolean continuar = true;
        while (continuar) {
            entrada.mostrarTitulo("ADMINISTRAÇÃO");
            System.out.println("1 - Ervas");
            System.out.println("2 - Sintomas");
            System.out.println("3 - Fornecedores");
            System.out.println("4 - Usuários");
            System.out.println("0 - Voltar");

            int opcao = entrada.lerNumero("Escolha:");
            switch (opcao) {
                case 1 -> telaErvas.abrir();
                case 2 -> telaSintomas.abrir();
                case 3 -> telaFornecedores.abrir();
                case 4 -> telaUsuarios.abrir(administrador);
                case 0 -> continuar = false;
                default -> entrada.mostrarErro("Opção inválida.");
            }
        }
    }
}
