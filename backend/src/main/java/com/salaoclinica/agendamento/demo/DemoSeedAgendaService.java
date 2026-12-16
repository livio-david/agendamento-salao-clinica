package com.salaoclinica.agendamento.demo;

import com.salaoclinica.agendamento.agendamento.AgendamentoRequest;
import com.salaoclinica.agendamento.agendamento.AgendamentoResponse;
import com.salaoclinica.agendamento.agendamento.AgendamentoService;
import com.salaoclinica.agendamento.bloqueio.BloqueioRequest;
import com.salaoclinica.agendamento.bloqueio.BloqueioResponse;
import com.salaoclinica.agendamento.bloqueio.BloqueioService;
import com.salaoclinica.agendamento.demo.DemoSeedCatalogo.ServicoDemo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
public class DemoSeedAgendaService {

    private static final String TIPO_BLOQUEIO = "BLOQUEIO";
    private static final String TIPO_AGENDAMENTO = "AGENDAMENTO";
    private static final String CHAVE_BLOQUEIO = "bloqueio-curso";
    private static final String MOTIVO_BLOQUEIO = "Demo: curso de atualização";
    private static final List<LocalTime> HORARIOS_AGENDAMENTO = List.of(
            LocalTime.of(9, 0),
            LocalTime.of(14, 0)
    );
    private static final LocalTime INICIO_BLOQUEIO = LocalTime.of(8, 0);
    private static final LocalTime FIM_BLOQUEIO = LocalTime.of(12, 0);
    private static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm");

    private final BloqueioService bloqueioService;
    private final AgendamentoService agendamentoService;
    private final DemoSeedRegistroRepository registroRepository;
    private final Clock relogio;

    public DemoSeedAgendaService(
            BloqueioService bloqueioService,
            AgendamentoService agendamentoService,
            DemoSeedRegistroRepository registroRepository,
            Clock relogio) {
        this.bloqueioService = bloqueioService;
        this.agendamentoService = agendamentoService;
        this.registroRepository = registroRepository;
        this.relogio = relogio;
    }

    @Transactional
    public void criarAgenda(List<Long> profissionais, List<Long> servicos, List<Long> clientes) {
        LocalDateTime agora = LocalDateTime.now(relogio);
        LocalDate hoje = agora.toLocalDate();
        LocalDate segundaAtual = segundaDaSemana(hoje);
        LocalDate sabadoProxima = segundaAtual.plusWeeks(1).plusDays(5);
        PeriodoBloqueio bloqueio = criarBloqueio(profissionais, segundaAtual, sabadoProxima);
        criarAgendamentos(agora, hoje, segundaAtual, sabadoProxima, profissionais, servicos, clientes, bloqueio);
    }

    private PeriodoBloqueio criarBloqueio(
            List<Long> profissionais,
            LocalDate segundaAtual,
            LocalDate sabadoProxima) {
        int indiceProfissional = (int) (ChronoUnit.DAYS.between(segundaAtual, sabadoProxima)
                % profissionais.size());
        long profissionalId = profissionais.get(indiceProfissional);
        LocalDateTime inicio = sabadoProxima.atTime(INICIO_BLOQUEIO);
        LocalDateTime fim = sabadoProxima.atTime(FIM_BLOQUEIO);
        BloqueioResponse criado = bloqueioService.criar(
                profissionalId,
                new BloqueioRequest(formatar(inicio), formatar(fim), MOTIVO_BLOQUEIO));
        registroRepository.salvar(TIPO_BLOQUEIO, CHAVE_BLOQUEIO, criado.id());
        return new PeriodoBloqueio(profissionalId, inicio, fim);
    }

    private void criarAgendamentos(
            LocalDateTime agora,
            LocalDate hoje,
            LocalDate segundaAtual,
            LocalDate sabadoProxima,
            List<Long> profissionais,
            List<Long> servicos,
            List<Long> clientes,
            PeriodoBloqueio bloqueio) {
        int sequencia = 0;
        Long primeiroId = null;

        for (LocalDate data = hoje; !data.isAfter(sabadoProxima); data = data.plusDays(1)) {
            if (data.getDayOfWeek() == DayOfWeek.SUNDAY) {
                continue;
            }
            int indiceDia = (int) ChronoUnit.DAYS.between(segundaAtual, data);
            for (int slot = 0; slot < HORARIOS_AGENDAMENTO.size(); slot++) {
                LocalDateTime inicio = data.atTime(HORARIOS_AGENDAMENTO.get(slot));
                if (!inicio.isAfter(agora)) {
                    continue;
                }
                int indiceProfissional = Math.floorMod(indiceDia + slot, profissionais.size());
                long profissionalId = profissionais.get(indiceProfissional);
                int indiceServico = sequencia % servicos.size();
                ServicoDemo servico = DemoSeedCatalogo.SERVICOS.get(indiceServico);
                LocalDateTime fim = inicio.plusMinutes(servico.duracaoMinutos());
                if (sobrepoeBloqueio(profissionalId, inicio, fim, bloqueio)) {
                    continue;
                }
                long clienteId = clientes.get(sequencia % clientes.size());
                AgendamentoResponse criado = agendamentoService.criar(new AgendamentoRequest(
                        profissionalId,
                        servicos.get(indiceServico),
                        clienteId,
                        formatar(inicio)));
                registroRepository.salvar(TIPO_AGENDAMENTO, "agendamento-" + sequencia, criado.id());
                if (primeiroId == null) {
                    primeiroId = criado.id();
                }
                sequencia++;
            }
        }

        if (primeiroId != null) {
            agendamentoService.cancelar(primeiroId);
        }
    }

    private LocalDate segundaDaSemana(LocalDate data) {
        return data.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    private boolean sobrepoeBloqueio(
            long profissionalId,
            LocalDateTime inicio,
            LocalDateTime fim,
            PeriodoBloqueio bloqueio) {
        return bloqueio.profissionalId() == profissionalId
                && inicio.isBefore(bloqueio.fim())
                && bloqueio.inicio().isBefore(fim);
    }

    private String formatar(LocalDateTime valor) {
        return valor.format(FORMATO_DATA_HORA);
    }

    private record PeriodoBloqueio(Long profissionalId, LocalDateTime inicio, LocalDateTime fim) {
    }
}
