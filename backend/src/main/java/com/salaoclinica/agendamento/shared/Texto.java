package com.salaoclinica.agendamento.shared;

public final class Texto {

    private Texto() {
    }

    public static String obrigatorio(String valor) {
        return valor == null ? null : valor.trim();
    }

    public static String opcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
