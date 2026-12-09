package guiadaservas.visao;

import guiadaservas.bo.ErvaBO;
import guiadaservas.excecao.GuiaDasErvasException;
import guiadaservas.vo.Contraindicacao;
import guiadaservas.vo.Erva;
import guiadaservas.vo.Fornecedor;
import guiadaservas.vo.Sintoma;
import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

// A parte que o visitante mais usa: pesquisar por erva ou por sintoma, ler a ficha
// e ser redirecionado ao site de um fornecedor.
public class TelaConsulta {

    private Entrada entrada;
    private ErvaBO ervaBO;

    public TelaConsulta(Entrada entrada, ErvaBO ervaBO) {
        this.entrada = entrada;
        this.ervaBO = ervaBO;
    }

    public void pesquisarPorErva() {
        entrada.mostrarTitulo("PESQUISAR POR ERVA");
        String termo = entrada.lerTexto("Nome da erva (popular ou científico):");
        try {
            mostrarResultados(ervaBO.pesquisarPorErva(termo));
        } catch (GuiaDasErvasException e) {
            entrada.mostrarErro(e.getMessage());
        }
    }

    public void pesquisarPorSintoma() {
        entrada.mostrarTitulo("PESQUISAR POR SINTOMA");
        String termo = entrada.lerTexto("Sintoma (por exemplo: cólica, enjoo):");
        try {
            mostrarResultados(ervaBO.pesquisarPorSintoma(termo));
        } catch (GuiaDasErvasException e) {
            entrada.mostrarErro(e.getMessage());
        }
    }

    public void listarTodas() {
        entrada.mostrarTitulo("TODAS AS ERVAS");
        List<Erva> ervas = ervaBO.listarTodas();
        if (ervas.isEmpty()) {
            System.out.println("Ainda não há ervas cadastradas.");
            return;
        }
        mostrarResultados(ervas);
    }

    // Lista as ervas numeradas e deixa a pessoa abrir a ficha de qualquer uma, quantas vezes quiser.
    private void mostrarResultados(List<Erva> ervas) {
        System.out.println(ervas.size() + " erva(s) encontrada(s):");
        for (int i = 0; i < ervas.size(); i++) {
            Erva erva = ervas.get(i);
            System.out.println((i + 1) + " - " + erva.obterNomePopular()
                    + " (" + erva.obterNomeCientifico() + ")");
        }

        while (true) {
            int escolha = entrada.lerNumero("Número da erva para ver a ficha (0 para voltar):");
            if (escolha == 0) {
                return;
            }
            if (escolha < 1 || escolha > ervas.size()) {
                entrada.mostrarErro("Número fora da lista.");
                continue;
            }
            Erva erva = ervas.get(escolha - 1);
            mostrarFicha(erva);
            mostrarFornecedores(erva);
        }
    }

    private void mostrarFicha(Erva erva) {
        System.out.println();
        System.out.println("== " + erva.obterNomePopular() + " (" + erva.obterNomeCientifico() + ") ==");
        System.out.println("Para que serve: " + erva.obterFuncao());
        if (!erva.obterUsoTradicional().isBlank()) {
            System.out.println("Uso tradicional: " + erva.obterUsoTradicional());
        }

        StringBuilder sintomas = new StringBuilder();
        for (Sintoma sintoma : erva.obterSintomas()) {
            if (sintomas.length() > 0) {
                sintomas.append(", ");
            }
            sintomas.append(sintoma.obterNome());
        }
        System.out.println("Indicada para: " + sintomas);

        System.out.println("Modo de preparo: " + erva.obterModoPreparo());
        System.out.println("Modo de uso: " + erva.obterModoUso());
        for (Contraindicacao contraindicacao : erva.obterContraindicacoes()) {
            System.out.println("Atenção (" + contraindicacao.obterGrupoRisco() + "): "
                    + contraindicacao.obterDescricao());
        }
        System.out.println("Foto: " + erva.obterCaminhoFoto());
        System.out.println("Referência científica: " + erva.obterReferenciaCientifica());
    }

    // Depois da ficha, mostra onde encontrar a erva e redireciona para o fornecedor escolhido.
    private void mostrarFornecedores(Erva erva) {
        List<Fornecedor> fornecedores;
        try {
            fornecedores = ervaBO.obterFornecedores(erva.obterId());
        } catch (GuiaDasErvasException e) {
            entrada.mostrarErro(e.getMessage());
            return;
        }

        if (fornecedores.isEmpty()) {
            System.out.println("\nAinda não há fornecedor cadastrado para esta erva.");
            return;
        }

        System.out.println("\nOnde encontrar esta erva:");
        for (int i = 0; i < fornecedores.size(); i++) {
            Fornecedor fornecedor = fornecedores.get(i);
            System.out.println((i + 1) + " - " + fornecedor.obterNome() + " (" + fornecedor.obterCidade() + ")");
        }

        while (true) {
            int escolha = entrada.lerNumero("Número do fornecedor para ir ao contato (0 para voltar):");
            if (escolha == 0) {
                return;
            }
            if (escolha < 1 || escolha > fornecedores.size()) {
                entrada.mostrarErro("Número fora da lista.");
                continue;
            }
            irParaFornecedor(fornecedores.get(escolha - 1));
        }
    }

    private void irParaFornecedor(Fornecedor fornecedor) {
        System.out.println("Fornecedor: " + fornecedor.obterNome());
        if (!fornecedor.obterTelefone().isBlank()) {
            System.out.println("Telefone: " + fornecedor.obterTelefone());
        }
        if (fornecedor.obterSite().isBlank()) {
            System.out.println("Este fornecedor não tem site. Fale com ele pelo telefone.");
            return;
        }
        System.out.println("Redirecionando para: " + fornecedor.obterSite());
        abrirNoNavegador(fornecedor.obterSite());
    }

    // Tenta abrir o site no navegador. Se não der, o endereço já foi mostrado pra copiar e colar.
    private void abrirNoNavegador(String site) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(site));
                return;
            }
        } catch (IOException | URISyntaxException e) {
            // cai na mensagem abaixo
        }
        System.out.println("(Não consegui abrir o navegador sozinho. Copie o endereço acima e cole nele.)");
    }
}
