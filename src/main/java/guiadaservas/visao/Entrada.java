package guiadaservas.visao;

import java.nio.charset.Charset;
import java.util.Scanner;

// Cuida de ler o que a pessoa digita e de mostrar títulos e mensagens,
// pra cada tela não precisar repetir isso.
public class Entrada {

    private Scanner scanner;

    public Entrada() {
        scanner = new Scanner(System.in, descobrirCodificacaoDoTerminal());
    }

    public String lerTexto(String pergunta) {
        System.out.print(pergunta + " ");
        return scanner.nextLine().trim();
    }

    // Mostra o valor atual entre colchetes. Se a pessoa só apertar Enter, ele é mantido.
    public String lerTextoOuManter(String pergunta, String valorAtual) {
        String texto = lerTexto(pergunta + " [" + valorAtual + "]:");
        return texto.isEmpty() ? valorAtual : texto;
    }

    public int lerNumero(String pergunta) {
        while (true) {
            String texto = lerTexto(pergunta);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                mostrarErro("Digite apenas números.");
            }
        }
    }

    public boolean confirmar(String pergunta) {
        while (true) {
            String resposta = lerTexto(pergunta + " (s/n)").toLowerCase();
            if (resposta.equals("s") || resposta.equals("sim")) {
                return true;
            }
            if (resposta.equals("n") || resposta.equals("nao") || resposta.equals("não")) {
                return false;
            }
            mostrarErro("Responda com s ou n.");
        }
    }

    public void mostrarTitulo(String titulo) {
        System.out.println();
        System.out.println("=== " + titulo + " ===");
    }

    public void mostrarErro(String mensagem) {
        System.out.println("[!] " + mensagem);
    }

    public void mostrarSucesso(String mensagem) {
        System.out.println("[ok] " + mensagem);
    }

    // Lê com a mesma codificação do terminal, pra acento digitado não virar símbolo estranho.
    private Charset descobrirCodificacaoDoTerminal() {
        String nome = System.getProperty("stdin.encoding");
        if (nome != null) {
            try {
                return Charset.forName(nome);
            } catch (IllegalArgumentException e) {
                // nome de codificação desconhecido: usa a padrão logo abaixo
            }
        }
        return Charset.defaultCharset();
    }
}
