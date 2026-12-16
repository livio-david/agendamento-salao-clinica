package com.salaoclinica.agendamento.bloqueio;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/profissionais/{profissionalId}/bloqueios")
public class BloqueioController {

    private final BloqueioService servico;

    public BloqueioController(BloqueioService servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<BloqueioResponse> listar(@PathVariable Long profissionalId) {
        return servico.listar(profissionalId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BloqueioResponse criar(
            @PathVariable Long profissionalId,
            @Valid @RequestBody BloqueioRequest requisicao) {
        return servico.criar(profissionalId, requisicao);
    }

    @PutMapping("/{bloqueioId}")
    public BloqueioResponse atualizar(
            @PathVariable Long profissionalId,
            @PathVariable Long bloqueioId,
            @Valid @RequestBody BloqueioRequest requisicao) {
        return servico.atualizar(profissionalId, bloqueioId, requisicao);
    }

    @DeleteMapping("/{bloqueioId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long profissionalId, @PathVariable Long bloqueioId) {
        servico.excluir(profissionalId, bloqueioId);
    }
}
