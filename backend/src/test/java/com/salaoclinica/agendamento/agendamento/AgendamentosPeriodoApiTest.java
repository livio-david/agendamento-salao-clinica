package com.salaoclinica.agendamento.agendamento;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AgendamentosPeriodoApiTest extends AgendamentoApiTestBase {

    private static final String PERIODO = AGENDAMENTOS + "/periodo";
    private static final String SEGUNDA = "2099-12-21";
    private static final String TERCA = "2099-12-22";
    private static final String QUARTA = "2099-12-23";
    private static final String DOMINGO_ANTERIOR = "2099-12-20";
    private static final String MENSAGEM_PERIODO_INVERTIDO =
            "A data de fim deve ser igual ou posterior à data de início.";
    private static final String MENSAGEM_PERIODO_MAXIMO = "O período máximo é de 31 dias.";
    private static final String MENSAGEM_PROFISSIONAL_INVALIDO = "Informe um profissional válido.";

    @Test
    void retornaApenasAgendamentosDoPeriodo() throws Exception {
        long profissionalId = criarProfissional("Ana Souza");
        long servicoId = criarServico("Corte feminino", 60, 120.00);
        long clienteId = criarCliente("Maria Lima");
        criarTurno(profissionalId, 7, "08:00", "12:00");
        criarTurno(profissionalId, 1, "08:00", "12:00");
        criarTurno(profissionalId, 2, "08:00", "12:00");
        criarTurno(profissionalId, 3, "08:00", "12:00");
        criarAgendamento(profissionalId, servicoId, clienteId, DOMINGO_ANTERIOR + "T09:00");
        long segunda = criarAgendamento(profissionalId, servicoId, clienteId, SEGUNDA + "T09:00");
        criarAgendamento(profissionalId, servicoId, clienteId, TERCA + "T10:00");
        criarAgendamento(profissionalId, servicoId, clienteId, QUARTA + "T09:00");

        mockMvc.perform(get(PERIODO)
                        .param("inicio", SEGUNDA)
                        .param("fim", TERCA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value((int) segunda))
                .andExpect(jsonPath("$[0].profissionalNome").value("Ana Souza"))
                .andExpect(jsonPath("$[0].servicoNome").value("Corte feminino"))
                .andExpect(jsonPath("$[0].clienteNome").value("Maria Lima"))
                .andExpect(jsonPath("$[0].clienteTelefone").value("(11) 98888-1111"))
                .andExpect(jsonPath("$[0].inicio").value(SEGUNDA + "T09:00"))
                .andExpect(jsonPath("$[0].fim").value(SEGUNDA + "T10:00"))
                .andExpect(jsonPath("$[0].status").value("AGENDADO"))
                .andExpect(jsonPath("$[0].duracaoMinutos").value(60))
                .andExpect(jsonPath("$[0].preco").value(120.0))
                .andExpect(jsonPath("$[1].inicio").value(TERCA + "T10:00"));
    }

    @Test
    void ordenaPorInicioAscendente() throws Exception {
        long profissionalId = criarProfissional("Ana Souza");
        long servicoId = criarServico("Corte feminino", 60, 120.00);
        long clienteId = criarCliente("Maria Lima");
        criarTurno(profissionalId, 1, "08:00", "12:00");
        criarTurno(profissionalId, 2, "08:00", "12:00");
        long tercaCedo = criarAgendamento(profissionalId, servicoId, clienteId, TERCA + "T09:00");
        long segundaTarde = criarAgendamento(profissionalId, servicoId, clienteId, SEGUNDA + "T11:00");
        long segundaCedo = criarAgendamento(profissionalId, servicoId, clienteId, SEGUNDA + "T09:00");

        mockMvc.perform(get(PERIODO)
                        .param("inicio", SEGUNDA)
                        .param("fim", TERCA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].id").value((int) segundaCedo))
                .andExpect(jsonPath("$[1].id").value((int) segundaTarde))
                .andExpect(jsonPath("$[2].id").value((int) tercaCedo));
    }

    @Test
    void filtraPorProfissional() throws Exception {
        long profissionalA = criarProfissional("Ana Souza");
        long profissionalB = criarProfissional("Bruno Costa");
        long servicoId = criarServico("Corte feminino", 60, 120.00);
        long clienteId = criarCliente("Maria Lima");
        criarTurno(profissionalA, 1, "08:00", "12:00");
        criarTurno(profissionalB, 1, "08:00", "12:00");
        long agendamentoA = criarAgendamento(profissionalA, servicoId, clienteId, SEGUNDA + "T09:00");
        criarAgendamento(profissionalB, servicoId, clienteId, SEGUNDA + "T09:00");

        mockMvc.perform(get(PERIODO)
                        .param("inicio", SEGUNDA)
                        .param("fim", SEGUNDA)
                        .param("profissionalId", String.valueOf(profissionalA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value((int) agendamentoA))
                .andExpect(jsonPath("$[0].profissionalNome").value("Ana Souza"));

        mockMvc.perform(get(PERIODO)
                        .param("inicio", SEGUNDA)
                        .param("fim", SEGUNDA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void incluiCanceladosComStatus() throws Exception {
        long profissionalId = criarProfissional("Ana Souza");
        long servicoId = criarServico("Corte feminino", 60, 120.00);
        long clienteId = criarCliente("Maria Lima");
        criarTurno(profissionalId, 1, "08:00", "12:00");
        long cancelado = criarAgendamento(profissionalId, servicoId, clienteId, SEGUNDA + "T09:00");
        criarAgendamento(profissionalId, servicoId, clienteId, SEGUNDA + "T10:00");
        mockMvc.perform(post(AGENDAMENTOS + "/{id}/cancelar", cancelado))
                .andExpect(status().isOk());

        mockMvc.perform(get(PERIODO)
                        .param("inicio", SEGUNDA)
                        .param("fim", SEGUNDA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].status").value("CANCELADO"))
                .andExpect(jsonPath("$[1].status").value("AGENDADO"));
    }

    @Test
    void rejeitaPeriodoInvertido() throws Exception {
        mockMvc.perform(get(PERIODO)
                        .param("inicio", TERCA)
                        .param("fim", SEGUNDA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
                .andExpect(jsonPath("$.erros.fim").value(MENSAGEM_PERIODO_INVERTIDO));
    }

    @Test
    void rejeitaPeriodoMaiorQue31DiasEAceita31Dias() throws Exception {
        mockMvc.perform(get(PERIODO)
                        .param("inicio", "2099-12-01")
                        .param("fim", "2100-01-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
                .andExpect(jsonPath("$.erros.fim").value(MENSAGEM_PERIODO_MAXIMO));

        mockMvc.perform(get(PERIODO)
                        .param("inicio", "2099-12-01")
                        .param("fim", "2099-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void rejeitaProfissionalInexistenteOuInativo() throws Exception {
        mockMvc.perform(get(PERIODO)
                        .param("inicio", SEGUNDA)
                        .param("fim", SEGUNDA)
                        .param("profissionalId", "999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Profissional não encontrado."));

        long inativo = criarProfissional("Ana Souza");
        mockMvc.perform(delete(PROFISSIONAIS + "/{id}", inativo))
                .andExpect(status().is2xxSuccessful());
        mockMvc.perform(get(PERIODO)
                        .param("inicio", SEGUNDA)
                        .param("fim", SEGUNDA)
                        .param("profissionalId", String.valueOf(inativo)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Profissional não encontrado."));
    }

    @Test
    void rejeitaParametrosInvalidos() throws Exception {
        mockMvc.perform(get(PERIODO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
                .andExpect(jsonPath("$.erros.inicio").value("Informe a data de início."))
                .andExpect(jsonPath("$.erros.fim").value("Informe a data de fim."));

        mockMvc.perform(get(PERIODO)
                        .param("inicio", "21/12/2099")
                        .param("fim", TERCA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.inicio")
                        .value("Informe a data no formato AAAA-MM-DD."));

        mockMvc.perform(get(PERIODO)
                        .param("inicio", SEGUNDA)
                        .param("fim", TERCA)
                        .param("profissionalId", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.profissionalId").value(MENSAGEM_PROFISSIONAL_INVALIDO));
    }
}
