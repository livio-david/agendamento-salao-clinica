package com.salaoclinica.agendamento.agendamento;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    List<Agendamento> findByProfissionalIdAndInicioGreaterThanEqualAndInicioLessThanOrderByInicioAscIdAsc(
            Long profissionalId,
            LocalDateTime inicioDia,
            LocalDateTime fimDia);

    List<Agendamento> findByProfissionalIdAndStatusAndInicioLessThanAndFimGreaterThan(
            Long profissionalId,
            StatusAgendamento status,
            LocalDateTime limiteInicio,
            LocalDateTime limiteFim);
}
