package guiadaservas.estrategia;

import guiadaservas.dao.ErvaDAO;
import guiadaservas.vo.Erva;
import java.util.List;

// Procura pelo nome popular ou pelo nome científico da erva.
public class PesquisaPorErva implements EstrategiaPesquisa {

    private ErvaDAO ervaDAO;

    public PesquisaPorErva(ErvaDAO ervaDAO) {
        this.ervaDAO = ervaDAO;
    }

    @Override
    public List<Erva> pesquisar(String termo) {
        return ervaDAO.buscarPorNome(termo);
    }
}
