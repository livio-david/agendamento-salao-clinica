package com.salaoclinica.agendamento.horariotrabalho;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record HorarioTrabalhoRequest(
        @NotNull(message = "Informe o dia da semana.")
        @Min(value = 1, message = "O dia da semana deve estar entre 1 (segunda) e 7 (domingo).")
        @Max(value = 7, message = "O dia da semana deve estar entre 1 (segunda) e 7 (domingo).")
        Integer diaSemana,

        @NotBlank(message = "Informe o horário de início.")
        String horaInicio,

        @NotBlank(message = "Informe o horário de fim.")
        String horaFim
) {
}
