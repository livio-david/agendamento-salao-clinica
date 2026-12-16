package com.salaoclinica.agendamento.agendamento;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    List<Agendamento> findByProfissionalIdAndInicioGreaterThanEqualAndInicioLessThanOrderByInicioAscIdAsc(
            Long profissionalId,
            LocalDateTime inicioPeriodo,
            LocalDateTime fimPeriodo);

    List<Agendamento> findByInicioGreaterThanEqualAndInicioLessThanOrderByInicioAscIdAsc(
            LocalDateTime inicioPeriodo,
            LocalDateTime fimPeriodo);

    List<Agendamento> findByProfissionalIdAndStatusAndInicioLessThanAndFimGreaterThan(
            Long profissionalId,
            StatusAgendamento status,
            LocalDateTime limiteInicio,
            LocalDateTime limiteFim);
}
