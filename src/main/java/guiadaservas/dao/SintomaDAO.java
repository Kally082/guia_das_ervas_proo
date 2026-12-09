package guiadaservas.dao;

import guiadaservas.vo.Sintoma;
import java.util.List;

// O que a BO pode pedir sobre sintomas, sem saber onde eles ficam guardados.
// Implementações: SintomaDAOMemoria (lista) e SintomaDAOJdbc (MySQL).
public interface SintomaDAO {

    Sintoma inserir(Sintoma sintoma);

    Sintoma buscarPorId(int id);

    List<Sintoma> listarTodos();

    boolean atualizar(Sintoma sintomaAtualizado);

    boolean excluir(int id);

    // O idIgnorado serve para a edição: o sintoma não conta como repetido dele mesmo.
    boolean existeNome(String nome, int idIgnorado);
}
