package com.salaoclinica.agendamento.profissional;

public record ProfissionalResponse(Long id, String nome, String telefone, String especialidade) {

    public static ProfissionalResponse de(Profissional profissional) {
        return new ProfissionalResponse(
                profissional.getId(),
                profissional.getNome(),
                profissional.getTelefone(),
                profissional.getEspecialidade()
        );
    }
}
