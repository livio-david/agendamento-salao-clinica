package com.salaoclinica.agendamento.agendamento;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AgendamentosConflitoApiTest extends AgendamentoApiTestBase {

    private static final String DIA = "2099-12-21";

    @Test
    void rejeitaSobreposicaoComOutroAgendadoDoMesmoProfissional() throws Exception {
        long profissionalId = criarProfissional("Ana Souza");
        long servicoId = criarServico("Corte feminino", 60, 120.00);
        long clienteId = criarCliente("Maria Lima");
        criarTurno(profissionalId, 1, "08:00", "12:00");
        criarAgendamento(profissionalId, servicoId, clienteId, DIA + "T09:00");

        mockMvc.perform(post(AGENDAMENTOS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requisicao(
                                profissionalId,
                                servicoId,
                                clienteId,
                                DIA + "T09:30"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("Horário indisponível."))
                .andExpect(jsonPath("$.erros.inicio").value(MENSAGEM_SOBREPOSICAO));
    }

    @Test
    void aceitaAgendamentosEncostados() throws Exception {
        long profissionalId = criarProfissional("Ana Souza");
        long servicoId = criarServico("Corte feminino", 60, 120.00);
        long clienteId = criarCliente("Maria Lima");
        criarTurno(profissionalId, 1, "08:00", "12:00");
        criarAgendamento(profissionalId, servicoId, clienteId, DIA + "T09:00");

        mockMvc.perform(post(AGENDAMENTOS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requisicao(
                                profissionalId,
                                servicoId,
                                clienteId,
                                DIA + "T10:00"))))
                .andExpect(status().isCreated());
        mockMvc.perform(post(AGENDAMENTOS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requisicao(
                                profissionalId,
                                servicoId,
                                clienteId,
                                DIA + "T08:00"))))
                .andExpect(status().isCreated());
    }

    @Test
    void aceitaInicioEFimNosLimitesDoTurno() throws Exception {
        long profissionalId = criarProfissional("Ana Souza");
        long servicoId = criarServico("Corte feminino", 60, 120.00);
        long clienteId = criarCliente("Maria Lima");
        criarTurno(profissionalId, 1, "08:00", "12:00");

        mockMvc.perform(post(AGENDAMENTOS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requisicao(
                                profissionalId,
                                servicoId,
                                clienteId,
                                DIA + "T08:00"))))
                .andExpect(status().isCreated());
        mockMvc.perform(post(AGENDAMENTOS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requisicao(
                                profissionalId,
                                servicoId,
                                clienteId,
                                DIA + "T11:00"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fim").value(DIA + "T12:00"));
    }

    @ParameterizedTest
    @CsvSource({
            "2099-12-21T07:30",
            "2099-12-21T11:30",
            "2099-12-22T09:00"
    })
    void rejeitaAgendamentoForaDoExpediente(String inicio) throws Exception {
        long profissionalId = criarProfissional("Ana Souza");
        long servicoId = criarServico("Corte feminino", 60, 120.00);
        long clienteId = criarCliente("Maria Lima");
        criarAgendaPadrao(profissionalId);

        mockMvc.perform(post(AGENDAMENTOS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requisicao(
                                profissionalId,
                                servicoId,
                                clienteId,
                                inicio))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
                .andExpect(jsonPath("$.erros.inicio").value(MENSAGEM_FORA_DO_EXPEDIENTE));
    }

    @Test
    void rejeitaAgendamentoQueAtravessaAPausaDoAlmoco() throws Exception {
        long profissionalId = criarProfissional("Ana Souza");
        long servicoId = criarServico("Corte feminino", 60, 120.00);
        long clienteId = criarCliente("Maria Lima");
        criarAgendaPadrao(profissionalId);

        mockMvc.perform(post(AGENDAMENTOS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requisicao(
                                profissionalId,
                                servicoId,
                                clienteId,
                                DIA + "T11:30"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
                .andExpect(jsonPath("$.erros.inicio").value(MENSAGEM_FORA_DO_EXPEDIENTE));
    }

    @Test
    void rejeitaSobreposicaoComBloqueioEAceitaEncostado() throws Exception {
        long profissionalId = criarProfissional("Ana Souza");
        long servicoId = criarServico("Corte feminino", 60, 120.00);
        long clienteId = criarCliente("Maria Lima");
        criarTurno(profissionalId, 1, "08:00", "12:00");
        criarBloqueio(profissionalId, DIA + "T09:30", DIA + "T10:30");

        mockMvc.perform(post(AGENDAMENTOS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requisicao(
                                profissionalId,
                                servicoId,
                                clienteId,
                                DIA + "T09:00"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("Horário indisponível."))
                .andExpect(jsonPath("$.erros.inicio").value(MENSAGEM_BLOQUEIO));

        mockMvc.perform(post(AGENDAMENTOS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requisicao(
                                profissionalId,
                                servicoId,
                                clienteId,
                                DIA + "T10:30"))))
                .andExpect(status().isCreated());
    }

    @Test
    void edicaoIgnoraProprioAgendamentoERejeitaConflito() throws Exception {
        long profissionalId = criarProfissional("Ana Souza");
        long servicoId = criarServico("Corte feminino", 60, 120.00);
        long clienteId = criarCliente("Maria Lima");
        criarTurno(profissionalId, 1, "08:00", "12:00");
        long agendamentoId = criarAgendamento(profissionalId, servicoId, clienteId, DIA + "T09:00");
        criarAgendamento(profissionalId, servicoId, clienteId, DIA + "T11:00");

        mockMvc.perform(put(AGENDAMENTOS + "/{id}", agendamentoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requisicao(
                                profissionalId,
                                servicoId,
                                clienteId,
                                DIA + "T09:00"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inicio").value(DIA + "T09:00"))
                .andExpect(jsonPath("$.fim").value(DIA + "T10:00"));

        mockMvc.perform(put(AGENDAMENTOS + "/{id}", agendamentoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requisicao(
                                profissionalId,
                                servicoId,
                                clienteId,
                                DIA + "T10:30"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erros.inicio").value(MENSAGEM_SOBREPOSICAO));
    }
}
