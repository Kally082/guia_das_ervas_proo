package guiadaservas.visao;

import guiadaservas.bo.ErvaBO;
import guiadaservas.dao.ErvaDAO;
import guiadaservas.excecao.GuiaDasErvasException;
import guiadaservas.vo.Administrador;
import guiadaservas.vo.Contraindicacao;
import guiadaservas.vo.Erva;
import guiadaservas.vo.Fornecedor;
import guiadaservas.vo.Sintoma;
import guiadaservas.vo.Usuario;
import guiadaservas.vo.Visitante;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// Tela provisória em console, só pra testar o fluxo: cadastro, pesquisa e fornecedor.
// Depois ela dá lugar às telas em Swing; a BO e o DAO continuam os mesmos.
//
// Atenção: os dados abaixo são só de exemplo pra testar o código.
// Antes de usar de verdade, conferir cada erva na fonte científica.
public class Principal {

    public static void main(String[] args) throws IOException {
        ErvaDAO ervaDAO = new ErvaDAO();
        ErvaBO ervaBO = new ErvaBO(ervaDAO);

        Usuario administrador = new Administrador(1, "Admin", "admin@guiadaservas.com",
                Usuario.gerarHash("123456"));
        Usuario visitante = new Visitante(2, "Visitante", "visitante@guiadaservas.com",
                Usuario.gerarHash("abcdef"));

        mostrarPerfil(administrador);
        mostrarPerfil(visitante);

        Fornecedor casaDasErvas = new Fornecedor("Casa das Ervas (exemplo)", "(00) 00000-0000",
                "https://exemplo.com.br", "Cidade Exemplo");

        System.out.println("\n--- Cadastro (feito pelo administrador) ---");
        if (administrador.podeGerenciarCadastros()) {
            try {
                Erva camomila = new Erva(
                        "Camomila",
                        "Matricaria chamomilla",
                        "Calmante suave e ajuda em desconfortos digestivos.",
                        "Chá tomado depois das refeições ou à noite, passado de geração em geração.",
                        "Infusão: 1 colher de sopa de flores secas em 1 xícara de água quente, "
                                + "abafar por 10 minutos e coar.",
                        "Beber 1 xícara, até 3 vezes ao dia.",
                        criarFotoDeExemplo("camomila"),
                        "Exemplo: Memento Fitoterápico da Farmacopeia Brasileira (conferir a monografia).");
                camomila.adicionarContraindicacao(new Contraindicacao(
                        "Pode causar alergia em quem é sensível a plantas da família da margarida.",
                        "Pessoas alérgicas"));
                camomila.adicionarSintoma(new Sintoma("Cólica", "Desconforto abdominal em cólica."));
                camomila.adicionarFornecedor(casaDasErvas);
                ervaBO.cadastrar(camomila);
                System.out.println("Cadastrada: " + camomila.obterNomePopular());

                Erva gengibre = new Erva(
                        "Gengibre",
                        "Zingiber officinale",
                        "Ajuda a aliviar enjoo e melhora a digestão.",
                        "Chá quente do rizoma fresco, muito usado em dias frios.",
                        "Decocção: ferver 1 colher de chá de gengibre fresco ralado em 1 xícara de água "
                                + "por 5 minutos e coar.",
                        "Beber 1 xícara, até 2 vezes ao dia.",
                        criarFotoDeExemplo("gengibre"),
                        "Exemplo: Memento Fitoterápico da Farmacopeia Brasileira (conferir a monografia).");
                gengibre.adicionarContraindicacao(new Contraindicacao(
                        "Gestantes e quem usa anticoagulantes devem procurar orientação antes de usar.",
                        "Gestantes e pessoas em uso de anticoagulantes"));
                gengibre.adicionarSintoma(new Sintoma("Enjoo", "Mal-estar com vontade de vomitar."));
                gengibre.adicionarFornecedor(casaDasErvas);
                ervaBO.cadastrar(gengibre);
                System.out.println("Cadastrada: " + gengibre.obterNomePopular());

                // Tentativa com erro de propósito: sem referência científica.
                Erva semReferencia = new Erva("Erva Teste", "Herba testis", "Função de teste.", "",
                        "Preparo de teste.", "Uso de teste.", criarFotoDeExemplo("teste"), "");
                ervaBO.cadastrar(semReferencia);
            } catch (GuiaDasErvasException e) {
                System.out.println("Não foi possível cadastrar: " + e.getMessage());
            }
        }

        System.out.println("\n--- Pesquisa por sintoma (feita pelo visitante) ---");
        try {
            List<Erva> resultado = ervaBO.pesquisarPorSintoma("colica");
            for (Erva erva : resultado) {
                mostrarFicha(erva);
                mostrarFornecedores(ervaBO, erva);
            }
        } catch (GuiaDasErvasException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("\n--- Pesquisa por erva ---");
        try {
            List<Erva> resultado = ervaBO.pesquisarPorErva("gengi");
            for (Erva erva : resultado) {
                System.out.println("Achei: " + erva.obterNomePopular() + " (" + erva.obterNomeCientifico() + ")");
            }
            ervaBO.pesquisarPorErva("   ");
        } catch (GuiaDasErvasException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("\n--- Pesquisa sem resultado ---");
        try {
            ervaBO.pesquisarPorSintoma("dor de dente");
        } catch (GuiaDasErvasException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void mostrarPerfil(Usuario usuario) {
        System.out.println(usuario.obterNome() + " é " + usuario.obterPerfil()
                + " e pode gerenciar cadastros? " + (usuario.podeGerenciarCadastros() ? "sim" : "não"));
    }

    private static void mostrarFicha(Erva erva) {
        System.out.println("\n== " + erva.obterNomePopular() + " (" + erva.obterNomeCientifico() + ") ==");
        System.out.println("Função: " + erva.obterFuncao());
        System.out.println("Uso tradicional: " + erva.obterUsoTradicional());
        System.out.println("Modo de preparo: " + erva.obterModoPreparo());
        System.out.println("Modo de uso: " + erva.obterModoUso());
        System.out.println("Foto: " + erva.obterCaminhoFoto());
        System.out.println("Referência: " + erva.obterReferenciaCientifica());
        for (Contraindicacao contraindicacao : erva.obterContraindicacoes()) {
            System.out.println("Atenção (" + contraindicacao.obterGrupoRisco() + "): "
                    + contraindicacao.obterDescricao());
        }
    }

    private static void mostrarFornecedores(ErvaBO ervaBO, Erva erva) throws GuiaDasErvasException {
        List<Fornecedor> fornecedores = ervaBO.obterFornecedores(erva.obterId());
        if (fornecedores.isEmpty()) {
            System.out.println("Ainda não há fornecedor cadastrado para esta erva.");
            return;
        }
        for (Fornecedor fornecedor : fornecedores) {
            System.out.println("Onde encontrar: " + fornecedor.obterNome() + " - " + fornecedor.obterCidade()
                    + " - " + fornecedor.obterTelefone());
            System.out.println("Redirecionando para: " + fornecedor.obterSite());
        }
    }

    // Só pra demonstrar: cria um arquivo vazio .jpg que o BO aceita como foto existente.
    // Na tela de verdade, a foto vem do seletor de arquivos (JFileChooser).
    private static String criarFotoDeExemplo(String nome) throws IOException {
        Path foto = Files.createTempFile(nome, ".jpg");
        foto.toFile().deleteOnExit();
        return foto.toString();
    }
}
