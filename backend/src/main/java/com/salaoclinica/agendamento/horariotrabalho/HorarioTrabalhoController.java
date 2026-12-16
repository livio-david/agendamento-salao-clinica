package com.salaoclinica.agendamento.horariotrabalho;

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
@RequestMapping("/api/profissionais/{profissionalId}/horarios-trabalho")
public class HorarioTrabalhoController {

    private final HorarioTrabalhoService servico;

    public HorarioTrabalhoController(HorarioTrabalhoService servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<HorarioTrabalhoResponse> listar(@PathVariable Long profissionalId) {
        return servico.listar(profissionalId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HorarioTrabalhoResponse criar(
            @PathVariable Long profissionalId,
            @Valid @RequestBody HorarioTrabalhoRequest requisicao) {
        return servico.criar(profissionalId, requisicao);
    }

    @PutMapping("/{horarioId}")
    public HorarioTrabalhoResponse atualizar(
            @PathVariable Long profissionalId,
            @PathVariable Long horarioId,
            @Valid @RequestBody HorarioTrabalhoRequest requisicao) {
        return servico.atualizar(profissionalId, horarioId, requisicao);
    }

    @DeleteMapping("/{horarioId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long profissionalId, @PathVariable Long horarioId) {
        servico.excluir(profissionalId, horarioId);
    }
}
