package guiadaservas.dao;

import guiadaservas.util.Texto;
import guiadaservas.vo.Usuario;
import java.util.ArrayList;
import java.util.List;

// Versão do UsuarioDAO que guarda os usuários em memória, sem banco.
// Serve para rodar o sistema sem o MySQL e para testar as regras da BO de forma isolada.
public class UsuarioDAOMemoria implements UsuarioDAO {

    private List<Usuario> usuarios = new ArrayList<>();
    private int proximoId = 1;

    @Override
    public Usuario inserir(Usuario usuario) {
        usuario.definirId(proximoId);
        proximoId++;
        usuarios.add(usuario);
        return usuario;
    }

    @Override
    public Usuario buscarPorId(int id) {
        for (Usuario usuario : usuarios) {
            if (usuario.obterId() == id) {
                return usuario;
            }
        }
        return null;
    }

    @Override
    public Usuario buscarPorEmail(String email) {
        String procurado = Texto.normalizar(email);
        for (Usuario usuario : usuarios) {
            if (Texto.normalizar(usuario.obterEmail()).equals(procurado)) {
                return usuario;
            }
        }
        return null;
    }

    @Override
    public List<Usuario> listarTodos() {
        return new ArrayList<>(usuarios);
    }

    @Override
    public boolean atualizar(Usuario usuarioAtualizado) {
        for (int i = 0; i < usuarios.size(); i++) {
            if (usuarios.get(i).obterId() == usuarioAtualizado.obterId()) {
                usuarios.set(i, usuarioAtualizado);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean excluir(int id) {
        return usuarios.removeIf(usuario -> usuario.obterId() == id);
    }

    // O idIgnorado serve para a edição: o usuário não conta como repetido dele mesmo.
    @Override
    public boolean existeEmail(String email, int idIgnorado) {
        String procurado = Texto.normalizar(email);
        for (Usuario usuario : usuarios) {
            boolean ehOutroUsuario = usuario.obterId() != idIgnorado;
            if (ehOutroUsuario && Texto.normalizar(usuario.obterEmail()).equals(procurado)) {
                return true;
            }
        }
        return false;
    }
}
