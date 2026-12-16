package com.salaoclinica.agendamento.bloqueio;

import com.salaoclinica.agendamento.profissional.ProfissionalService;
import com.salaoclinica.agendamento.shared.Texto;
import com.salaoclinica.agendamento.web.DadosInvalidosException;
import com.salaoclinica.agendamento.web.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class BloqueioService {

    private static final int LIMITE_MOTIVO = 200;
    private static final String MENSAGEM_NAO_ENCONTRADO = "Bloqueio não encontrado.";
    private static final String MENSAGEM_MOTIVO_OBRIGATORIO = "Informe o motivo do bloqueio.";
    private static final String MENSAGEM_MOTIVO_TAMANHO =
            "O motivo deve ter no máximo 200 caracteres.";
    private static final String MENSAGEM_FORMATO_DATA_HORA =
            "Informe a data e hora no formato AAAA-MM-DDTHH:mm.";
    private static final String MENSAGEM_FAIXA_INVERTIDA =
            "O fim do bloqueio deve ser posterior ao início.";
    private static final String MENSAGEM_FIM_NO_PASSADO =
            "O fim do bloqueio deve ser posterior ao instante atual.";
    private static final String MENSAGEM_INICIO_ANTES_DE_HOJE =
            "O início do bloqueio não pode ser anterior ao dia de hoje.";
    private static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm")
                    .withResolverStyle(ResolverStyle.STRICT);

    private final BloqueioRepository repositorio;
    private final ProfissionalService profissionalService;
    private final Clock relogio;

    public BloqueioService(
            BloqueioRepository repositorio,
            ProfissionalService profissionalService,
            Clock relogio) {
        this.repositorio = repositorio;
        this.profissionalService = profissionalService;
        this.relogio = relogio;
    }

    @Transactional(readOnly = true)
    public List<BloqueioResponse> listar(Long profissionalId) {
        profissionalService.exigirAtivo(profissionalId);
        return repositorio.findByProfissionalIdOrderByInicioAsc(profissionalId)
                .stream()
                .map(BloqueioResponse::de)
                .toList();
    }

    @Transactional
    public BloqueioResponse criar(Long profissionalId, BloqueioRequest requisicao) {
        profissionalService.exigirAtivo(profissionalId);
        LocalDateTime inicio = lerDataHora(requisicao.inicio(), "inicio");
        LocalDateTime fim = lerDataHora(requisicao.fim(), "fim");
        validarFaixa(inicio, fim);
        validarDatas(inicio, fim);
        String motivo = validarMotivo(requisicao.motivo());

        Bloqueio bloqueio = new Bloqueio(profissionalId, inicio, fim, motivo);
        return BloqueioResponse.de(repositorio.save(bloqueio));
    }

    @Transactional
    public BloqueioResponse atualizar(
            Long profissionalId,
            Long bloqueioId,
            BloqueioRequest requisicao) {
        profissionalService.exigirAtivo(profissionalId);
        Bloqueio bloqueio = buscarDoProfissional(profissionalId, bloqueioId);
        LocalDateTime inicio = lerDataHora(requisicao.inicio(), "inicio");
        LocalDateTime fim = lerDataHora(requisicao.fim(), "fim");
        validarFaixa(inicio, fim);
        validarDatas(inicio, fim);
        String motivo = validarMotivo(requisicao.motivo());

        bloqueio.atualizar(inicio, fim, motivo);
        return BloqueioResponse.de(bloqueio);
    }

    @Transactional
    public void excluir(Long profissionalId, Long bloqueioId) {
        profissionalService.exigirAtivo(profissionalId);
        repositorio.delete(buscarDoProfissional(profissionalId, bloqueioId));
    }

    @Transactional(readOnly = true)
    public boolean existeBloqueioNoIntervalo(Long profissionalId, LocalDateTime inicio, LocalDateTime fim) {
        return repositorio.existsByProfissionalIdAndInicioLessThanAndFimGreaterThan(
                profissionalId,
                fim,
                inicio);
    }

    private Bloqueio buscarDoProfissional(Long profissionalId, Long bloqueioId) {
        return repositorio.findByIdAndProfissionalId(bloqueioId, profissionalId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(MENSAGEM_NAO_ENCONTRADO));
    }

    private LocalDateTime lerDataHora(String valor, String campo) {
        try {
            return LocalDateTime.parse(valor.trim(), FORMATO_DATA_HORA);
        } catch (DateTimeParseException excecao) {
            throw new DadosInvalidosException(campo, MENSAGEM_FORMATO_DATA_HORA);
        }
    }

    private void validarFaixa(LocalDateTime inicio, LocalDateTime fim) {
        if (!inicio.isBefore(fim)) {
            throw new DadosInvalidosException("fim", MENSAGEM_FAIXA_INVERTIDA);
        }
    }

    private void validarDatas(LocalDateTime inicio, LocalDateTime fim) {
        LocalDateTime agora = LocalDateTime.now(relogio);
        Map<String, String> erros = new LinkedHashMap<>();
        if (!fim.isAfter(agora)) {
            erros.put("fim", MENSAGEM_FIM_NO_PASSADO);
        }
        if (inicio.toLocalDate().isBefore(agora.toLocalDate())) {
            erros.put("inicio", MENSAGEM_INICIO_ANTES_DE_HOJE);
        }
        if (!erros.isEmpty()) {
            throw new DadosInvalidosException(erros);
        }
    }

    private String validarMotivo(String valor) {
        String motivo = Texto.obrigatorio(valor);
        if (motivo == null || motivo.isBlank()) {
            throw new DadosInvalidosException("motivo", MENSAGEM_MOTIVO_OBRIGATORIO);
        }
        if (motivo.length() > LIMITE_MOTIVO) {
            throw new DadosInvalidosException("motivo", MENSAGEM_MOTIVO_TAMANHO);
        }
        return motivo;
    }
}
