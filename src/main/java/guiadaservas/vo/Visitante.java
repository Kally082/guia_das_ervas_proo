package guiadaservas.vo;

// Perfil de quem só consulta: pesquisa ervas, vê a ficha e os fornecedores.
public class Visitante extends Usuario {

    public Visitante(int id, String nome, String email, String senhaHash) {
        super(id, nome, email, senhaHash);
    }

    @Override
    public String obterPerfil() {
        return "Visitante";
    }

    @Override
    public boolean podeGerenciarCadastros() {
        return false;
    }
}
