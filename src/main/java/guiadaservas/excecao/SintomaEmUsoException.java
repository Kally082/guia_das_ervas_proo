package guiadaservas.excecao;

// Todo erva precisa de ao menos um sintoma, então não dá pra apagar um sintoma que ainda está em uso.
public class SintomaEmUsoException extends GuiaDasErvasException {

    public SintomaEmUsoException(String nome, int quantidadeDeErvas) {
        super("O sintoma \"" + nome + "\" não pode ser excluído porque está ligado a "
                + quantidadeDeErvas + " erva(s).");
    }
}
