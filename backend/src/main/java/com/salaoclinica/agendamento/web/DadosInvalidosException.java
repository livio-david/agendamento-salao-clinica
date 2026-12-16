package com.salaoclinica.agendamento.web;

import java.util.Map;

public class DadosInvalidosException extends RuntimeException {

    private final Map<String, String> erros;

    public DadosInvalidosException(Map<String, String> erros) {
        super("Dados inválidos.");
        this.erros = erros;
    }

    public DadosInvalidosException(String campo, String mensagem) {
        this(Map.of(campo, mensagem));
    }

    public Map<String, String> getErros() {
        return erros;
    }
}
