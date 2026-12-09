package guiadaservas.excecao;

// Usada quando o id do fornecedor pedido não existe.
public class FornecedorNaoEncontradoException extends GuiaDasErvasException {

    public FornecedorNaoEncontradoException(int id) {
        super("Não existe fornecedor com o id " + id + ".");
    }
}
