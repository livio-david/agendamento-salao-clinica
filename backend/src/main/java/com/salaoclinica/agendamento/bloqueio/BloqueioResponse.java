package com.salaoclinica.agendamento.bloqueio;

import java.time.format.DateTimeFormatter;

public record BloqueioResponse(Long id, String inicio, String fim, String motivo) {

    private static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm");

    public static BloqueioResponse de(Bloqueio bloqueio) {
        return new BloqueioResponse(
                bloqueio.getId(),
                bloqueio.getInicio().format(FORMATO_DATA_HORA),
                bloqueio.getFim().format(FORMATO_DATA_HORA),
                bloqueio.getMotivo()
        );
    }
}
