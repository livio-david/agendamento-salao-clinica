package com.salaoclinica.agendamento.horariotrabalho;

import com.salaoclinica.agendamento.CadastroApiTestBase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.MediaType;

import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class HorariosTrabalhoApiTest extends CadastroApiTestBase {

    private static final String PROFISSIONAIS = "/api/profissionais";
    private static final long PROFISSIONAL_INEXISTENTE = 999999L;
    private static final String MENSAGEM_PROFISSIONAL_NAO_ENCONTRADO = "Profissional não encontrado.";
    private static final String MENSAGEM_HORARIO_NAO_ENCONTRADO = "Horário de trabalho não encontrado.";
    private static final String MENSAGEM_FAIXA_INVERTIDA =
            "O horário de fim deve ser posterior ao horário de início.";
    private static final String MENSAGEM_SOBREPOSICAO =
            "Já existe um turno nesse intervalo para este profissional neste dia.";

    private long criarProfissional() throws Exception {
        return criar(PROFISSIONAIS, Map.of(
                "nome", "Ana Souza",
                "telefone", "(11) 99999-0000"
        ));
    }

    private String caminho(long profissionalId) {
        return PROFISSIONAIS + "/" + profissionalId + "/horarios-trabalho";
    }

    private Map<String, Object> horario(int diaSemana, String horaInicio, String horaFim) {
        return Map.of(
                "diaSemana", diaSemana,
                "horaInicio", horaInicio,
                "horaFim", horaFim
        );
    }

    private void assertProfissionalNaoEncontrado(long profissionalId, long horarioId) throws Exception {
        String caminho = caminho(profissionalId);

        mockMvc.perform(get(caminho))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(MENSAGEM_PROFISSIONAL_NAO_ENCONTRADO));

        mockMvc.perform(post(caminho)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(horario(1, "08:00", "12:00"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(MENSAGEM_PROFISSIONAL_NAO_ENCONTRADO));

        mockMvc.perform(put(caminho + "/{id}", horarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(horario(1, "08:00", "12:00"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(MENSAGEM_PROFISSIONAL_NAO_ENCONTRADO));

        mockMvc.perform(delete(caminho + "/{id}", horarioId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(MENSAGEM_PROFISSIONAL_NAO_ENCONTRADO));
    }

    @Test
    void criaEListaHorarioDeTrabalho() throws Exception {
        long profissionalId = criarProfissional();
        String caminho = caminho(profissionalId);

        mockMvc.perform(post(caminho)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(horario(1, "08:00", "12:00"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.diaSemana").value(1))
                .andExpect(jsonPath("$.horaInicio").value("08:00"))
                .andExpect(jsonPath("$.horaFim").value("12:00"));

        mockMvc.perform(get(caminho))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].diaSemana").value(1))
                .andExpect(jsonPath("$[0].horaInicio").value("08:00"))
                .andExpect(jsonPath("$[0].horaFim").value("12:00"));
    }

    @Test
    void aceitaDoisTurnosNoMesmoDia() throws Exception {
        long profissionalId = criarProfissional();
        String caminho = caminho(profissionalId);

        criar(caminho, horario(1, "08:00", "12:00"));
        criar(caminho, horario(1, "13:00", "18:00"));

        mockMvc.perform(get(caminho))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].horaInicio").value("08:00"))
                .andExpect(jsonPath("$[0].horaFim").value("12:00"))
                .andExpect(jsonPath("$[1].horaInicio").value("13:00"))
                .andExpect(jsonPath("$[1].horaFim").value("18:00"));
    }

    @Test
    void aceitaFaixasEncostadasNoMesmoDia() throws Exception {
        long profissionalId = criarProfissional();
        String caminho = caminho(profissionalId);

        criar(caminho, horario(1, "08:00", "12:00"));

        mockMvc.perform(post(caminho)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(horario(1, "12:00", "18:00"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.horaInicio").value("12:00"))
                .andExpect(jsonPath("$.horaFim").value("18:00"));

        mockMvc.perform(get(caminho))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @ParameterizedTest
    @CsvSource({"12:00,08:00", "09:00,09:00"})
    void rejeitaFaixaInvertida(String horaInicio, String horaFim) throws Exception {
        long profissionalId = criarProfissional();

        mockMvc.perform(post(caminho(profissionalId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(horario(1, horaInicio, horaFim))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
                .andExpect(jsonPath("$.erros.horaFim").value(MENSAGEM_FAIXA_INVERTIDA));
    }

    @Test
    void rejeitaSobreposicaoNoMesmoDiaEAceitaEmOutroDia() throws Exception {
        long profissionalId = criarProfissional();
        String caminho = caminho(profissionalId);
        criar(caminho, horario(1, "08:00", "12:00"));

        mockMvc.perform(post(caminho)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(horario(1, "11:00", "13:00"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
                .andExpect(jsonPath("$.erros.horaInicio").value(MENSAGEM_SOBREPOSICAO));

        mockMvc.perform(post(caminho)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(horario(2, "08:00", "12:00"))))
                .andExpect(status().isCreated());
    }

    @ParameterizedTest
    @CsvSource({"8:00,12:00,horaInicio", "08:00,25:00,horaFim"})
    void rejeitaFormatoDeHoraInvalido(String horaInicio, String horaFim, String campo) throws Exception {
        long profissionalId = criarProfissional();

        mockMvc.perform(post(caminho(profissionalId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(horario(1, horaInicio, horaFim))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
                .andExpect(jsonPath("$.erros." + campo).value("Informe o horário no formato HH:mm."));
    }

    @Test
    void atualizaHorarioIgnorandoProprioIntervaloERejeitaSobreposicao() throws Exception {
        long profissionalId = criarProfissional();
        String caminho = caminho(profissionalId);
        long primeiroId = criar(caminho, horario(1, "08:00", "12:00"));

        mockMvc.perform(put(caminho + "/{id}", primeiroId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(horario(1, "09:00", "11:00"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value((int) primeiroId))
                .andExpect(jsonPath("$.horaInicio").value("09:00"))
                .andExpect(jsonPath("$.horaFim").value("11:00"));

        long segundoId = criar(caminho, horario(1, "13:00", "17:00"));

        mockMvc.perform(put(caminho + "/{id}", segundoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(horario(1, "10:00", "14:00"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
                .andExpect(jsonPath("$.erros.horaInicio").value(MENSAGEM_SOBREPOSICAO));

        mockMvc.perform(get(caminho))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].horaInicio").value("09:00"))
                .andExpect(jsonPath("$[1].horaInicio").value("13:00"));
    }

    @Test
    void excluiHorarioERetornaNaoEncontradoAoRepetir() throws Exception {
        long profissionalId = criarProfissional();
        String caminho = caminho(profissionalId);
        long horarioId = criar(caminho, horario(1, "08:00", "12:00"));

        mockMvc.perform(delete(caminho + "/{id}", horarioId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(caminho))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(delete(caminho + "/{id}", horarioId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(MENSAGEM_HORARIO_NAO_ENCONTRADO));
    }

    @Test
    void bloqueiaExpedienteDeProfissionalInexistenteOuInativo() throws Exception {
        assertProfissionalNaoEncontrado(PROFISSIONAL_INEXISTENTE, 1L);

        long profissionalId = criarProfissional();
        long horarioId = criar(caminho(profissionalId), horario(1, "08:00", "12:00"));
        mockMvc.perform(delete(PROFISSIONAIS + "/{id}", profissionalId))
                .andExpect(status().isNoContent());

        assertProfissionalNaoEncontrado(profissionalId, horarioId);
    }

    @Test
    void naoAcessaHorarioDeOutroProfissional() throws Exception {
        long profissionalA = criarProfissional();
        long profissionalB = criarProfissional();
        long horarioId = criar(caminho(profissionalA), horario(1, "08:00", "12:00"));

        mockMvc.perform(get(caminho(profissionalB)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(put(caminho(profissionalB) + "/{id}", horarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(horario(1, "09:00", "11:00"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(MENSAGEM_HORARIO_NAO_ENCONTRADO));

        mockMvc.perform(delete(caminho(profissionalB) + "/{id}", horarioId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(MENSAGEM_HORARIO_NAO_ENCONTRADO));
    }
}
