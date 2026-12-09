package guiadaservas.visao;

import guiadaservas.bo.UsuarioBO;
import guiadaservas.excecao.GuiaDasErvasException;
import guiadaservas.vo.Usuario;
import java.util.List;

// Administração dos usuários: listar, cadastrar, editar e excluir.
// Só chega aqui quem é Administrador, e a UsuarioBO confere isso de novo a cada ação.
public class TelaUsuarios {

    private Entrada entrada;
    private UsuarioBO usuarioBO;

    public TelaUsuarios(Entrada entrada, UsuarioBO usuarioBO) {
        this.entrada = entrada;
        this.usuarioBO = usuarioBO;
    }

    public void abrir(Usuario administrador) {
        boolean continuar = true;
        while (continuar) {
            entrada.mostrarTitulo("ADMINISTRAÇÃO > USUÁRIOS");
            System.out.println("1 - Listar usuários");
            System.out.println("2 - Cadastrar usuário");
            System.out.println("3 - Editar usuário");
            System.out.println("4 - Excluir usuário");
            System.out.println("0 - Voltar");

            int opcao = entrada.lerNumero("Escolha:");
            switch (opcao) {
                case 1 -> listar(administrador);
                case 2 -> cadastrar(administrador);
                case 3 -> editar(administrador);
                case 4 -> excluir(administrador);
                case 0 -> continuar = false;
                default -> entrada.mostrarErro("Opção inválida.");
            }
        }
    }

    private List<Usuario> listar(Usuario administrador) {
        try {
            List<Usuario> usuarios = usuarioBO.listarTodos(administrador);
            for (Usuario usuario : usuarios) {
                System.out.println("[" + usuario.obterId() + "] " + usuario.obterNome()
                        + " - " + usuario.obterEmail() + " - " + usuario.obterPerfil());
            }
            return usuarios;
        } catch (GuiaDasErvasException e) {
            entrada.mostrarErro(e.getMessage());
            return List.of();
        }
    }

    private void cadastrar(Usuario administrador) {
        entrada.mostrarTitulo("CADASTRAR USUÁRIO");
        String nome = entrada.lerTexto("Nome:");
        String email = entrada.lerTexto("E-mail:");
        String senha = entrada.lerTexto("Senha (mínimo 6 caracteres):");
        boolean ehAdministrador = entrada.confirmar("Esse usuário será Administrador?");
        try {
            Usuario novo = usuarioBO.cadastrar(administrador, nome, email, senha, ehAdministrador);
            entrada.mostrarSucesso("Usuário cadastrado com o id " + novo.obterId() + ".");
        } catch (GuiaDasErvasException e) {
            entrada.mostrarErro(e.getMessage());
        }
    }

    private void editar(Usuario administrador) {
        List<Usuario> usuarios = listar(administrador);
        if (usuarios.isEmpty()) {
            return;
        }
        int id = entrada.lerNumero("Id do usuário para editar (0 para voltar):");
        if (id == 0) {
            return;
        }
        Usuario atual = procurarPorId(usuarios, id);
        if (atual == null) {
            entrada.mostrarErro("Não existe usuário com o id " + id + ".");
            return;
        }

        System.out.println("Aperte Enter para manter o valor atual. A senha não muda.");
        String nome = entrada.lerTextoOuManter("Nome", atual.obterNome());
        String email = entrada.lerTextoOuManter("E-mail", atual.obterEmail());
        boolean ehAdministrador = entrada.confirmar("Esse usuário será Administrador?");
        try {
            usuarioBO.atualizar(administrador, id, nome, email, ehAdministrador);
            entrada.mostrarSucesso("Usuário atualizado.");
        } catch (GuiaDasErvasException e) {
            entrada.mostrarErro(e.getMessage());
        }
    }

    private void excluir(Usuario administrador) {
        List<Usuario> usuarios = listar(administrador);
        if (usuarios.isEmpty()) {
            return;
        }
        int id = entrada.lerNumero("Id do usuário para excluir (0 para voltar):");
        if (id == 0) {
            return;
        }
        if (id == administrador.obterId()) {
            entrada.mostrarErro("Você não pode excluir a própria conta.");
            return;
        }
        if (!entrada.confirmar("Tem certeza que quer excluir este usuário?")) {
            return;
        }
        try {
            usuarioBO.excluir(administrador, id);
            entrada.mostrarSucesso("Usuário excluído.");
        } catch (GuiaDasErvasException e) {
            entrada.mostrarErro(e.getMessage());
        }
    }

    private Usuario procurarPorId(List<Usuario> usuarios, int id) {
        for (Usuario usuario : usuarios) {
            if (usuario.obterId() == id) {
                return usuario;
            }
        }
        return null;
    }
}
