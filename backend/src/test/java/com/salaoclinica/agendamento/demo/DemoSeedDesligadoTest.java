package com.salaoclinica.agendamento.demo;

import com.salaoclinica.agendamento.agendamento.AgendamentoRepository;
import com.salaoclinica.agendamento.bloqueio.BloqueioRepository;
import com.salaoclinica.agendamento.cliente.ClienteRepository;
import com.salaoclinica.agendamento.horariotrabalho.HorarioTrabalhoRepository;
import com.salaoclinica.agendamento.profissional.ProfissionalRepository;
import com.salaoclinica.agendamento.servico.ServicoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "app.demo.seed-enabled=false",
        "spring.datasource.url=jdbc:h2:mem:demo_seed_off;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE"
})
@ActiveProfiles("test")
class DemoSeedDesligadoTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private ProfissionalRepository profissionalRepository;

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
    void desligadoNaoCriaDadosDemo() {
        assertThat(applicationContext.getBeansOfType(DemoSeedRunner.class)).isEmpty();
        assertThat(profissionalRepository.count()).isZero();
        assertThat(servicoRepository.count()).isZero();
        assertThat(clienteRepository.count()).isZero();
        assertThat(horarioTrabalhoRepository.count()).isZero();
        assertThat(bloqueioRepository.count()).isZero();
        assertThat(agendamentoRepository.count()).isZero();
        Long registros = jdbcTemplate.queryForObject("select count(*) from demo_seed_registro", Long.class);
        assertThat(registros).isZero();
    }
}
