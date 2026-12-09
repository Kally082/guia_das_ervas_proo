package guiadaservas.excecao;

// O e-mail é o login, então não pode haver dois usuários com o mesmo.
public class EmailDuplicadoException extends GuiaDasErvasException {

    public EmailDuplicadoException(String email) {
        super("Já existe um usuário com o e-mail \"" + email + "\".");
    }
}
