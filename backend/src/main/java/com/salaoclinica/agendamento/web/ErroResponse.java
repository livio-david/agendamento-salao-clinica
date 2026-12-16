package com.salaoclinica.agendamento.web;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ErroResponse(String mensagem, Map<String, String> erros) {

    public static ErroResponse simples(String mensagem) {
        return new ErroResponse(mensagem, Map.of());
    }
}
