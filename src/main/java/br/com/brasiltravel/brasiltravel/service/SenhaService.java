package br.com.brasiltravel.brasiltravel.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class SenhaService {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    public String gerarHash(String senha) {
        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) throw new IllegalArgumentException("A senha deve ter no máximo 72 bytes em UTF-8.");
        return encoder.encode(senha);
    }
    public boolean conferirSenha(String senha, String armazenada) {
        if (senha == null || armazenada == null || senha.getBytes(StandardCharsets.UTF_8).length > 72) return false;
        if (armazenada.startsWith("$2")) return encoder.matches(senha, armazenada);
        // Compatibilidade apenas com hashes SHA-256 anteriores, nunca com texto puro.
        if (!armazenada.matches("[0-9a-f]{64}")) return false;
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(senha.getBytes(StandardCharsets.UTF_8));
            return MessageDigest.isEqual(hash, HexFormat.of().parseHex(armazenada));
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}
