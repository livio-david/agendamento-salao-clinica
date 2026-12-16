package com.salaoclinica.agendamento.autenticacao;

import org.springframework.security.crypto.password.PasswordEncoder;

public record OwnerAccount(String email, String senhaHash) {

    private static final int TAMANHO_MINIMO_SENHA = 10;

    public static OwnerAccount criar(String email, String senha, PasswordEncoder passwordEncoder) {
        if (email == null || email.isBlank()) {
            throw new IllegalStateException("OWNER_EMAIL deve ser configurado.");
        }
        if (senha == null || senha.isBlank()) {
            throw new IllegalStateException("OWNER_PASSWORD deve ser configurado.");
        }
        if (senha.length() < TAMANHO_MINIMO_SENHA) {
            throw new IllegalStateException("OWNER_PASSWORD deve ter pelo menos 10 caracteres.");
        }
        return new OwnerAccount(email.trim(), passwordEncoder.encode(senha));
    }
}
