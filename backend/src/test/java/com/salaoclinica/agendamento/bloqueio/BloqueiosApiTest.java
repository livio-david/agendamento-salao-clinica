package com.salaoclinica.agendamento.bloqueio;

import com.salaoclinica.agendamento.CadastroApiTestBase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.MediaType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BloqueiosApiTest extends CadastroApiTestBase {

    private static final String PROFISSIONAIS = "/api/profissionais";
    private static final long PROFISSIONAL_INEXISTENTE = 999999L;
    private static final String MENSAGEM_PROFISSIONAL_NAO_ENCONTRADO = "Profissional não encontrado.";
    private static final String MENSAGEM_BLOQUEIO_NAO_ENCONTRADO = "Bloqueio não encontrado.";
    private static final String MENSAGEM_FAIXA_INVERTIDA =
            "O fim do bloqueio deve ser posterior ao início.";
    private static final String MENSAGEM_FIM_NO_PASSADO =
            "O fim do bloqueio deve ser posterior ao instante atual.";
    private static final String MENSAGEM_INICIO_ANTES_DE_HOJE =
            "O início do bloqueio não pode ser anterior ao dia de hoje.";
    private static final ZoneId FUSO_HORARIO = ZoneId.of("America/Sao_Paulo");
    private static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm");

    private long criarProfissional() throws Exception {
        return criar(PROFISSIONAIS, Map.of(
                "nome", "Ana Souza",
                "telefone", "(11) 99999-0000"
        ));
    }

    private String caminho(long profissionalId) {
        return PROFISSIONAIS + "/" + profissionalId + "/bloqueios";
    }

    private Map<String, Object> bloqueio(String inicio, String fim, String motivo) {
        return Map.of(
                "inicio", inicio,
                "fim", fim,
                "motivo", motivo
        );
    }

    private String formatar(LocalDateTime valor) {
        return valor.format(FORMATO_DATA_HORA);
    }

    private static Stream<String> motivosInvalidos() {
        return Stream.of("", "   ", "a".repeat(201));
    }

    private void assertProfissionalNaoEncontrado(long profissionalId, long bloqueioId) throws Exception {
        String caminho = caminho(profissionalId);

        mockMvc.perform(get(caminho))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(MENSAGEM_PROFISSIONAL_NAO_ENCONTRADO));

        mockMvc.perform(post(caminho)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bloqueio("2099-12-20T08:00", "2099-12-20T18:00", "Férias"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(MENSAGEM_PROFISSIONAL_NAO_ENCONTRADO));

        mockMvc.perform(put(caminho + "/{id}", bloqueioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bloqueio("2099-12-20T08:00", "2099-12-20T18:00", "Férias"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(MENSAGEM_PROFISSIONAL_NAO_ENCONTRADO));

        mockMvc.perform(delete(caminho + "/{id}", bloqueioId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(MENSAGEM_PROFISSIONAL_NAO_ENCONTRADO));
    }

    @Test
    void criaEListaBloqueio() throws Exception {
        long profissionalId = criarProfissional();
        String caminho = caminho(profissionalId);

        mockMvc.perform(post(caminho)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bloqueio(
                                "2099-12-20T08:00",
                                "2099-12-20T18:00",
                                "  Férias  "))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.inicio").value("2099-12-20T08:00"))
                .andExpect(jsonPath("$.fim").value("2099-12-20T18:00"))
                .andExpect(jsonPath("$.motivo").value("Férias"));

        mockMvc.perform(get(caminho))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].inicio").value("2099-12-20T08:00"))
                .andExpect(jsonPath("$[0].fim").value("2099-12-20T18:00"))
                .andExpect(jsonPath("$[0].motivo").value("Férias"));
    }

    @Test
    void atualizaEExcluiBloqueio() throws Exception {
        long profissionalId = criarProfissional();
        String caminho = caminho(profissionalId);
        long bloqueioId = criar(caminho, bloqueio(
                "2099-12-20T08:00",
                "2099-12-20T18:00",
                "Férias"
        ));

        mockMvc.perform(put(caminho + "/{id}", bloqueioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bloqueio(
                                "2099-12-21T08:00",
                                "2099-12-21T12:00",
                                "Atestado"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value((int) bloqueioId))
                .andExpect(jsonPath("$.inicio").value("2099-12-21T08:00"))
                .andExpect(jsonPath("$.fim").value("2099-12-21T12:00"))
                .andExpect(jsonPath("$.motivo").value("Atestado"));

        mockMvc.perform(get(caminho))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].inicio").value("2099-12-21T08:00"))
                .andExpect(jsonPath("$[0].motivo").value("Atestado"));

        mockMvc.perform(delete(caminho + "/{id}", bloqueioId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(caminho))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(delete(caminho + "/{id}", bloqueioId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(MENSAGEM_BLOQUEIO_NAO_ENCONTRADO));
    }

    @ParameterizedTest
    @CsvSource({
            "2099-12-20T18:00,2099-12-20T08:00",
            "2099-12-20T08:00,2099-12-20T08:00"
    })
    void rejeitaBloqueioComFaixaInvertida(String inicio, String fim) throws Exception {
        long profissionalId = criarProfissional();

        mockMvc.perform(post(caminho(profissionalId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bloqueio(inicio, fim, "Férias"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
                .andExpect(jsonPath("$.erros.fim").value(MENSAGEM_FAIXA_INVERTIDA));
    }

    @ParameterizedTest
    @MethodSource("motivosInvalidos")
    void rejeitaMotivoInvalido(String motivo) throws Exception {
        long profissionalId = criarProfissional();

        mockMvc.perform(post(caminho(profissionalId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bloqueio(
                                "2099-12-20T08:00",
                                "2099-12-20T18:00",
                                motivo))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
                .andExpect(jsonPath("$.erros.motivo").isNotEmpty());
    }

    @ParameterizedTest
    @CsvSource({
            "2099-12-20 08:00,2099-12-20T18:00,inicio",
            "2099-12-20T08:00,20/12/2026 18:00,fim"
    })
    void rejeitaFormatoDeDataHoraInvalido(String inicio, String fim, String campo) throws Exception {
        long profissionalId = criarProfissional();

        mockMvc.perform(post(caminho(profissionalId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bloqueio(inicio, fim, "Férias"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
                .andExpect(jsonPath("$.erros." + campo)
                        .value("Informe a data e hora no formato AAAA-MM-DDTHH:mm."));
    }

    @Test
    void bloqueiaBloqueiosDeProfissionalInexistenteOuInativo() throws Exception {
        assertProfissionalNaoEncontrado(PROFISSIONAL_INEXISTENTE, 1L);

        long profissionalId = criarProfissional();
        long bloqueioId = criar(caminho(profissionalId), bloqueio(
                "2099-12-20T08:00",
                "2099-12-20T18:00",
                "Férias"
        ));
        mockMvc.perform(delete(PROFISSIONAIS + "/{id}", profissionalId))
                .andExpect(status().isNoContent());

        assertProfissionalNaoEncontrado(profissionalId, bloqueioId);
    }

    @Test
    void rejeitaBloqueioTotalmenteNoPassado() throws Exception {
        LocalDateTime agora = LocalDateTime.now(FUSO_HORARIO);
        long profissionalId = criarProfissional();

        mockMvc.perform(post(caminho(profissionalId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bloqueio(
                                formatar(agora.minusDays(2)),
                                formatar(agora.minusDays(1)),
                                "Férias"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
                .andExpect(jsonPath("$.erros.fim").value(MENSAGEM_FIM_NO_PASSADO))
                .andExpect(jsonPath("$.erros.inicio").value(MENSAGEM_INICIO_ANTES_DE_HOJE));
    }

    @Test
    void rejeitaInicioAntesDeHoje() throws Exception {
        LocalDateTime agora = LocalDateTime.now(FUSO_HORARIO);
        LocalDate hoje = agora.toLocalDate();
        long profissionalId = criarProfissional();

        mockMvc.perform(post(caminho(profissionalId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bloqueio(
                                formatar(hoje.minusDays(1).atTime(8, 0)),
                                formatar(agora.plusDays(1)),
                                "Férias"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
                .andExpect(jsonPath("$.erros.inicio").value(MENSAGEM_INICIO_ANTES_DE_HOJE));
    }

    @Test
    void aceitaInicioHojeMaisCedoComFimNoFuturo() throws Exception {
        LocalDateTime agora = LocalDateTime.now(FUSO_HORARIO);
        String inicio = formatar(agora.toLocalDate().atStartOfDay());
        String fim = formatar(agora.plusHours(2));
        long profissionalId = criarProfissional();

        mockMvc.perform(post(caminho(profissionalId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bloqueio(inicio, fim, "Pausa extraordinária"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.inicio").value(inicio))
                .andExpect(jsonPath("$.fim").value(fim));
    }

    @Test
    void aceitaBloqueioLongoNoFuturo() throws Exception {
        LocalDate hoje = LocalDate.now(FUSO_HORARIO);
        String inicio = formatar(hoje.plusDays(1).atTime(8, 0));
        String fim = formatar(hoje.plusDays(400).atTime(18, 0));
        long profissionalId = criarProfissional();

        mockMvc.perform(post(caminho(profissionalId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bloqueio(inicio, fim, "Licença prolongada"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.inicio").value(inicio))
                .andExpect(jsonPath("$.fim").value(fim));
    }

    @Test
    void rejeitaDatasInvalidasNaAtualizacao() throws Exception {
        LocalDateTime agora = LocalDateTime.now(FUSO_HORARIO);
        LocalDate hoje = agora.toLocalDate();
        long profissionalId = criarProfissional();
        String caminho = caminho(profissionalId);
        long bloqueioId = criar(caminho, bloqueio(
                formatar(hoje.plusDays(10).atTime(8, 0)),
                formatar(hoje.plusDays(10).atTime(18, 0)),
                "Férias"
        ));

        mockMvc.perform(put(caminho + "/{id}", bloqueioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bloqueio(
                                formatar(agora.minusDays(2)),
                                formatar(agora.minusDays(1)),
                                "Férias"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.fim").value(MENSAGEM_FIM_NO_PASSADO));

        mockMvc.perform(put(caminho + "/{id}", bloqueioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bloqueio(
                                formatar(hoje.minusDays(1).atTime(8, 0)),
                                formatar(agora.plusDays(1)),
                                "Férias"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.inicio").value(MENSAGEM_INICIO_ANTES_DE_HOJE));
    }

    @Test
    void naoAcessaBloqueioDeOutroProfissional() throws Exception {
        long profissionalA = criarProfissional();
        long profissionalB = criarProfissional();
        long bloqueioId = criar(caminho(profissionalA), bloqueio(
                "2099-12-20T08:00",
                "2099-12-20T18:00",
                "Férias"
        ));

        mockMvc.perform(get(caminho(profissionalB)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(put(caminho(profissionalB) + "/{id}", bloqueioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bloqueio(
                                "2099-12-21T08:00",
                                "2099-12-21T12:00",
                                "Atestado"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(MENSAGEM_BLOQUEIO_NAO_ENCONTRADO));

        mockMvc.perform(delete(caminho(profissionalB) + "/{id}", bloqueioId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(MENSAGEM_BLOQUEIO_NAO_ENCONTRADO));
    }
}
