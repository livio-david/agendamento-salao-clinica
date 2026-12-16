package com.salaoclinica.agendamento.profissional;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProfissionalRepository extends JpaRepository<Profissional, Long> {

    List<Profissional> findByAtivoTrueOrderByNomeAsc();

    Optional<Profissional> findByIdAndAtivoTrue(Long id);
}
