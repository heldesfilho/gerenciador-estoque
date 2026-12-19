package util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Geração e verificação de hash de senhas.
 *
 * Novas senhas usam PBKDF2-HMAC-SHA256 com muitas iterações. O formato salvo em
 * senha_hash é "pbkdf2$<iterações>$<hash em Base64>". Hashes antigos (SHA-256
 * simples com salt) continuam sendo aceitos para não quebrar bancos já existentes.
 */
public class SenhaUtil {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String PREFIXO = "pbkdf2$";
    private static final int ITERACOES = 210_000;
    private static final int TAMANHO_BITS = 256;

    public static String gerarSalt() {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /** Gera o hash (PBKDF2) para gravar no banco. */
    public static String hash(String senha, String salt) {
        return PREFIXO + ITERACOES + "$" + pbkdf2(senha, salt, ITERACOES);
    }

    public static boolean confere(String senhaDigitada, String salt, String hashSalvo) {
        if (senhaDigitada == null || salt == null || hashSalvo == null) {
            return false;
        }
        String calculado;
        if (hashSalvo.startsWith(PREFIXO)) {
            String[] partes = hashSalvo.split("\\$");
            if (partes.length != 3) {
                return false;
            }
            int iteracoes;
            try {
                iteracoes = Integer.parseInt(partes[1]);
            } catch (NumberFormatException e) {
                return false;
            }
            calculado = PREFIXO + iteracoes + "$" + pbkdf2(senhaDigitada, salt, iteracoes);
        } else {
            calculado = hashLegado(senhaDigitada, salt);
        }
        return MessageDigest.isEqual(
                calculado.getBytes(StandardCharsets.UTF_8),
                hashSalvo.getBytes(StandardCharsets.UTF_8));
    }

    private static String pbkdf2(String senha, String salt, int iteracoes) {
        try {
            PBEKeySpec spec = new PBEKeySpec(
                    senha.toCharArray(), Base64.getDecoder().decode(salt), iteracoes, TAMANHO_BITS);
            byte[] bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(bytes);
        } catch (GeneralSecurityException e) {
            throw new RuntimeException("Algoritmo de hash indisponível.", e);
        }
    }

    /** Formato antigo (SHA-256 + salt), mantido só para compatibilidade. */
    private static String hashLegado(String senha, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(Base64.getDecoder().decode(salt));
            return Base64.getEncoder().encodeToString(md.digest(senha.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new RuntimeException("Algoritmo de hash indisponível.", e);
        }
    }
}
