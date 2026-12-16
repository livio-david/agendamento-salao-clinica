package com.salaoclinica.agendamento.agendamento;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/agendamentos")
public class AgendamentoController {

    private final AgendamentoService servico;

    public AgendamentoController(AgendamentoService servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<AgendamentoResponse> listar(
            @RequestParam Long profissionalId,
            @RequestParam String data) {
        return servico.listar(profissionalId, data);
    }

    @GetMapping("/periodo")
    public List<AgendamentoResponse> listarPeriodo(
            @RequestParam(required = false) String inicio,
            @RequestParam(required = false) String fim,
            @RequestParam(required = false) String profissionalId) {
        return servico.listarPeriodo(inicio, fim, profissionalId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgendamentoResponse criar(@Valid @RequestBody AgendamentoRequest requisicao) {
        return servico.criar(requisicao);
    }

    @PutMapping("/{id}")
    public AgendamentoResponse atualizar(
            @PathVariable Long id,
            @Valid @RequestBody AgendamentoRequest requisicao) {
        return servico.atualizar(id, requisicao);
    }

    @PostMapping("/{id}/cancelar")
    public AgendamentoResponse cancelar(@PathVariable Long id) {
        return servico.cancelar(id);
    }
}
