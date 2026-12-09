package guiadaservas.visao;

import guiadaservas.bo.ErvaBO;
import guiadaservas.bo.FornecedorBO;
import guiadaservas.bo.SintomaBO;
import guiadaservas.excecao.FornecedorNaoEncontradoException;
import guiadaservas.excecao.GuiaDasErvasException;
import guiadaservas.excecao.SintomaNaoEncontradoException;
import guiadaservas.vo.Contraindicacao;
import guiadaservas.vo.Erva;
import guiadaservas.vo.Fornecedor;
import guiadaservas.vo.Sintoma;
import java.util.List;

// Administração das ervas: cadastrar, listar, editar e excluir.
// Na edição, apertar Enter mantém o valor que já estava.
public class TelaErvas {

    private Entrada entrada;
    private ErvaBO ervaBO;
    private SintomaBO sintomaBO;
    private FornecedorBO fornecedorBO;

    public TelaErvas(Entrada entrada, ErvaBO ervaBO, SintomaBO sintomaBO, FornecedorBO fornecedorBO) {
        this.entrada = entrada;
        this.ervaBO = ervaBO;
        this.sintomaBO = sintomaBO;
        this.fornecedorBO = fornecedorBO;
    }

    public void abrir() {
        boolean continuar = true;
        while (continuar) {
            entrada.mostrarTitulo("ADMINISTRAÇÃO > ERVAS");
            System.out.println("1 - Cadastrar erva");
            System.out.println("2 - Listar ervas");
            System.out.println("3 - Editar erva");
            System.out.println("4 - Excluir erva");
            System.out.println("0 - Voltar");

            int opcao = entrada.lerNumero("Escolha:");
            switch (opcao) {
                case 1 -> cadastrar();
                case 2 -> listar();
                case 3 -> editar();
                case 4 -> excluir();
                case 0 -> continuar = false;
                default -> entrada.mostrarErro("Opção inválida.");
            }
        }
    }

    private void cadastrar() {
        entrada.mostrarTitulo("CADASTRAR ERVA");
        String nomePopular = entrada.lerTexto("Nome popular:");
        String nomeCientifico = entrada.lerTexto("Nome científico:");
        String funcao = entrada.lerTexto("Para que serve (função):");
        String usoTradicional = entrada.lerTexto("Uso tradicional:");
        String modoPreparo = entrada.lerTexto("Modo de preparo:");
        String modoUso = entrada.lerTexto("Modo de uso:");
        String caminhoFoto = entrada.lerTexto("Caminho da foto (ex.: imagens/camomila.jpg):");
        String referencia = entrada.lerTexto("Referência científica que comprova a eficácia:");

        Erva erva = new Erva(nomePopular, nomeCientifico, funcao, usoTradicional, modoPreparo, modoUso,
                caminhoFoto, referencia);
        lerContraindicacoes(erva);
        escolherSintomas(erva);
        escolherFornecedores(erva);

        try {
            Erva salva = ervaBO.cadastrar(erva);
            entrada.mostrarSucesso("Erva cadastrada com o id " + salva.obterId() + ".");
        } catch (GuiaDasErvasException e) {
            entrada.mostrarErro(e.getMessage() + " Nada foi salvo.");
        }
    }

    private void listar() {
        List<Erva> ervas = ervaBO.listarTodas();
        if (ervas.isEmpty()) {
            System.out.println("Nenhuma erva cadastrada.");
            return;
        }
        for (Erva erva : ervas) {
            System.out.println("[" + erva.obterId() + "] " + erva.obterNomePopular()
                    + " (" + erva.obterNomeCientifico() + ")");
        }
    }

    private void editar() {
        if (ervaBO.listarTodas().isEmpty()) {
            System.out.println("Nenhuma erva cadastrada.");
            return;
        }
        listar();
        int id = entrada.lerNumero("Id da erva para editar (0 para voltar):");
        if (id == 0) {
            return;
        }

        try {
            Erva atual = ervaBO.buscarPorId(id);
            System.out.println("Aperte Enter para manter o valor atual.");
            String nomePopular = entrada.lerTextoOuManter("Nome popular", atual.obterNomePopular());
            String nomeCientifico = entrada.lerTextoOuManter("Nome científico", atual.obterNomeCientifico());
            String funcao = entrada.lerTextoOuManter("Para que serve", atual.obterFuncao());
            String usoTradicional = entrada.lerTextoOuManter("Uso tradicional", atual.obterUsoTradicional());
            String modoPreparo = entrada.lerTextoOuManter("Modo de preparo", atual.obterModoPreparo());
            String modoUso = entrada.lerTextoOuManter("Modo de uso", atual.obterModoUso());
            String caminhoFoto = entrada.lerTextoOuManter("Caminho da foto", atual.obterCaminhoFoto());
            String referencia = entrada.lerTextoOuManter("Referência científica",
                    atual.obterReferenciaCientifica());

            Erva nova = new Erva(nomePopular, nomeCientifico, funcao, usoTradicional, modoPreparo, modoUso,
                    caminhoFoto, referencia);
            nova.definirId(atual.obterId());

            // A erva nova começa com tudo o que a antiga já tinha ligado a ela.
            for (Contraindicacao contraindicacao : atual.obterContraindicacoes()) {
                nova.adicionarContraindicacao(contraindicacao);
            }
            for (Sintoma sintoma : atual.obterSintomas()) {
                nova.adicionarSintoma(sintoma);
            }
            for (Fornecedor fornecedor : atual.obterFornecedores()) {
                nova.adicionarFornecedor(fornecedor);
            }

            if (entrada.confirmar("Adicionar mais contraindicações?")) {
                lerContraindicacoes(nova);
            }
            if (entrada.confirmar("Ligar mais sintomas?")) {
                escolherSintomas(nova);
            }
            if (entrada.confirmar("Ligar mais fornecedores?")) {
                escolherFornecedores(nova);
            }

            ervaBO.atualizar(nova);
            entrada.mostrarSucesso("Erva atualizada.");
        } catch (GuiaDasErvasException e) {
            entrada.mostrarErro(e.getMessage() + " Nada foi alterado.");
        }
    }

    private void excluir() {
        if (ervaBO.listarTodas().isEmpty()) {
            System.out.println("Nenhuma erva cadastrada.");
            return;
        }
        listar();
        int id = entrada.lerNumero("Id da erva para excluir (0 para voltar):");
        if (id == 0) {
            return;
        }
        if (!entrada.confirmar("Tem certeza que quer excluir esta erva?")) {
            return;
        }
        try {
            ervaBO.excluir(id);
            entrada.mostrarSucesso("Erva excluída.");
        } catch (GuiaDasErvasException e) {
            entrada.mostrarErro(e.getMessage());
        }
    }

    private void lerContraindicacoes(Erva erva) {
        System.out.println("Contraindicações: digite uma por vez e deixe em branco para terminar.");
        System.out.println("(Se não houver nenhuma conhecida, registre \"Sem contraindicações conhecidas\".)");
        while (true) {
            String descricao = entrada.lerTexto("Contraindicação:");
            if (descricao.isEmpty()) {
                return;
            }
            String grupoRisco = entrada.lerTexto("Grupo de risco:");
            erva.adicionarContraindicacao(new Contraindicacao(descricao, grupoRisco));
        }
    }

    private void escolherSintomas(Erva erva) {
        List<Sintoma> sintomas = sintomaBO.listarTodos();
        if (sintomas.isEmpty()) {
            System.out.println("Não há sintomas cadastrados. Cadastre em Administração > Sintomas.");
            return;
        }
        System.out.println("Sintomas disponíveis:");
        for (Sintoma sintoma : sintomas) {
            System.out.println("[" + sintoma.obterId() + "] " + sintoma.obterNome());
        }
        while (true) {
            int id = entrada.lerNumero("Id do sintoma para ligar à erva (0 para terminar):");
            if (id == 0) {
                return;
            }
            try {
                erva.adicionarSintoma(sintomaBO.buscarPorId(id));
                entrada.mostrarSucesso("Sintoma ligado.");
            } catch (SintomaNaoEncontradoException e) {
                entrada.mostrarErro(e.getMessage());
            }
        }
    }

    private void escolherFornecedores(Erva erva) {
        List<Fornecedor> fornecedores = fornecedorBO.listarTodos();
        if (fornecedores.isEmpty()) {
            System.out.println("Não há fornecedores cadastrados. Cadastre em Administração > Fornecedores.");
            return;
        }
        System.out.println("Fornecedores disponíveis:");
        for (Fornecedor fornecedor : fornecedores) {
            System.out.println("[" + fornecedor.obterId() + "] " + fornecedor.obterNome());
        }
        while (true) {
            int id = entrada.lerNumero("Id do fornecedor para ligar à erva (0 para terminar):");
            if (id == 0) {
                return;
            }
            try {
                erva.adicionarFornecedor(fornecedorBO.buscarPorId(id));
                entrada.mostrarSucesso("Fornecedor ligado.");
            } catch (FornecedorNaoEncontradoException e) {
                entrada.mostrarErro(e.getMessage());
            }
        }
    }
}
