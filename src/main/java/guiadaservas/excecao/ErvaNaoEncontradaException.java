package guiadaservas.excecao;

// Usada quando a busca não acha nada ou quando o id pedido não existe.
public class ErvaNaoEncontradaException extends GuiaDasErvasException {

    public ErvaNaoEncontradaException(String mensagem) {
        super(mensagem);
    }
}
