package guiadaservas.visao;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import guiadaservas.bo.ErvaBO;
import guiadaservas.bo.FornecedorBO;
import guiadaservas.bo.SintomaBO;
import guiadaservas.dao.UsuarioDAO;
import guiadaservas.excecao.GuiaDasErvasException;
import guiadaservas.vo.Administrador;
import guiadaservas.vo.Contraindicacao;
import guiadaservas.vo.Erva;
import guiadaservas.vo.Fornecedor;
import guiadaservas.vo.Sintoma;
import guiadaservas.vo.Usuario;


public class DadosDeExemplo {

    public static final String EMAIL_DO_ADMINISTRADOR = "admin@guiadaservas.com";
    public static final String SENHA_DO_ADMINISTRADOR = "123456";

    private static final String REFERENCIA_DE_EXEMPLO =
            "Exemplo: Memento Fitoterápico da Farmacopeia Brasileira (conferir a monografia).";

    // Classe só com método estático, não precisa criar objeto.
    private DadosDeExemplo() {
    }

    public static void carregar(UsuarioDAO usuarioDAO, ErvaBO ervaBO, SintomaBO sintomaBO,
                                FornecedorBO fornecedorBO) throws IOException, GuiaDasErvasException {
        if (usuarioDAO.buscarPorEmail(EMAIL_DO_ADMINISTRADOR) != null) {
            return;
        }

        // O primeiro administrador entra direto pelo DAO, porque a BO só deixa um administrador criar outro.
        usuarioDAO.inserir(new Administrador(0, "Admin", EMAIL_DO_ADMINISTRADOR,
                Usuario.gerarHash(SENHA_DO_ADMINISTRADOR)));

        Sintoma colica = sintomaBO.cadastrar(new Sintoma("Cólica", "Desconforto abdominal na região do abdome ou virilha."));
        Sintoma enjoo = sintomaBO.cadastrar(new Sintoma("Enjoo", "Mal-estar com vontade de vomitar."));
        Sintoma ma = sintomaBO.cadastrar(new Sintoma("Má digestão", "Sensação de peso ou inchaço abdominal após comer."));
        Sintoma insônia = sintomaBO.cadastrar(new Sintoma("Insônia", "Dificuldade para adormecer ou manter o sono."));

        Fornecedor casaDasErvas = fornecedorBO.cadastrar(new Fornecedor("Casa das Ervas (exemplo)",
                "(00) 00000-0000", "https://exemplo.com.br", "Cidade Exemplo"));
        Fornecedor mercadinho = fornecedorBO.cadastrar(new Fornecedor("Mercadinho Natural (exemplo)",
                "(00) 11111-1111", "", "Cidade Exemplo"));

        Erva camomila = new Erva(
                "Camomila",
                "Matricaria chamomilla",
                "Calmante suave e ajuda em desconfortos digestivos.",
                "Chá tomado depois das refeições ou à noite, passado de geração em geração.",
                "Infusão: 1 colher de sopa de flores secas em 1 xícara de água quente, "
                        + "abafar por 10 minutos e coar.",
                "Beber 1 xícara, até 3 vezes ao dia.",
                caminhoDaFoto("camomila"),
                REFERENCIA_DE_EXEMPLO);
        camomila.adicionarContraindicacao(new Contraindicacao(
                "Pode causar alergia em quem é sensível a plantas da família da margarida.",
                "Pessoas alérgicas"));
        camomila.adicionarSintoma(colica);
        camomila.adicionarSintoma(ma);
        camomila.adicionarSintoma(insônia);
        camomila.adicionarFornecedor(casaDasErvas);
        ervaBO.cadastrar(camomila);

        Erva gengibre = new Erva(
                "Gengibre",
                "Zingiber officinale",
                "Ajuda a aliviar enjoo e melhora a digestão.",
                "Chá quente do rizoma fresco, muito usado em dias frios.",
                "Decocção: ferver 1 colher de chá de gengibre fresco ralado em 1 xícara de água "
                        + "por 5 minutos e coar.",
                "Beber 1 xícara, até 2 vezes ao dia.",
                caminhoDaFoto("gengibre"),
                REFERENCIA_DE_EXEMPLO);
        gengibre.adicionarContraindicacao(new Contraindicacao(
                "Gestantes e quem usa anticoagulantes devem procurar orientação antes de usar.",
                "Gestantes e pessoas em uso de anticoagulantes"));
        gengibre.adicionarSintoma(enjoo);
        gengibre.adicionarSintoma(ma);
        gengibre.adicionarFornecedor(casaDasErvas);
        gengibre.adicionarFornecedor(mercadinho);
        ervaBO.cadastrar(gengibre);

        Erva mulungu = new Erva(
                "Mulungu",
                " Erythrina mulungu",
                "Relaxante muscular, calmante e ação hipotensora (reduz pressão arterial).",
                "Chá de casca seca",
                "Infusão: 1 colher de sopa de casca seca em 1 xícara de água quente, "
                        + "abafar por 10 minutos e coar.",
                "Beber 1 xícara  ao dia.",
                caminhoDaFoto("mulungu"),
                REFERENCIA_DE_EXEMPLO);
        mulungu.adicionarContraindicacao(new Contraindicacao(
                "Gestantes e hipertensos devem procurar orientação antes de usar.",
                "Gestantes, lactantes e pessoas com pressão alta"));
        mulungu.adicionarSintoma(insônia);
        mulungu.adicionarFornecedor(casaDasErvas);
        ervaBO.cadastrar(mulungu);
    }

    // Se o arquivo ainda não existir, cria um vazio no lugar, só pra o cadastro funcionar.
    private static String caminhoDaFoto(String nome) throws IOException {
        Path pasta = Path.of("imagens");
        Files.createDirectories(pasta);
        Path foto = pasta.resolve(nome + ".jpg");
        if (!Files.exists(foto)) {
            Files.createFile(foto);
            System.out.println("Criei " + foto + " vazio. Troque pela foto real da erva.");
        }
        return foto.toString();
    }
}
