package com.salaoclinica.agendamento.autenticacao;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TentativasLoginServiceTest {

    private static final String EMAIL = "dono@exemplo.com";
    private static final String IP = "127.0.0.1";

    @Test
    void bloqueiaPor15MinutosEDepoisLibera() {
        RelogioMutavel relogio = new RelogioMutavel(Instant.parse("2026-01-01T12:00:00Z"));
        TentativasLoginService service = new TentativasLoginService(relogio);

        for (int tentativa = 0; tentativa < 4; tentativa++) {
            service.registrarFalha(EMAIL, IP);
            assertFalse(service.estaBloqueado(EMAIL, IP));
        }

        service.registrarFalha(EMAIL, IP);
        assertTrue(service.estaBloqueado(EMAIL, IP));

        relogio.avancar(Duration.ofMinutes(14).plusSeconds(59));
        assertTrue(service.estaBloqueado(EMAIL, IP));

        relogio.avancar(Duration.ofSeconds(1));
        assertFalse(service.estaBloqueado(EMAIL, IP));
    }

    private static final class RelogioMutavel extends Clock {

        private Instant instante;

        private RelogioMutavel(Instant instante) {
            this.instante = instante;
        }

        void avancar(Duration duracao) {
            instante = instante.plus(duracao);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instante;
        }
    }
}
