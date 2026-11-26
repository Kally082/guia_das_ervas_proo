package guiadaservas.estrategia;

import guiadaservas.dao.ErvaDAO;
import guiadaservas.vo.Erva;
import java.util.List;

// Procura as ervas indicadas para o sintoma que a pessoa está sentindo.
public class PesquisaPorSintoma implements EstrategiaPesquisa {

    private ErvaDAO ervaDAO;

    public PesquisaPorSintoma(ErvaDAO ervaDAO) {
        this.ervaDAO = ervaDAO;
    }

    @Override
    public List<Erva> pesquisar(String termo) {
        return ervaDAO.buscarPorSintoma(termo);
    }
}
