package com.salaoclinica.agendamento.servico;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ServicoRequest(
        @NotBlank(message = "Informe o nome do serviço.")
        @Size(max = 100, message = "O nome do serviço deve ter no máximo 100 caracteres.")
        String nome,

        @NotNull(message = "Informe a duração do serviço.")
        @Min(value = 1, message = "A duração deve ser de pelo menos 1 minuto.")
        Integer duracaoMinutos,

        @NotNull(message = "Informe o preço do serviço.")
        @DecimalMin(value = "0.00", message = "O preço não pode ser negativo.")
        @Digits(integer = 8, fraction = 2, message = "O preço deve ter no máximo 8 dígitos inteiros e 2 casas decimais.")
        BigDecimal preco
) {
}
