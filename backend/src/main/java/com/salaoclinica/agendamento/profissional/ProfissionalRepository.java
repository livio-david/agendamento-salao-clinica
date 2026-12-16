package com.salaoclinica.agendamento.profissional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProfissionalRepository extends JpaRepository<Profissional, Long> {

    List<Profissional> findByAtivoTrueOrderByNomeAsc();

    Optional<Profissional> findByIdAndAtivoTrue(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select profissional from Profissional profissional where profissional.id = :id and profissional.ativo = true")
    Optional<Profissional> buscarAtivoParaAtualizacao(@Param("id") Long id);
}
