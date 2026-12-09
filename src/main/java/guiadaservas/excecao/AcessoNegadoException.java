package guiadaservas.excecao;

// Só o Administrador mexe em usuários e cadastros. Quem não pode, recebe esta exceção.
public class AcessoNegadoException extends GuiaDasErvasException {

    public AcessoNegadoException() {
        super("Você não tem permissão para fazer isso.");
    }
}
