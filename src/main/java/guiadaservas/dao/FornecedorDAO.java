package guiadaservas.dao;

import guiadaservas.vo.Fornecedor;
import java.util.List;

// O que a BO pode pedir sobre fornecedores, sem saber onde eles ficam guardados.
// Implementações: FornecedorDAOMemoria (lista) e FornecedorDAOJdbc (MySQL).
public interface FornecedorDAO {

    Fornecedor inserir(Fornecedor fornecedor);

    Fornecedor buscarPorId(int id);

    List<Fornecedor> listarTodos();

    boolean atualizar(Fornecedor fornecedorAtualizado);

    boolean excluir(int id);

    // O idIgnorado serve para a edição: o fornecedor não conta como repetido dele mesmo.
    boolean existeNome(String nome, int idIgnorado);
}
