package guiadaservas.excecao;

// Usada quando o id do usuário pedido não existe.
public class UsuarioNaoEncontradoException extends GuiaDasErvasException {

    public UsuarioNaoEncontradoException(int id) {
        super("Não existe usuário com o id " + id + ".");
    }
}
