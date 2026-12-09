package guiadaservas.excecao;

// Falha ao falar com o banco (MySQL fora do ar, senha errada, tabela faltando...).
// Embrulha a SQLException e não é checada de propósito: não é erro de regra de negócio,
// então não precisa aparecer na assinatura de todos os métodos. É tratada na TelaInicial.
public class ErroPersistenciaException extends RuntimeException {

    public ErroPersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

    public ErroPersistenciaException(String mensagem) {
        super(mensagem);
    }
}
