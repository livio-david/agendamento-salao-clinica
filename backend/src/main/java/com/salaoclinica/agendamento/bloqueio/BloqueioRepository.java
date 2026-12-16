package com.salaoclinica.agendamento.bloqueio;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BloqueioRepository extends JpaRepository<Bloqueio, Long> {

    List<Bloqueio> findByProfissionalIdOrderByInicioAsc(Long profissionalId);

    Optional<Bloqueio> findByIdAndProfissionalId(Long id, Long profissionalId);

    boolean existsByProfissionalIdAndInicioLessThanAndFimGreaterThan(
            Long profissionalId,
            LocalDateTime fim,
            LocalDateTime inicio);
}
