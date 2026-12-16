package com.salaoclinica.agendamento.bloqueio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "bloqueios")
public class Bloqueio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "profissional_id", nullable = false)
    private Long profissionalId;

    @Column(nullable = false)
    private LocalDateTime inicio;

    @Column(nullable = false)
    private LocalDateTime fim;

    @Column(nullable = false, length = 200)
    private String motivo;

    protected Bloqueio() {
    }

    public Bloqueio(Long profissionalId, LocalDateTime inicio, LocalDateTime fim, String motivo) {
        this.profissionalId = profissionalId;
        this.inicio = inicio;
        this.fim = fim;
        this.motivo = motivo;
    }

    public void atualizar(LocalDateTime inicio, LocalDateTime fim, String motivo) {
        this.inicio = inicio;
        this.fim = fim;
        this.motivo = motivo;
    }

    public Long getId() {
        return id;
    }

    public Long getProfissionalId() {
        return profissionalId;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public String getMotivo() {
        return motivo;
    }
}
