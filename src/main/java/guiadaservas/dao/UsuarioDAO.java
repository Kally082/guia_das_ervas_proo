package guiadaservas.dao;

import guiadaservas.vo.Usuario;
import java.util.List;

// O que a BO pode pedir sobre usuários, sem saber onde eles ficam guardados.
// Implementações: UsuarioDAOMemoria (lista) e UsuarioDAOJdbc (MySQL).
public interface UsuarioDAO {

    Usuario inserir(Usuario usuario);

    Usuario buscarPorId(int id);

    Usuario buscarPorEmail(String email);

    List<Usuario> listarTodos();

    boolean atualizar(Usuario usuarioAtualizado);

    boolean excluir(int id);

    // O idIgnorado serve para a edição: o usuário não conta como repetido dele mesmo.
    boolean existeEmail(String email, int idIgnorado);
}
