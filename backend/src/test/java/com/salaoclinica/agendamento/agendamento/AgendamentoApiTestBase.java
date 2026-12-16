package com.salaoclinica.agendamento.agendamento;

import com.salaoclinica.agendamento.CadastroApiTestBase;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;

abstract class AgendamentoApiTestBase extends CadastroApiTestBase {

    protected static final String AGENDAMENTOS = "/api/agendamentos";
    protected static final String PROFISSIONAIS = "/api/profissionais";
    protected static final String SERVICOS = "/api/servicos";
    protected static final String CLIENTES = "/api/clientes";
    protected static final String MENSAGEM_FORA_DO_EXPEDIENTE =
            "O agendamento deve estar inteiramente dentro de um turno do expediente do profissional.";
    protected static final String MENSAGEM_BLOQUEIO =
            "O horário está bloqueado para este profissional.";
    protected static final String MENSAGEM_SOBREPOSICAO =
            "Já existe um agendamento neste horário para este profissional.";
    protected static final String MENSAGEM_CANCELADO =
            "Agendamento cancelado não pode ser editado.";
    protected static final String MENSAGEM_INICIO_NO_PASSADO =
            "O início do agendamento deve ser no futuro.";
    protected static final String MENSAGEM_NAO_ENCONTRADO = "Agendamento não encontrado.";
    protected static final String MENSAGEM_FORMATO_DATA_HORA =
            "Informe a data e hora no formato AAAA-MM-DDTHH:mm.";
    protected static final String MENSAGEM_FORMATO_DATA =
            "Informe a data no formato AAAA-MM-DD.";
    protected static final ZoneId FUSO_HORARIO = ZoneId.of("America/Sao_Paulo");
    protected static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm");

    protected long criarProfissional(String nome) throws Exception {
        return criar(PROFISSIONAIS, Map.of(
                "nome", nome,
                "telefone", "(11) 99999-0000"
        ));
    }

    protected long criarServico(String nome, int duracaoMinutos, double preco) throws Exception {
        return criar(SERVICOS, Map.of(
                "nome", nome,
                "duracaoMinutos", duracaoMinutos,
                "preco", preco
        ));
    }

    protected long criarCliente(String nome) throws Exception {
        return criar(CLIENTES, Map.of(
                "nome", nome,
                "telefone", "(11) 98888-1111"
        ));
    }

    protected void criarTurno(long profissionalId, int diaSemana, String horaInicio, String horaFim)
            throws Exception {
        criar(PROFISSIONAIS + "/" + profissionalId + "/horarios-trabalho", Map.of(
                "diaSemana", diaSemana,
                "horaInicio", horaInicio,
                "horaFim", horaFim
        ));
    }

    protected void criarAgendaPadrao(long profissionalId) throws Exception {
        criarTurno(profissionalId, 1, "08:00", "12:00");
        criarTurno(profissionalId, 1, "13:00", "18:00");
    }

    protected void criarBloqueio(long profissionalId, String inicio, String fim) throws Exception {
        criar(PROFISSIONAIS + "/" + profissionalId + "/bloqueios", Map.of(
                "inicio", inicio,
                "fim", fim,
                "motivo", "Indisponível"
        ));
    }

    protected Map<String, Object> requisicao(
            long profissionalId,
            long servicoId,
            long clienteId,
            String inicio) {
        return Map.of(
                "profissionalId", profissionalId,
                "servicoId", servicoId,
                "clienteId", clienteId,
                "inicio", inicio
        );
    }

    protected long criarAgendamento(
            long profissionalId,
            long servicoId,
            long clienteId,
            String inicio) throws Exception {
        return criar(AGENDAMENTOS, requisicao(profissionalId, servicoId, clienteId, inicio));
    }

    protected String formatar(LocalDateTime valor) {
        return valor.format(FORMATO_DATA_HORA);
    }
}
