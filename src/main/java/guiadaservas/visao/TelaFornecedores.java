package guiadaservas.visao;

import guiadaservas.bo.ErvaBO;
import guiadaservas.bo.FornecedorBO;
import guiadaservas.excecao.GuiaDasErvasException;
import guiadaservas.vo.Erva;
import guiadaservas.vo.Fornecedor;
import java.util.List;

// Administração dos fornecedores: cadastrar, listar, editar, excluir e ligar a uma erva.
public class TelaFornecedores {

    private Entrada entrada;
    private FornecedorBO fornecedorBO;
    private ErvaBO ervaBO;

    public TelaFornecedores(Entrada entrada, FornecedorBO fornecedorBO, ErvaBO ervaBO) {
        this.entrada = entrada;
        this.fornecedorBO = fornecedorBO;
        this.ervaBO = ervaBO;
    }

    public void abrir() {
        boolean continuar = true;
        while (continuar) {
            entrada.mostrarTitulo("ADMINISTRAÇÃO > FORNECEDORES");
            System.out.println("1 - Cadastrar fornecedor");
            System.out.println("2 - Listar fornecedores");
            System.out.println("3 - Editar fornecedor");
            System.out.println("4 - Excluir fornecedor");
            System.out.println("5 - Ligar fornecedor a uma erva");
            System.out.println("0 - Voltar");

            int opcao = entrada.lerNumero("Escolha:");
            switch (opcao) {
                case 1 -> cadastrar();
                case 2 -> listar();
                case 3 -> editar();
                case 4 -> excluir();
                case 5 -> ligarAUmaErva();
                case 0 -> continuar = false;
                default -> entrada.mostrarErro("Opção inválida.");
            }
        }
    }

    private void cadastrar() {
        entrada.mostrarTitulo("CADASTRAR FORNECEDOR");
        String nome = entrada.lerTexto("Nome:");
        String telefone = entrada.lerTexto("Telefone (opcional se tiver site):");
        String site = entrada.lerTexto("Site, começando com http:// ou https:// (opcional se tiver telefone):");
        String cidade = entrada.lerTexto("Cidade:");
        try {
            Fornecedor salvo = fornecedorBO.cadastrar(new Fornecedor(nome, telefone, site, cidade));
            entrada.mostrarSucesso("Fornecedor cadastrado com o id " + salvo.obterId() + ".");
        } catch (GuiaDasErvasException e) {
            entrada.mostrarErro(e.getMessage());
        }
    }

    private boolean listar() {
        List<Fornecedor> fornecedores = fornecedorBO.listarTodos();
        if (fornecedores.isEmpty()) {
            System.out.println("Nenhum fornecedor cadastrado.");
            return false;
        }
        for (Fornecedor fornecedor : fornecedores) {
            System.out.println("[" + fornecedor.obterId() + "] " + fornecedor.obterNome()
                    + " (" + fornecedor.obterCidade() + ")");
        }
        return true;
    }

    private void editar() {
        if (!listar()) {
            return;
        }
        int id = entrada.lerNumero("Id do fornecedor para editar (0 para voltar):");
        if (id == 0) {
            return;
        }
        try {
            Fornecedor atual = fornecedorBO.buscarPorId(id);
            System.out.println("Aperte Enter para manter o valor atual.");
            String nome = entrada.lerTextoOuManter("Nome", atual.obterNome());
            String telefone = entrada.lerTextoOuManter("Telefone", atual.obterTelefone());
            String site = entrada.lerTextoOuManter("Site", atual.obterSite());
            String cidade = entrada.lerTextoOuManter("Cidade", atual.obterCidade());

            Fornecedor novo = new Fornecedor(nome, telefone, site, cidade);
            novo.definirId(atual.obterId());
            fornecedorBO.atualizar(novo);
            entrada.mostrarSucesso("Fornecedor atualizado.");
        } catch (GuiaDasErvasException e) {
            entrada.mostrarErro(e.getMessage());
        }
    }

    private void excluir() {
        if (!listar()) {
            return;
        }
        int id = entrada.lerNumero("Id do fornecedor para excluir (0 para voltar):");
        if (id == 0) {
            return;
        }
        if (!entrada.confirmar("Tem certeza que quer excluir este fornecedor?")) {
            return;
        }
        try {
            fornecedorBO.excluir(id);
            entrada.mostrarSucesso("Fornecedor excluído.");
        } catch (GuiaDasErvasException e) {
            entrada.mostrarErro(e.getMessage());
        }
    }

    private void ligarAUmaErva() {
        if (!listar()) {
            return;
        }
        int idFornecedor = entrada.lerNumero("Id do fornecedor (0 para voltar):");
        if (idFornecedor == 0) {
            return;
        }

        List<Erva> ervas = ervaBO.listarTodas();
        if (ervas.isEmpty()) {
            System.out.println("Nenhuma erva cadastrada.");
            return;
        }
        for (Erva erva : ervas) {
            System.out.println("[" + erva.obterId() + "] " + erva.obterNomePopular());
        }
        int idErva = entrada.lerNumero("Id da erva (0 para voltar):");
        if (idErva == 0) {
            return;
        }

        try {
            fornecedorBO.relacionarComErva(idFornecedor, idErva);
            entrada.mostrarSucesso("Fornecedor ligado à erva.");
        } catch (GuiaDasErvasException e) {
            entrada.mostrarErro(e.getMessage());
        }
    }
}
