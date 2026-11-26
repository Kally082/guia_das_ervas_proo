package guiadaservas.excecao;

// Base de todas as exceções de regra de negócio do sistema.
// É checada de propósito: quem chama é obrigado a tratar com try-catch.
public class GuiaDasErvasException extends Exception {

    public GuiaDasErvasException(String mensagem) {
        super(mensagem);
    }
}
