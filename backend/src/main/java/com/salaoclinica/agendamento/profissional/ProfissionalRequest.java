package com.salaoclinica.agendamento.profissional;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfissionalRequest(
        @NotBlank(message = "Informe o nome do profissional.")
        @Size(max = 100, message = "O nome do profissional deve ter no máximo 100 caracteres.")
        String nome,

        @NotBlank(message = "Informe o telefone do profissional.")
        @Size(max = 20, message = "O telefone do profissional deve ter no máximo 20 caracteres.")
        String telefone,

        @Size(max = 100, message = "A especialidade deve ter no máximo 100 caracteres.")
        String especialidade
) {
}
