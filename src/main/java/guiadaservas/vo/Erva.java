package guiadaservas.vo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

// A ficha de uma erva medicinal: o que ela faz, como preparar, quem não deve usar,
// para quais sintomas serve e quem a fornece.
public class Erva {

    private int id;
    private String nomePopular;
    private String nomeCientifico;
    private String funcao;
    private String usoTradicional;
    private String modoPreparo;
    private String modoUso;
    private String caminhoFoto;
    private String referenciaCientifica;

    private List<Contraindicacao> contraindicacoes = new ArrayList<>();
    private Set<Sintoma> sintomas = new LinkedHashSet<>();
    private Set<Fornecedor> fornecedores = new LinkedHashSet<>();

    // O id fica de fora porque quem gera é o DAO (depois, o próprio banco).
    public Erva(String nomePopular, String nomeCientifico, String funcao, String usoTradicional,
                String modoPreparo, String modoUso, String caminhoFoto, String referenciaCientifica) {
        this.nomePopular = nomePopular;
        this.nomeCientifico = nomeCientifico;
        this.funcao = funcao;
        this.usoTradicional = usoTradicional;
        this.modoPreparo = modoPreparo;
        this.modoUso = modoUso;
        this.caminhoFoto = caminhoFoto;
        this.referenciaCientifica = referenciaCientifica;
    }

    public boolean possuiContraindicacoes() {
        return !contraindicacoes.isEmpty();
    }

    public void adicionarContraindicacao(Contraindicacao contraindicacao) {
        contraindicacoes.add(contraindicacao);
    }

    public void adicionarSintoma(Sintoma sintoma) {
        sintomas.add(sintoma);
    }

    public void adicionarFornecedor(Fornecedor fornecedor) {
        fornecedores.add(fornecedor);
    }

    public void removerFornecedor(Fornecedor fornecedor) {
        fornecedores.remove(fornecedor);
    }

    // Usados quando um sintoma ou fornecedor é editado: a erva troca o antigo pelo novo.
    public void substituirSintoma(Sintoma antigo, Sintoma novo) {
        sintomas.remove(antigo);
        sintomas.add(novo);
    }

    public void substituirFornecedor(Fornecedor antigo, Fornecedor novo) {
        fornecedores.remove(antigo);
        fornecedores.add(novo);
    }

    public int obterId() {
        return id;
    }

    public void definirId(int id) {
        this.id = id;
    }

    public String obterNomePopular() {
        return nomePopular;
    }

    public String obterNomeCientifico() {
        return nomeCientifico;
    }

    public String obterFuncao() {
        return funcao;
    }

    public String obterUsoTradicional() {
        return usoTradicional;
    }

    public String obterModoPreparo() {
        return modoPreparo;
    }

    public String obterModoUso() {
        return modoUso;
    }

    public String obterCaminhoFoto() {
        return caminhoFoto;
    }

    public String obterReferenciaCientifica() {
        return referenciaCientifica;
    }

    // Devolve só pra leitura: quem quiser mudar usa os métodos adicionar...
    public List<Contraindicacao> obterContraindicacoes() {
        return Collections.unmodifiableList(contraindicacoes);
    }

    public Set<Sintoma> obterSintomas() {
        return Collections.unmodifiableSet(sintomas);
    }

    public Set<Fornecedor> obterFornecedores() {
        return Collections.unmodifiableSet(fornecedores);
    }
}
