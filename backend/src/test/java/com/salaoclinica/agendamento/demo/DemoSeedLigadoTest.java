package com.salaoclinica.agendamento.demo;

import com.salaoclinica.agendamento.agendamento.Agendamento;
import com.salaoclinica.agendamento.agendamento.AgendamentoRepository;
import com.salaoclinica.agendamento.agendamento.StatusAgendamento;
import com.salaoclinica.agendamento.bloqueio.Bloqueio;
import com.salaoclinica.agendamento.bloqueio.BloqueioRepository;
import com.salaoclinica.agendamento.cliente.ClienteRepository;
import com.salaoclinica.agendamento.horariotrabalho.HorarioTrabalhoRepository;
import com.salaoclinica.agendamento.profissional.Profissional;
import com.salaoclinica.agendamento.profissional.ProfissionalRepository;
import com.salaoclinica.agendamento.profissional.ProfissionalRequest;
import com.salaoclinica.agendamento.profissional.ProfissionalService;
import com.salaoclinica.agendamento.servico.ServicoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "app.demo.seed-enabled=true",
        "spring.datasource.url=jdbc:h2:mem:demo_seed_on;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE"
})
@ActiveProfiles("test")
@Import(DemoSeedLigadoTest.RelogioFixoConfig.class)
@Transactional
class DemoSeedLigadoTest {

    private static final Instant AGORA = OffsetDateTime.parse("2026-12-16T12:00:00-03:00").toInstant();
    private static final ZoneId FUSO_HORARIO = ZoneId.of("America/Sao_Paulo");
    private static final LocalDate SEGUNDA_ATUAL = LocalDate.of(2026, 12, 14);
    private static final LocalDate SEGUNDA_PROXIMA = SEGUNDA_ATUAL.plusWeeks(1);

    @TestConfiguration
    static class RelogioFixoConfig {

        @Bean
        @Primary
        Clock relogioFixo() {
            return Clock.fixed(AGORA, FUSO_HORARIO);
        }
    }

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private DemoSeedService demoSeedService;

    @Autowired
    private ProfissionalRepository profissionalRepository;

    @Autowired
    private ProfissionalService profissionalService;

    @Autowired
    private ServicoRepository servicoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private HorarioTrabalhoRepository horarioTrabalhoRepository;

    @Autowired
    private BloqueioRepository bloqueioRepository;

    @Autowired
    private AgendamentoRepository agendamentoRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void ligadoCriaDadosDemoComSemanaAtualEProxima() {
        assertThat(applicationContext.getBeansOfType(DemoSeedRunner.class)).hasSize(1);

        List<Profissional> profissionais = profissionalRepository.findAll();
        assertThat(profissionais).hasSize(3);
        assertThat(profissionais).allMatch(profissional -> profissional.getNome().startsWith("Demo "));
        assertThat(profissionais)
                .extracting(Profissional::getEspecialidade)
                .containsExactlyInAnyOrder("Cabeleireira", "Barbeiro", "Esteticista");

        var servicos = servicoRepository.findAll();
        assertThat(servicos).hasSize(6);
        assertThat(servicos).allMatch(servico -> servico.getNome().startsWith("Demo "));

        var clientes = clienteRepository.findAll();
        assertThat(clientes).hasSize(8);
        assertThat(clientes).allMatch(cliente -> cliente.getNome().startsWith("Demo Cliente "));

        assertThat(horarioTrabalhoRepository.count()).isEqualTo(36L);

        List<Bloqueio> bloqueios = bloqueioRepository.findAll();
        assertThat(bloqueios).hasSize(1);
        assertThat(bloqueios.get(0).getMotivo()).isEqualTo("Demo: curso de atualização");
        assertThat(bloqueios.get(0).getInicio()).isAfter(LocalDateTime.ofInstant(AGORA, FUSO_HORARIO));

        List<Agendamento> agendamentos = agendamentoRepository.findAll();
        assertThat(agendamentos).isNotEmpty();
        assertThat(agendamentos)
                .allMatch(agendamento -> agendamento.getInicio().isAfter(LocalDateTime.ofInstant(AGORA, FUSO_HORARIO)));
        assertThat(agendamentos.stream().filter(agendamento -> agendamento.getStatus() == StatusAgendamento.CANCELADO))
                .hasSize(1);
        assertThat(agendamentos).anyMatch(agendamento -> estaNaSemana(agendamento, SEGUNDA_ATUAL)
                && agendamento.getStatus() == StatusAgendamento.AGENDADO);
        assertThat(agendamentos).anyMatch(agendamento -> estaNaSemana(agendamento, SEGUNDA_PROXIMA)
                && agendamento.getStatus() == StatusAgendamento.AGENDADO);
    }

    @Test
    void agendamentosDemoNaoConflitamEntreSiNemComBloqueio() {
        List<Agendamento> agendamentos = agendamentoRepository.findAll();
        List<Bloqueio> bloqueios = bloqueioRepository.findAll();
        assertThat(agendamentos).isNotEmpty();

        for (int i = 0; i < agendamentos.size(); i++) {
            for (int j = i + 1; j < agendamentos.size(); j++) {
                Agendamento primeiro = agendamentos.get(i);
                Agendamento segundo = agendamentos.get(j);
                if (primeiro.getProfissionalId().equals(segundo.getProfissionalId())) {
                    boolean sobrepoe = primeiro.getInicio().isBefore(segundo.getFim())
                            && segundo.getInicio().isBefore(primeiro.getFim());
                    assertThat(sobrepoe)
                            .as("agendamentos do profissional %s não devem se sobrepor",
                                    primeiro.getProfissionalId())
                            .isFalse();
                }
            }
        }

        for (Agendamento agendamento : agendamentos) {
            for (Bloqueio bloqueio : bloqueios) {
                boolean sobrepoe = agendamento.getProfissionalId().equals(bloqueio.getProfissionalId())
                        && agendamento.getInicio().isBefore(bloqueio.getFim())
                        && bloqueio.getInicio().isBefore(agendamento.getFim());
                assertThat(sobrepoe)
                        .as("agendamento %s não deve se sobrepor ao bloqueio %s",
                                agendamento.getId(), bloqueio.getId())
                        .isFalse();
            }
        }

        assertThat(agendamentos).noneMatch(agendamento ->
                agendamento.getInicio().toLocalTime().equals(LocalTime.of(10, 0)));
    }

    @Test
    void segundaExecucaoNaoDuplicaRegistros() {
        Contagens antes = contagens();
        assertThat(antes.agendamentos()).isPositive();

        demoSeedService.executar();

        assertThat(contagens()).isEqualTo(antes);
    }

    @Test
    void recusaSeedQuandoExistemDadosReais() {
        profissionalService.criar(new ProfissionalRequest("Real", "(11) 98888-0000", "Cabeleireiro"));
        Contagens antes = contagens();

        assertThatThrownBy(() -> demoSeedService.executar())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("dados não demonstrativos");

        assertThat(profissionalRepository.findAll())
                .hasSize(4)
                .anyMatch(profissional -> profissional.getNome().equals("Real"));
        assertThat(contagens()).isEqualTo(antes);
    }

    private boolean estaNaSemana(Agendamento agendamento, LocalDate segunda) {
        LocalDate data = agendamento.getInicio().toLocalDate();
        return !data.isBefore(segunda) && !data.isAfter(segunda.plusDays(6));
    }

    private Contagens contagens() {
        Long registros = jdbcTemplate.queryForObject("select count(*) from demo_seed_registro", Long.class);
        return new Contagens(
                profissionalRepository.count(),
                servicoRepository.count(),
                clienteRepository.count(),
                horarioTrabalhoRepository.count(),
                bloqueioRepository.count(),
                agendamentoRepository.count(),
                registros);
    }

    private record Contagens(
            long profissionais,
            long servicos,
            long clientes,
            long horarios,
            long bloqueios,
            long agendamentos,
            long registros) {
    }
}
