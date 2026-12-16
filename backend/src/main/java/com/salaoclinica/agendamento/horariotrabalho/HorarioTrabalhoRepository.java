package com.salaoclinica.agendamento.horariotrabalho;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HorarioTrabalhoRepository extends JpaRepository<HorarioTrabalho, Long> {

    List<HorarioTrabalho> findByProfissionalIdOrderByDiaSemanaAscHoraInicioAsc(Long profissionalId);

    List<HorarioTrabalho> findByProfissionalIdAndDiaSemanaOrderByHoraInicioAsc(Long profissionalId, Integer diaSemana);

    Optional<HorarioTrabalho> findByIdAndProfissionalId(Long id, Long profissionalId);
}
