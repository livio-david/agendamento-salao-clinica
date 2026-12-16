package com.salaoclinica.agendamento.servico;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ServicoRepository extends JpaRepository<Servico, Long> {

    List<Servico> findByAtivoTrueOrderByNomeAsc();

    Optional<Servico> findByIdAndAtivoTrue(Long id);
}
