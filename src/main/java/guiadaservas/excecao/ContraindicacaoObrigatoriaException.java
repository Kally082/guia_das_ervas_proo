package guiadaservas.excecao;

// Toda erva precisa dizer quem não deve usá-la, ou dizer claramente que não há contraindicação conhecida.
public class ContraindicacaoObrigatoriaException extends GuiaDasErvasException {

    public ContraindicacaoObrigatoriaException() {
        super("Informe ao menos uma contraindicação (ou registre que não há contraindicações conhecidas).");
    }
}
