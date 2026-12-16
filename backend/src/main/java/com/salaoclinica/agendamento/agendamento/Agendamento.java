package com.salaoclinica.agendamento.agendamento;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "agendamentos")
public class Agendamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "profissional_id", nullable = false)
    private Long profissionalId;

    @Column(name = "servico_id", nullable = false)
    private Long servicoId;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Column(nullable = false)
    private LocalDateTime inicio;

    @Column(nullable = false)
    private LocalDateTime fim;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusAgendamento status;

    @Column(name = "duracao_minutos", nullable = false)
    private Integer duracaoMinutos;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    protected Agendamento() {
    }

    public Agendamento(
            Long profissionalId,
            Long servicoId,
            Long clienteId,
            LocalDateTime inicio,
            LocalDateTime fim,
            Integer duracaoMinutos,
            BigDecimal preco) {
        this.profissionalId = profissionalId;
        this.servicoId = servicoId;
        this.clienteId = clienteId;
        this.inicio = inicio;
        this.fim = fim;
        this.status = StatusAgendamento.AGENDADO;
        this.duracaoMinutos = duracaoMinutos;
        this.preco = preco;
    }

    public void atualizar(
            Long profissionalId,
            Long servicoId,
            Long clienteId,
            LocalDateTime inicio,
            LocalDateTime fim,
            Integer duracaoMinutos,
            BigDecimal preco) {
        this.profissionalId = profissionalId;
        this.servicoId = servicoId;
        this.clienteId = clienteId;
        this.inicio = inicio;
        this.fim = fim;
        this.duracaoMinutos = duracaoMinutos;
        this.preco = preco;
    }

    public void cancelar() {
        this.status = StatusAgendamento.CANCELADO;
    }

    public Long getId() {
        return id;
    }

    public Long getProfissionalId() {
        return profissionalId;
    }

    public Long getServicoId() {
        return servicoId;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public StatusAgendamento getStatus() {
        return status;
    }

    public Integer getDuracaoMinutos() {
        return duracaoMinutos;
    }

    public BigDecimal getPreco() {
        return preco;
    }
}
