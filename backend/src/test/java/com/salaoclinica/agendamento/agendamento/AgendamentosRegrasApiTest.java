package com.salaoclinica.agendamento.agendamento;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AgendamentosRegrasApiTest extends AgendamentoApiTestBase {

    private static final String DIA = "2099-12-21";

    @Test
    void rejeitaCamposInvalidosEFormatos() throws Exception {
        long profissionalId = criarProfissional("Ana Souza");
        long servicoId = criarServico("Corte feminino", 60, 120.00);
        long clienteId = criarCliente("Maria Lima");

        mockMvc.perform(post(AGENDAMENTOS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
                .andExpect(jsonPath("$.erros.profissionalId").value("Informe o profissional."))
                .andExpect(jsonPath("$.erros.servicoId").value("Informe o serviço."))
                .andExpect(jsonPath("$.erros.clienteId").value("Informe o cliente."))
                .andExpect(jsonPath("$.erros.inicio").value("Informe o início do agendamento."));

        mockMvc.perform(post(AGENDAMENTOS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requisicao(
                                profissionalId,
                                servicoId,
                                clienteId,
                                "21/12/2099 09:00"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.inicio").value(MENSAGEM_FORMATO_DATA_HORA));

        mockMvc.perform(get(AGENDAMENTOS)
                        .param("profissionalId", String.valueOf(profissionalId))
                        .param("data", "21/12/2099"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
                .andExpect(jsonPath("$.erros.data").value(MENSAGEM_FORMATO_DATA));
    }

    @Test
    void retornaNaoEncontradoParaAgendamentoInexistente() throws Exception {
        long profissionalId = criarProfissional("Ana Souza");
        long servicoId = criarServico("Corte feminino", 60, 120.00);
        long clienteId = criarCliente("Maria Lima");

        mockMvc.perform(put(AGENDAMENTOS + "/{id}", 999999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requisicao(
                                profissionalId,
                                servicoId,
                                clienteId,
                                DIA + "T09:00"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(MENSAGEM_NAO_ENCONTRADO));

        mockMvc.perform(post(AGENDAMENTOS + "/{id}/cancelar", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(MENSAGEM_NAO_ENCONTRADO));
    }

    @Test
    void rejeitaInicioNoPassado() throws Exception {
        long profissionalId = criarProfissional("Ana Souza");
        long servicoId = criarServico("Corte feminino", 60, 120.00);
        long clienteId = criarCliente("Maria Lima");
        LocalDateTime passado = LocalDateTime.now(FUSO_HORARIO).minusDays(1);

        mockMvc.perform(post(AGENDAMENTOS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requisicao(
                                profissionalId,
                                servicoId,
                                clienteId,
                                formatar(passado)))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
                .andExpect(jsonPath("$.erros.inicio").value(MENSAGEM_INICIO_NO_PASSADO));
    }

    @Test
    void rejeitaCadastrosInexistentesOuInativos() throws Exception {
        long profissionalAtivo = criarProfissional("Ana Souza");
        long servicoAtivo = criarServico("Corte feminino", 60, 120.00);
        long clienteAtivo = criarCliente("Maria Lima");
        criarTurno(profissionalAtivo, 1, "08:00", "12:00");

        long clienteInativo = criarCliente("Cliente inativo");
        mockMvc.perform(delete(CLIENTES + "/{id}", clienteInativo)).andExpect(status().isNoContent());
        mockMvc.perform(post(AGENDAMENTOS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requisicao(
                                profissionalAtivo,
                                servicoAtivo,
                                clienteInativo,
                                DIA + "T09:00"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Cliente não encontrado."));

        long servicoInativo = criarServico("Serviço inativo", 30, 50.00);
        mockMvc.perform(delete(SERVICOS + "/{id}", servicoInativo)).andExpect(status().isNoContent());
        mockMvc.perform(post(AGENDAMENTOS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requisicao(
                                profissionalAtivo,
                                servicoInativo,
                                clienteAtivo,
                                DIA + "T09:00"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Serviço não encontrado."));

        long profissionalInativo = criarProfissional("Profissional inativo");
        mockMvc.perform(delete(PROFISSIONAIS + "/{id}", profissionalInativo)).andExpect(status().isNoContent());
        mockMvc.perform(post(AGENDAMENTOS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requisicao(
                                profissionalInativo,
                                servicoAtivo,
                                clienteAtivo,
                                DIA + "T09:00"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Profissional não encontrado."));
    }

    @Test
    void edicaoAtualizaSnapshotQuandoTrocaServico() throws Exception {
        long profissionalId = criarProfissional("Ana Souza");
        long servicoA = criarServico("Corte feminino", 60, 120.00);
        long servicoB = criarServico("Escova", 30, 80.00);
        long clienteA = criarCliente("Maria Lima");
        long clienteB = criarCliente("João Pereira");
        criarTurno(profissionalId, 1, "08:00", "12:00");
        long agendamentoId = criarAgendamento(profissionalId, servicoA, clienteA, DIA + "T09:00");

        mockMvc.perform(put(AGENDAMENTOS + "/{id}", agendamentoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requisicao(
                                profissionalId,
                                servicoB,
                                clienteB,
                                DIA + "T10:00"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.servicoNome").value("Escova"))
                .andExpect(jsonPath("$.clienteNome").value("João Pereira"))
                .andExpect(jsonPath("$.inicio").value(DIA + "T10:00"))
                .andExpect(jsonPath("$.fim").value(DIA + "T10:30"))
                .andExpect(jsonPath("$.duracaoMinutos").value(30))
                .andExpect(jsonPath("$.preco").value(80.0));
    }

    @Test
    void rejeitaEdicaoDeAgendamentoCancelado() throws Exception {
        long profissionalId = criarProfissional("Ana Souza");
        long servicoId = criarServico("Corte feminino", 60, 120.00);
        long clienteId = criarCliente("Maria Lima");
        criarTurno(profissionalId, 1, "08:00", "12:00");
        long agendamentoId = criarAgendamento(profissionalId, servicoId, clienteId, DIA + "T09:00");
        mockMvc.perform(post(AGENDAMENTOS + "/{id}/cancelar", agendamentoId))
                .andExpect(status().isOk());

        mockMvc.perform(put(AGENDAMENTOS + "/{id}", agendamentoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requisicao(
                                profissionalId,
                                servicoId,
                                clienteId,
                                DIA + "T09:00"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value(MENSAGEM_CANCELADO));
    }
}
