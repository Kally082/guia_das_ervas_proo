package guiadaservas.estrategia;

import guiadaservas.vo.Erva;
import java.util.List;

// Strategy: pesquisar por erva e pesquisar por sintoma são jeitos diferentes de fazer a mesma coisa.
// Cada um vira uma classe com esta interface, e a BO escolhe qual usar sem if/else.
public interface EstrategiaPesquisa {

    List<Erva> pesquisar(String termo);
}
