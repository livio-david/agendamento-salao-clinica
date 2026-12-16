package com.salaoclinica.agendamento.agendamento;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AgendamentosApiTest extends AgendamentoApiTestBase {

    private static final String DIA = "2099-12-21";

    @Test
    void criaAgendamentoComFimCalculado() throws Exception {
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
                                DIA + "T09:00"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.profissionalNome").value("Ana Souza"))
                .andExpect(jsonPath("$.servicoNome").value("Corte feminino"))
                .andExpect(jsonPath("$.clienteNome").value("Maria Lima"))
                .andExpect(jsonPath("$.clienteTelefone").value("(11) 98888-1111"))
                .andExpect(jsonPath("$.inicio").value(DIA + "T09:00"))
                .andExpect(jsonPath("$.fim").value(DIA + "T10:00"))
                .andExpect(jsonPath("$.status").value("AGENDADO"))
                .andExpect(jsonPath("$.duracaoMinutos").value(60))
                .andExpect(jsonPath("$.preco").value(120.0));

        mockMvc.perform(get(AGENDAMENTOS)
                        .param("profissionalId", String.valueOf(profissionalId))
                        .param("data", DIA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].fim").value(DIA + "T10:00"));
    }

    @Test
    void mantemSnapshotAposAlteracaoDoServico() throws Exception {
        long profissionalId = criarProfissional("Ana Souza");
        long servicoId = criarServico("Corte feminino", 60, 120.00);
        long clienteId = criarCliente("Maria Lima");
        criarTurno(profissionalId, 1, "08:00", "12:00");
        criarAgendamento(profissionalId, servicoId, clienteId, DIA + "T09:00");

        mockMvc.perform(put(SERVICOS + "/{id}", servicoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "nome", "Corte atualizado",
                                "duracaoMinutos", 30,
                                "preco", 200.00))))
                .andExpect(status().isOk());

        mockMvc.perform(get(AGENDAMENTOS)
                        .param("profissionalId", String.valueOf(profissionalId))
                        .param("data", DIA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fim").value(DIA + "T10:00"))
                .andExpect(jsonPath("$[0].duracaoMinutos").value(60))
                .andExpect(jsonPath("$[0].preco").value(120.0));
    }

    @Test
    void cancelaLiberaHorarioEMantemRegistro() throws Exception {
        long profissionalId = criarProfissional("Ana Souza");
        long servicoId = criarServico("Corte feminino", 60, 120.00);
        long clienteId = criarCliente("Maria Lima");
        criarTurno(profissionalId, 1, "08:00", "12:00");
        long agendamentoId = criarAgendamento(profissionalId, servicoId, clienteId, DIA + "T09:00");

        mockMvc.perform(post(AGENDAMENTOS + "/{id}/cancelar", agendamentoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADO"));

        mockMvc.perform(get(AGENDAMENTOS)
                        .param("profissionalId", String.valueOf(profissionalId))
                        .param("data", DIA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status").value("CANCELADO"));

        mockMvc.perform(post(AGENDAMENTOS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requisicao(
                                profissionalId,
                                servicoId,
                                clienteId,
                                DIA + "T09:00"))))
                .andExpect(status().isCreated());
    }

    @Test
    void cancelamentoEhIdempotente() throws Exception {
        long profissionalId = criarProfissional("Ana Souza");
        long servicoId = criarServico("Corte feminino", 60, 120.00);
        long clienteId = criarCliente("Maria Lima");
        criarTurno(profissionalId, 1, "08:00", "12:00");
        long agendamentoId = criarAgendamento(profissionalId, servicoId, clienteId, DIA + "T09:00");

        mockMvc.perform(post(AGENDAMENTOS + "/{id}/cancelar", agendamentoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADO"));
        mockMvc.perform(post(AGENDAMENTOS + "/{id}/cancelar", agendamentoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADO"));

        mockMvc.perform(get(AGENDAMENTOS)
                        .param("profissionalId", String.valueOf(profissionalId))
                        .param("data", DIA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void aceitaProfissionaisDiferentesNoMesmoHorario() throws Exception {
        long profissionalA = criarProfissional("Ana Souza");
        long profissionalB = criarProfissional("Bruno Costa");
        long servicoId = criarServico("Corte feminino", 60, 120.00);
        long clienteId = criarCliente("Maria Lima");
        criarTurno(profissionalA, 1, "08:00", "12:00");
        criarTurno(profissionalB, 1, "08:00", "12:00");

        mockMvc.perform(post(AGENDAMENTOS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requisicao(
                                profissionalA,
                                servicoId,
                                clienteId,
                                DIA + "T09:00"))))
                .andExpect(status().isCreated());
        mockMvc.perform(post(AGENDAMENTOS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requisicao(
                                profissionalB,
                                servicoId,
                                clienteId,
                                DIA + "T09:00"))))
                .andExpect(status().isCreated());
    }

    @Test
    void listaPorProfissionalEDiaIncluindoCanceladosOrdenado() throws Exception {
        long profissionalA = criarProfissional("Ana Souza");
        long profissionalB = criarProfissional("Bruno Costa");
        long servicoId = criarServico("Corte feminino", 60, 120.00);
        long clienteId = criarCliente("Maria Lima");
        criarTurno(profissionalA, 1, "08:00", "12:00");
        criarTurno(profissionalB, 1, "08:00", "12:00");
        long maisTarde = criarAgendamento(profissionalA, servicoId, clienteId, DIA + "T11:00");
        long maisCedo = criarAgendamento(profissionalA, servicoId, clienteId, DIA + "T09:00");
        criarAgendamento(profissionalB, servicoId, clienteId, DIA + "T09:00");
        mockMvc.perform(post(AGENDAMENTOS + "/{id}/cancelar", maisCedo))
                .andExpect(status().isOk());

        mockMvc.perform(get(AGENDAMENTOS)
                        .param("profissionalId", String.valueOf(profissionalA))
                        .param("data", DIA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value((int) maisCedo))
                .andExpect(jsonPath("$[0].inicio").value(DIA + "T09:00"))
                .andExpect(jsonPath("$[0].status").value("CANCELADO"))
                .andExpect(jsonPath("$[1].id").value((int) maisTarde))
                .andExpect(jsonPath("$[1].status").value("AGENDADO"));

        mockMvc.perform(get(AGENDAMENTOS)
                        .param("profissionalId", String.valueOf(profissionalA))
                        .param("data", "2099-12-22"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(get(AGENDAMENTOS)
                        .param("profissionalId", String.valueOf(profissionalB))
                        .param("data", DIA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

}
