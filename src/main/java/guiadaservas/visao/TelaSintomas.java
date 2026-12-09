package guiadaservas.visao;

import guiadaservas.bo.ErvaBO;
import guiadaservas.bo.SintomaBO;
import guiadaservas.excecao.GuiaDasErvasException;
import guiadaservas.vo.Erva;
import guiadaservas.vo.Sintoma;
import java.util.List;

// Administração dos sintomas: cadastrar, listar, editar, excluir e ligar a uma erva.
public class TelaSintomas {

    private Entrada entrada;
    private SintomaBO sintomaBO;
    private ErvaBO ervaBO;

    public TelaSintomas(Entrada entrada, SintomaBO sintomaBO, ErvaBO ervaBO) {
        this.entrada = entrada;
        this.sintomaBO = sintomaBO;
        this.ervaBO = ervaBO;
    }

    public void abrir() {
        boolean continuar = true;
        while (continuar) {
            entrada.mostrarTitulo("ADMINISTRAÇÃO > SINTOMAS");
            System.out.println("1 - Cadastrar sintoma");
            System.out.println("2 - Listar sintomas");
            System.out.println("3 - Editar sintoma");
            System.out.println("4 - Excluir sintoma");
            System.out.println("5 - Ligar sintoma a uma erva");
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
        entrada.mostrarTitulo("CADASTRAR SINTOMA");
        String nome = entrada.lerTexto("Nome do sintoma:");
        String descricao = entrada.lerTexto("Descrição:");
        try {
            Sintoma salvo = sintomaBO.cadastrar(new Sintoma(nome, descricao));
            entrada.mostrarSucesso("Sintoma cadastrado com o id " + salvo.obterId() + ".");
        } catch (GuiaDasErvasException e) {
            entrada.mostrarErro(e.getMessage());
        }
    }

    private boolean listar() {
        List<Sintoma> sintomas = sintomaBO.listarTodos();
        if (sintomas.isEmpty()) {
            System.out.println("Nenhum sintoma cadastrado.");
            return false;
        }
        for (Sintoma sintoma : sintomas) {
            System.out.println("[" + sintoma.obterId() + "] " + sintoma.obterNome());
        }
        return true;
    }

    private void editar() {
        if (!listar()) {
            return;
        }
        int id = entrada.lerNumero("Id do sintoma para editar (0 para voltar):");
        if (id == 0) {
            return;
        }
        try {
            Sintoma atual = sintomaBO.buscarPorId(id);
            System.out.println("Aperte Enter para manter o valor atual.");
            String nome = entrada.lerTextoOuManter("Nome", atual.obterNome());
            String descricao = entrada.lerTextoOuManter("Descrição", atual.obterDescricao());

            Sintoma novo = new Sintoma(nome, descricao);
            novo.definirId(atual.obterId());
            sintomaBO.atualizar(novo);
            entrada.mostrarSucesso("Sintoma atualizado.");
        } catch (GuiaDasErvasException e) {
            entrada.mostrarErro(e.getMessage());
        }
    }

    private void excluir() {
        if (!listar()) {
            return;
        }
        int id = entrada.lerNumero("Id do sintoma para excluir (0 para voltar):");
        if (id == 0) {
            return;
        }
        if (!entrada.confirmar("Tem certeza que quer excluir este sintoma?")) {
            return;
        }
        try {
            sintomaBO.excluir(id);
            entrada.mostrarSucesso("Sintoma excluído.");
        } catch (GuiaDasErvasException e) {
            entrada.mostrarErro(e.getMessage());
        }
    }

    private void ligarAUmaErva() {
        if (!listar()) {
            return;
        }
        int idSintoma = entrada.lerNumero("Id do sintoma (0 para voltar):");
        if (idSintoma == 0) {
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
            sintomaBO.relacionarComErva(idSintoma, idErva);
            entrada.mostrarSucesso("Sintoma ligado à erva.");
        } catch (GuiaDasErvasException e) {
            entrada.mostrarErro(e.getMessage());
        }
    }
}
