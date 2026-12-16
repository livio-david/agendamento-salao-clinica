package com.salaoclinica.agendamento.bloqueio;

import jakarta.validation.constraints.NotBlank;

public record BloqueioRequest(
        @NotBlank(message = "Informe o início do bloqueio.")
        String inicio,

        @NotBlank(message = "Informe o fim do bloqueio.")
        String fim,

        @NotBlank(message = "Informe o motivo do bloqueio.")
        String motivo
) {
}
