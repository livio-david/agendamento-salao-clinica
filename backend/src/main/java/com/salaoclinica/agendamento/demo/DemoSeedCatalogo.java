package com.salaoclinica.agendamento.demo;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.IntStream;

final class DemoSeedCatalogo {

    static final List<ProfissionalDemo> PROFISSIONAIS = List.of(
            new ProfissionalDemo("ana", "Demo Ana Silva", "(11) 90000-0101", "Cabeleireira"),
            new ProfissionalDemo("bruno", "Demo Bruno Costa", "(11) 90000-0102", "Barbeiro"),
            new ProfissionalDemo("carla", "Demo Carla Mendes", "(11) 90000-0103", "Esteticista")
    );

    static final List<ServicoDemo> SERVICOS = List.of(
            new ServicoDemo("corte", "Demo Corte de cabelo", 45, new BigDecimal("70.00")),
            new ServicoDemo("escova", "Demo Escova", 40, new BigDecimal("55.00")),
            new ServicoDemo("coloracao", "Demo Coloração", 120, new BigDecimal("220.00")),
            new ServicoDemo("barba", "Demo Barba", 30, new BigDecimal("45.00")),
            new ServicoDemo("manicure", "Demo Manicure", 50, new BigDecimal("65.00")),
            new ServicoDemo("limpeza-pele", "Demo Limpeza de pele", 60, new BigDecimal("140.00"))
    );

    static final List<ClienteDemo> CLIENTES = List.of(
            new ClienteDemo("cliente-1", "Demo Cliente Alice", "(11) 90000-0201", "demo.alice@example.invalid"),
            new ClienteDemo("cliente-2", "Demo Cliente Beatriz", "(11) 90000-0202", "demo.beatriz@example.invalid"),
            new ClienteDemo("cliente-3", "Demo Cliente Carlos", "(11) 90000-0203", "demo.carlos@example.invalid"),
            new ClienteDemo("cliente-4", "Demo Cliente Daniela", "(11) 90000-0204", "demo.daniela@example.invalid"),
            new ClienteDemo("cliente-5", "Demo Cliente Eduardo", "(11) 90000-0205", "demo.eduardo@example.invalid"),
            new ClienteDemo("cliente-6", "Demo Cliente Fernanda", "(11) 90000-0206", "demo.fernanda@example.invalid"),
            new ClienteDemo("cliente-7", "Demo Cliente Gabriel", "(11) 90000-0207", "demo.gabriel@example.invalid"),
            new ClienteDemo("cliente-8", "Demo Cliente Helena", "(11) 90000-0208", "demo.helena@example.invalid")
    );

    static final List<TurnoDemo> TURNOS = IntStream.rangeClosed(1, 6)
            .boxed()
            .flatMap(dia -> List.of(
                    new TurnoDemo(dia, "08:00", "12:00"),
                    new TurnoDemo(dia, "13:00", "18:00")
            ).stream())
            .toList();

    private DemoSeedCatalogo() {
    }

    record ProfissionalDemo(String chave, String nome, String telefone, String especialidade) {
    }

    record ServicoDemo(String chave, String nome, int duracaoMinutos, BigDecimal preco) {
    }

    record ClienteDemo(String chave, String nome, String telefone, String email) {
    }

    record TurnoDemo(int diaSemana, String horaInicio, String horaFim) {
    }
}
