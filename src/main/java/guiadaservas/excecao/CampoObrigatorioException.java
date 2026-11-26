package guiadaservas.excecao;

// Lançada quando falta preencher um campo que a erva precisa ter.
public class CampoObrigatorioException extends GuiaDasErvasException {

    public CampoObrigatorioException(String campo) {
        super("Preencha o campo: " + campo + ".");
    }
}
