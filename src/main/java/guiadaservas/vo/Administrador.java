package guiadaservas.vo;

// Perfil que mantém o conteúdo do guia: ervas, sintomas, fornecedores e usuários.
public class Administrador extends Usuario {

    public Administrador(int id, String nome, String email, String senhaHash) {
        super(id, nome, email, senhaHash);
    }

    @Override
    public String obterPerfil() {
        return "Administrador";
    }

    @Override
    public boolean podeGerenciarCadastros() {
        return true;
    }
}
