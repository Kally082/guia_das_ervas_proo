package guiadaservas.vo;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

// Quem usa o sistema. Cada perfil (Administrador, Visitante) responde o que pode fazer,
// então a tela não precisa saber qual é o tipo de usuário (polimorfismo).
public abstract class Usuario {

    private int id;
    private String nome;
    private String email;
    private String senhaHash;

    public Usuario(int id, String nome, String email, String senhaHash) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
    }

    public abstract String obterPerfil();

    public abstract boolean podeGerenciarCadastros();

    public boolean autenticar(String senhaDigitada) {
        if (senhaDigitada == null) {
            return false;
        }
        return senhaHash.equals(gerarHash(senhaDigitada));
    }

    // SHA-256 simples por enquanto. No projeto final dá pra trocar por BCrypt (com salt).
    public static String gerarHash(String texto) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder hash = new StringBuilder();
            for (byte b : bytes) {
                hash.append(String.format("%02x", b));
            }
            return hash.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("O algoritmo SHA-256 não está disponível.", e);
        }
    }

    public int obterId() {
        return id;
    }

    public void definirId(int id) {
        this.id = id;
    }

    public String obterNome() {
        return nome;
    }

    public String obterEmail() {
        return email;
    }

    public String obterSenhaHash() {
        return senhaHash;
    }
}
