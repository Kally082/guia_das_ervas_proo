package guiadaservas.dao;

import guiadaservas.vo.Erva;
import java.util.List;

// O que a BO pode pedir sobre ervas, sem saber onde elas ficam guardadas.
// Hoje há duas implementações: ErvaDAOMemoria (lista) e ErvaDAOJdbc (MySQL).
public interface ErvaDAO {

    Erva inserir(Erva erva);

    Erva buscarPorId(int id);

    List<Erva> listarTodas();

    boolean atualizar(Erva ervaAtualizada);

    boolean excluir(int id);

    List<Erva> buscarPorNome(String termo);

    List<Erva> buscarPorSintoma(String termo);

    // O idIgnorado serve para a edição: a erva não conta como duplicada dela mesma.
    boolean existeNomeCientifico(String nomeCientifico, int idIgnorado);
}
