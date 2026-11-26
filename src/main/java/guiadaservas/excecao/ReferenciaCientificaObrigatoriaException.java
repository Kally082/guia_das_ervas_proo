package guiadaservas.excecao;

// Só entra no guia erva com eficácia comprovada, e a comprovação vem da referência científica.
public class ReferenciaCientificaObrigatoriaException extends GuiaDasErvasException {

    public ReferenciaCientificaObrigatoriaException() {
        super("Informe a referência científica que comprova a eficácia da erva.");
    }
}
