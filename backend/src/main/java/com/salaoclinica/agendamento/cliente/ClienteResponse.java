package com.salaoclinica.agendamento.cliente;

public record ClienteResponse(Long id, String nome, String telefone, String email, String observacoes) {

    public static ClienteResponse de(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getNome(),
                cliente.getTelefone(),
                cliente.getEmail(),
                cliente.getObservacoes()
        );
    }
}
