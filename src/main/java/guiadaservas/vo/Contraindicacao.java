package guiadaservas.vo;

// Aviso de quem não deve usar a erva. Faz parte da Erva (composição): sem erva, ela não existe.
public class Contraindicacao {

    private int id;
    private String descricao;
    private String grupoRisco;

    public Contraindicacao(String descricao, String grupoRisco) {
        this.descricao = descricao;
        this.grupoRisco = grupoRisco;
    }

    public int obterId() {
        return id;
    }

    public void definirId(int id) {
        this.id = id;
    }

    public String obterDescricao() {
        return descricao;
    }

    public String obterGrupoRisco() {
        return grupoRisco;
    }
}
