package guiadaservas.excecao;

// Pesquisar sem digitar nada não faz sentido.
public class PesquisaInvalidaException extends GuiaDasErvasException {

    public PesquisaInvalidaException() {
        super("Digite um termo para pesquisar.");
    }
}
