package com.salaoclinica.agendamento.agendamento;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AgendamentoRequest(
        @NotNull(message = "Informe o profissional.")
        Long profissionalId,

        @NotNull(message = "Informe o serviço.")
        Long servicoId,

        @NotNull(message = "Informe o cliente.")
        Long clienteId,

        @NotBlank(message = "Informe o início do agendamento.")
        String inicio
) {
}
