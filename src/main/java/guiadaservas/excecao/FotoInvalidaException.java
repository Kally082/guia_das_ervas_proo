package guiadaservas.excecao;

// A foto ajuda a identificar a erva, então ela precisa existir e ser JPG ou PNG.
public class FotoInvalidaException extends GuiaDasErvasException {

    public FotoInvalidaException(String motivo) {
        super("Foto inválida: " + motivo);
    }
}
