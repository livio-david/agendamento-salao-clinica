package com.salaoclinica.agendamento.autenticacao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class TentativasLoginService {

    private static final Logger LOG = LoggerFactory.getLogger(TentativasLoginService.class);
    private static final int MAXIMO_FALHAS = 5;
    private static final Duration BLOQUEIO = Duration.ofMinutes(15);

    private final Clock clock;
    private final ConcurrentHashMap<String, RegistroTentativas> registros = new ConcurrentHashMap<>();

    public TentativasLoginService() {
        this(Clock.systemUTC());
    }

    TentativasLoginService(Clock clock) {
        this.clock = clock;
    }

    public boolean estaBloqueado(String email, String ip) {
        String chave = chave(email, ip);
        RegistroTentativas registro = registros.get(chave);
        if (registro == null || registro.bloqueadoAte() == null) {
            return false;
        }
        if (clock.instant().isBefore(registro.bloqueadoAte())) {
            return true;
        }
        registros.remove(chave, registro);
        return false;
    }

    public void registrarFalha(String email, String ip) {
        String chave = chave(email, ip);
        Instant agora = clock.instant();
        AtomicBoolean bloqueou = new AtomicBoolean(false);
        registros.compute(chave, (ignorada, atual) -> {
            if (atual != null && atual.bloqueadoAte() != null && !agora.isBefore(atual.bloqueadoAte())) {
                atual = null;
            }
            if (atual != null && atual.bloqueadoAte() != null) {
                return atual;
            }
            int falhas = (atual == null ? 0 : atual.falhas()) + 1;
            Instant bloqueadoAte = falhas >= MAXIMO_FALHAS ? agora.plus(BLOQUEIO) : null;
            if (bloqueadoAte != null) {
                bloqueou.set(true);
            }
            return new RegistroTentativas(falhas, bloqueadoAte);
        });
        LOG.warn("Falha de login para email={} ip={}", email, ip);
        if (bloqueou.get()) {
            LOG.warn("Login bloqueado por excesso de tentativas para email={} ip={} por {} minutos",
                    email, ip, BLOQUEIO.toMinutes());
        }
    }

    public void registrarSucesso(String email, String ip) {
        registros.remove(chave(email, ip));
    }

    public void registrarTentativaBloqueada(String email, String ip) {
        LOG.warn("Tentativa de login bloqueada para email={} ip={}", email, ip);
    }

    void limpar() {
        registros.clear();
    }

    private String chave(String email, String ip) {
        String emailNormalizado = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        String ipNormalizado = ip == null ? "desconhecido" : ip;
        return emailNormalizado + "|" + ipNormalizado;
    }

    private record RegistroTentativas(int falhas, Instant bloqueadoAte) {
    }
}
