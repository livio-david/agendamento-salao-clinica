package com.salaoclinica.agendamento.autenticacao;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class OwnerAccountTest {

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Test
    void criaHashBcryptSemGuardarSenhaPura() {
        OwnerAccount conta = OwnerAccount.criar(" dono@exemplo.com ", "senha-segura-123", passwordEncoder);

        assertEquals("dono@exemplo.com", conta.email());
        assertNotEquals("senha-segura-123", conta.senhaHash());
        assertTrue(passwordEncoder.matches("senha-segura-123", conta.senhaHash()));
    }

    @ParameterizedTest
    @MethodSource("configuracoesInvalidas")
    void rejeitaConfiguracaoInvalida(String email, String senha, String trechoMensagem) {
        IllegalStateException erro = assertThrows(
                IllegalStateException.class,
                () -> OwnerAccount.criar(email, senha, passwordEncoder));

        assertTrue(erro.getMessage().contains(trechoMensagem));
    }

    static Stream<Arguments> configuracoesInvalidas() {
        return Stream.of(
                arguments(null, "senha-segura-123", "OWNER_EMAIL"),
                arguments("   ", "senha-segura-123", "OWNER_EMAIL"),
                arguments("dono@exemplo.com", null, "OWNER_PASSWORD"),
                arguments("dono@exemplo.com", "   ", "OWNER_PASSWORD"),
                arguments("dono@exemplo.com", "123456789", "pelo menos 10"));
    }
}
