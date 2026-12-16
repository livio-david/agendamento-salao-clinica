package com.salaoclinica.agendamento.cliente;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotBlank(message = "Informe o nome do cliente.")
        @Size(max = 100, message = "O nome do cliente deve ter no máximo 100 caracteres.")
        String nome,

        @NotBlank(message = "Informe o telefone do cliente.")
        @Size(max = 20, message = "O telefone do cliente deve ter no máximo 20 caracteres.")
        String telefone,

        @Email(message = "Informe um e-mail válido.")
        @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres.")
        String email,

        @Size(max = 500, message = "As observações devem ter no máximo 500 caracteres.")
        String observacoes
) {
}
