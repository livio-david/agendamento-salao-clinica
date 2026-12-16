package com.salaoclinica.agendamento.web;

import java.util.Map;

public class ConflitoAgendamentoException extends RuntimeException {

    private final Map<String, String> erros;

    public ConflitoAgendamentoException(String campo, String mensagem) {
        super("Horário indisponível.");
        this.erros = Map.of(campo, mensagem);
    }

    public ConflitoAgendamentoException(String mensagem) {
        super(mensagem);
        this.erros = Map.of();
    }

    public Map<String, String> getErros() {
        return erros;
    }
}
