package guiadaservas.excecao;

// Impede dois sintomas com o mesmo nome, pra lista não ficar bagunçada.
public class SintomaDuplicadoException extends GuiaDasErvasException {

    public SintomaDuplicadoException(String nome) {
        super("Já existe um sintoma cadastrado com o nome \"" + nome + "\".");
    }
}
