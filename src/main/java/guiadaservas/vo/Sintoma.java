package guiadaservas.vo;

// Sintoma que uma erva ajuda a aliviar. É por ele que o visitante pesquisa.
public class Sintoma {

    private int id;
    private String nome;
    private String descricao;

    public Sintoma(String nome, String descricao) {
        this.nome = nome;
        this.descricao = descricao;
    }

    public int obterId() {
        return id;
    }

    public void definirId(int id) {
        this.id = id;
    }

    public String obterNome() {
        return nome;
    }

    public String obterDescricao() {
        return descricao;
    }

    // Dois sintomas com o mesmo nome são o mesmo sintoma (isso evita repetição no Set da Erva).
    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof Sintoma)) {
            return false;
        }
        Sintoma outroSintoma = (Sintoma) outro;
        return nome.trim().equalsIgnoreCase(outroSintoma.nome.trim());
    }

    @Override
    public int hashCode() {
        return nome.trim().toLowerCase().hashCode();
    }

    @Override
    public String toString() {
        return nome;
    }
}
