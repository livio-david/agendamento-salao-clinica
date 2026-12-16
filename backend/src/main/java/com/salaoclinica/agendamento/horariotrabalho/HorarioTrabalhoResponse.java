package com.salaoclinica.agendamento.horariotrabalho;

import java.time.format.DateTimeFormatter;

public record HorarioTrabalhoResponse(Long id, Integer diaSemana, String horaInicio, String horaFim) {

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    public static HorarioTrabalhoResponse de(HorarioTrabalho horario) {
        return new HorarioTrabalhoResponse(
                horario.getId(),
                horario.getDiaSemana(),
                horario.getHoraInicio().format(FORMATO_HORA),
                horario.getHoraFim().format(FORMATO_HORA)
        );
    }
}
