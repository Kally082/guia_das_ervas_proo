package guiadaservas.excecao;

// Usada quando o id do sintoma pedido não existe.
public class SintomaNaoEncontradoException extends GuiaDasErvasException {

    public SintomaNaoEncontradoException(int id) {
        super("Não existe sintoma com o id " + id + ".");
    }
}
