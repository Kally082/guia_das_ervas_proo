package guiadaservas.vo;

// Quem fornece a erva. É pra ele que o visitante é redirecionado depois de ver a ficha.
public class Fornecedor {

    private int id;
    private String nome;
    private String telefone;
    private String site;
    private String cidade;

    public Fornecedor(String nome, String telefone, String site, String cidade) {
        this.nome = nome;
        this.telefone = telefone;
        this.site = site;
        this.cidade = cidade;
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

    public String obterTelefone() {
        return telefone;
    }

    public String obterSite() {
        return site;
    }

    public String obterCidade() {
        return cidade;
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof Fornecedor)) {
            return false;
        }
        Fornecedor outroFornecedor = (Fornecedor) outro;
        return nome.trim().equalsIgnoreCase(outroFornecedor.nome.trim());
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
