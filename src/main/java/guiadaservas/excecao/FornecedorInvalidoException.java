package guiadaservas.excecao;

// Fornecedor sem nome, sem contato ou com site em formato errado não serve pro redirecionamento.
public class FornecedorInvalidoException extends GuiaDasErvasException {

    public FornecedorInvalidoException(String motivo) {
        super("Fornecedor inválido: " + motivo);
    }
}
