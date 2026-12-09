package guiadaservas.excecao;

// A mensagem é a mesma para e-mail ou senha errados, de propósito: não revela qual dos dois falhou.
public class CredenciaisInvalidasException extends GuiaDasErvasException {

    public CredenciaisInvalidasException() {
        super("E-mail ou senha incorretos.");
    }
}
