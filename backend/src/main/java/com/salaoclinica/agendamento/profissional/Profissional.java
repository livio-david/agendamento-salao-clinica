package com.salaoclinica.agendamento.profissional;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "profissionais")
public class Profissional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, length = 20)
    private String telefone;

    @Column(length = 100)
    private String especialidade;

    @Column(nullable = false)
    private boolean ativo = true;

    protected Profissional() {
    }

    public Profissional(String nome, String telefone, String especialidade) {
        this.nome = nome;
        this.telefone = telefone;
        this.especialidade = especialidade;
    }

    public void atualizar(String nome, String telefone, String especialidade) {
        this.nome = nome;
        this.telefone = telefone;
        this.especialidade = especialidade;
    }

    public void desativar() {
        this.ativo = false;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public boolean isAtivo() {
        return ativo;
    }
}
