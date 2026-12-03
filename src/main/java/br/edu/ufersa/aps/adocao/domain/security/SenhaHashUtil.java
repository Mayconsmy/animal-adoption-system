package br.edu.ufersa.aps.adocao.domain.security;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

/**
 * Utilitário criptográfico de senhas utilizando Função Hash com Salt e Key Stretching
 * (PBKDF2WithHmacSHA256 — padrão recomendado pela OWASP / NIST SP 800-132).
 *
 * Formato armazenado: pbkdf2_sha256$<iteracoes>$<saltBase64>$<hashBase64>
 */
public final class SenhaHashUtil {

    private static final String PREFIXO = "pbkdf2_sha256";
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACOES = 65536;
    private static final int TAMANHO_CHAVE_BITS = 256;
    private static final int TAMANHO_SALT_BYTES = 16;

    private static final String MAIUSCULAS = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String MINUSCULAS = "abcdefghijkmnopqrstuvwxyz";
    private static final String NUMEROS = "23456789";
    private static final String TODOS_CARACTERES = MAIUSCULAS + MINUSCULAS + NUMEROS;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private SenhaHashUtil() {
    }

    public static boolean estaHasheada(String valor) {
        return valor != null && valor.startsWith(PREFIXO + "$");
    }

    /**
     * Gera o hash PBKDF2-HMAC-SHA256 com salt aleatório de 128 bits.
     * Caso o valor já esteja no formato hasheado, retorna-o sem re-hashear.
     */
    public static String gerarHash(String senhaPura) {
        if (senhaPura == null || senhaPura.isEmpty()) {
            throw new IllegalArgumentException("A senha não pode ser nula ou vazia.");
        }
        if (estaHasheada(senhaPura)) {
            return senhaPura;
        }
        byte[] salt = new byte[TAMANHO_SALT_BYTES];
        SECURE_RANDOM.nextBytes(salt);
        byte[] hash = derivarChave(senhaPura.toCharArray(), salt, ITERACOES, TAMANHO_CHAVE_BITS);
        return PREFIXO + "$" + ITERACOES + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    /**
     * Verifica se a senha em texto puro corresponde ao hash armazenado usando
     * comparação em tempo constante (proteção contra timing attacks).
     */
    public static boolean verificar(String senhaInformada, String hashArmazenado) {
        if (senhaInformada == null || hashArmazenado == null || hashArmazenado.isEmpty()) {
            return false;
        }
        if (!estaHasheada(hashArmazenado)) {
            // Compatibilidade defensiva para registros legados antes da migração
            return MessageDigest.isEqual(senhaInformada.getBytes(), hashArmazenado.getBytes());
        }
        String[] partes = hashArmazenado.split("\\$");
        if (partes.length != 4 || !PREFIXO.equals(partes[0])) {
            return false;
        }
        try {
            int iteracoes = Integer.parseInt(partes[1]);
            byte[] salt = Base64.getDecoder().decode(partes[2]);
            byte[] hashEsperado = Base64.getDecoder().decode(partes[3]);
            byte[] hashCalculado = derivarChave(
                    senhaInformada.toCharArray(),
                    salt,
                    iteracoes,
                    hashEsperado.length * 8
            );
            return MessageDigest.isEqual(hashEsperado, hashCalculado);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Gera uma senha temporária forte e aleatória (com maiúsculas, minúsculas e números)
     * para envio por e-mail ao novo funcionário cadastrado pelo administrador.
     */
    public static String gerarSenhaTemporaria(int tamanho) {
        int len = Math.max(8, tamanho);
        char[] senha = new char[len];
        // Garante ao menos 1 maiúscula, 1 minúscula e 1 número
        senha[0] = MAIUSCULAS.charAt(SECURE_RANDOM.nextInt(MAIUSCULAS.length()));
        senha[1] = MINUSCULAS.charAt(SECURE_RANDOM.nextInt(MINUSCULAS.length()));
        senha[2] = NUMEROS.charAt(SECURE_RANDOM.nextInt(NUMEROS.length()));
        for (int i = 3; i < len; i++) {
            senha[i] = TODOS_CARACTERES.charAt(SECURE_RANDOM.nextInt(TODOS_CARACTERES.length()));
        }
        // Embaralha os caracteres com Fisher-Yates usando SecureRandom
        for (int i = len - 1; i > 0; i--) {
            int j = SECURE_RANDOM.nextInt(i + 1);
            char tmp = senha[i];
            senha[i] = senha[j];
            senha[j] = tmp;
        }
        return new String(senha);
    }

    private static byte[] derivarChave(char[] senha, byte[] salt, int iteracoes, int tamanhoBits) {
        PBEKeySpec spec = new PBEKeySpec(senha, salt, iteracoes, tamanhoBits);
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITMO);
            return skf.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Erro ao calcular hash PBKDF2-HMAC-SHA256 da senha.", e);
        } finally {
            spec.clearPassword();
        }
    }
}
