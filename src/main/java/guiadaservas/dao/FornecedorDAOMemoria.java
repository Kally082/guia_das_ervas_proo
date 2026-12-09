package guiadaservas.dao;

import guiadaservas.util.Texto;
import guiadaservas.vo.Fornecedor;
import java.util.ArrayList;
import java.util.List;

// Versão do FornecedorDAO que guarda os fornecedores em memória, sem banco.
// Serve para rodar o sistema sem o MySQL e para testar as regras da BO de forma isolada.
public class FornecedorDAOMemoria implements FornecedorDAO {

    private List<Fornecedor> fornecedores = new ArrayList<>();
    private int proximoId = 1;

    @Override
    public Fornecedor inserir(Fornecedor fornecedor) {
        fornecedor.definirId(proximoId);
        proximoId++;
        fornecedores.add(fornecedor);
        return fornecedor;
    }

    @Override
    public Fornecedor buscarPorId(int id) {
        for (Fornecedor fornecedor : fornecedores) {
            if (fornecedor.obterId() == id) {
                return fornecedor;
            }
        }
        return null;
    }

    @Override
    public List<Fornecedor> listarTodos() {
        return new ArrayList<>(fornecedores);
    }

    @Override
    public boolean atualizar(Fornecedor fornecedorAtualizado) {
        for (int i = 0; i < fornecedores.size(); i++) {
            if (fornecedores.get(i).obterId() == fornecedorAtualizado.obterId()) {
                fornecedores.set(i, fornecedorAtualizado);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean excluir(int id) {
        return fornecedores.removeIf(fornecedor -> fornecedor.obterId() == id);
    }

    @Override
    public boolean existeNome(String nome, int idIgnorado) {
        String procurado = Texto.normalizar(nome);
        for (Fornecedor fornecedor : fornecedores) {
            boolean ehOutroFornecedor = fornecedor.obterId() != idIgnorado;
            if (ehOutroFornecedor && Texto.normalizar(fornecedor.obterNome()).equals(procurado)) {
                return true;
            }
        }
        return false;
    }
}
