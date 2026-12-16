package com.salaoclinica.agendamento.agendamento;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

public record AgendamentoResponse(
        Long id,
        Long profissionalId,
        String profissionalNome,
        Long servicoId,
        String servicoNome,
        Long clienteId,
        String clienteNome,
        String clienteTelefone,
        String inicio,
        String fim,
        StatusAgendamento status,
        Integer duracaoMinutos,
        BigDecimal preco) {

    private static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm");

    public static AgendamentoResponse de(
            Agendamento agendamento,
            String profissionalNome,
            String servicoNome,
            String clienteNome,
            String clienteTelefone) {
        return new AgendamentoResponse(
                agendamento.getId(),
                agendamento.getProfissionalId(),
                profissionalNome,
                agendamento.getServicoId(),
                servicoNome,
                agendamento.getClienteId(),
                clienteNome,
                clienteTelefone,
                agendamento.getInicio().format(FORMATO_DATA_HORA),
                agendamento.getFim().format(FORMATO_DATA_HORA),
                agendamento.getStatus(),
                agendamento.getDuracaoMinutos(),
                agendamento.getPreco()
        );
    }
}
