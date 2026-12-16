package com.salaoclinica.agendamento.agendamento;

import com.salaoclinica.agendamento.web.DadosInvalidosException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

record PeriodoAgendamento(LocalDate inicio, LocalDate fim, Long profissionalId) {

    private static final String MENSAGEM_FORMATO_DATA = "Informe a data no formato AAAA-MM-DD.";
    private static final String MENSAGEM_INICIO_OBRIGATORIO = "Informe a data de início.";
    private static final String MENSAGEM_FIM_OBRIGATORIO = "Informe a data de fim.";
    private static final String MENSAGEM_PERIODO_INVERTIDO =
            "A data de fim deve ser igual ou posterior à data de início.";
    private static final String MENSAGEM_PERIODO_MAXIMO = "O período máximo é de 31 dias.";
    private static final String MENSAGEM_PROFISSIONAL_INVALIDO = "Informe um profissional válido.";
    private static final int DIAS_MAXIMOS_PERIODO = 31;
    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("uuuu-MM-dd")
                    .withResolverStyle(ResolverStyle.STRICT);

    static PeriodoAgendamento interpretar(
            String inicioValor,
            String fimValor,
            String profissionalIdValor) {
        Map<String, String> erros = new LinkedHashMap<>();
        LocalDate inicio = lerData(inicioValor, "inicio", MENSAGEM_INICIO_OBRIGATORIO, erros);
        LocalDate fim = lerData(fimValor, "fim", MENSAGEM_FIM_OBRIGATORIO, erros);
        Long profissionalId = lerProfissionalId(profissionalIdValor, erros);
        if (inicio != null && fim != null) {
            validarIntervalo(inicio, fim, erros);
        }
        if (!erros.isEmpty()) {
            throw new DadosInvalidosException(erros);
        }
        return new PeriodoAgendamento(inicio, fim, profissionalId);
    }

    private static LocalDate lerData(
            String valor,
            String campo,
            String mensagemObrigatoria,
            Map<String, String> erros) {
        if (valor == null || valor.isBlank()) {
            erros.put(campo, mensagemObrigatoria);
            return null;
        }
        try {
            return LocalDate.parse(valor.trim(), FORMATO_DATA);
        } catch (DateTimeParseException excecao) {
            erros.put(campo, MENSAGEM_FORMATO_DATA);
            return null;
        }
    }

    private static Long lerProfissionalId(String valor, Map<String, String> erros) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(valor.trim());
        } catch (NumberFormatException excecao) {
            erros.put("profissionalId", MENSAGEM_PROFISSIONAL_INVALIDO);
            return null;
        }
    }

    private static void validarIntervalo(
            LocalDate inicio,
            LocalDate fim,
            Map<String, String> erros) {
        if (inicio.isAfter(fim)) {
            erros.put("fim", MENSAGEM_PERIODO_INVERTIDO);
            return;
        }
        long dias = ChronoUnit.DAYS.between(inicio, fim) + 1;
        if (dias > DIAS_MAXIMOS_PERIODO) {
            erros.put("fim", MENSAGEM_PERIODO_MAXIMO);
        }
    }
}
