package guiadaservas.excecao;

// Impede cadastrar duas vezes a mesma erva (o nome científico é a referência).
public class ErvaDuplicadaException extends GuiaDasErvasException {

    public ErvaDuplicadaException(String nomeCientifico) {
        super("Já existe uma erva cadastrada com o nome científico \"" + nomeCientifico + "\".");
    }
}
