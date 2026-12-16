package com.salaoclinica.agendamento.agendamento;

import com.salaoclinica.agendamento.bloqueio.BloqueioService;
import com.salaoclinica.agendamento.cliente.Cliente;
import com.salaoclinica.agendamento.cliente.ClienteService;
import com.salaoclinica.agendamento.horariotrabalho.HorarioTrabalhoService;
import com.salaoclinica.agendamento.profissional.Profissional;
import com.salaoclinica.agendamento.profissional.ProfissionalService;
import com.salaoclinica.agendamento.servico.Servico;
import com.salaoclinica.agendamento.servico.ServicoService;
import com.salaoclinica.agendamento.web.ConflitoAgendamentoException;
import com.salaoclinica.agendamento.web.DadosInvalidosException;
import com.salaoclinica.agendamento.web.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;

@Service
public class AgendamentoService {

    private static final String MENSAGEM_NAO_ENCONTRADO = "Agendamento não encontrado.";
    private static final String MENSAGEM_FORMATO_DATA_HORA =
            "Informe a data e hora no formato AAAA-MM-DDTHH:mm.";
    private static final String MENSAGEM_FORMATO_DATA = "Informe a data no formato AAAA-MM-DD.";
    private static final String MENSAGEM_INICIO_NO_PASSADO =
            "O início do agendamento deve ser no futuro.";
    private static final String MENSAGEM_FORA_DO_EXPEDIENTE =
            "O agendamento deve estar inteiramente dentro de um turno do expediente do profissional.";
    private static final String MENSAGEM_BLOQUEIO =
            "O horário está bloqueado para este profissional.";
    private static final String MENSAGEM_SOBREPOSICAO =
            "Já existe um agendamento neste horário para este profissional.";
    private static final String MENSAGEM_CANCELADO =
            "Agendamento cancelado não pode ser editado.";
    private static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm")
                    .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("uuuu-MM-dd")
                    .withResolverStyle(ResolverStyle.STRICT);

    private final AgendamentoRepository repositorio;
    private final ProfissionalService profissionalService;
    private final ServicoService servicoService;
    private final ClienteService clienteService;
    private final HorarioTrabalhoService horarioTrabalhoService;
    private final BloqueioService bloqueioService;
    private final Clock relogio;

    public AgendamentoService(
            AgendamentoRepository repositorio,
            ProfissionalService profissionalService,
            ServicoService servicoService,
            ClienteService clienteService,
            HorarioTrabalhoService horarioTrabalhoService,
            BloqueioService bloqueioService,
            Clock relogio) {
        this.repositorio = repositorio;
        this.profissionalService = profissionalService;
        this.servicoService = servicoService;
        this.clienteService = clienteService;
        this.horarioTrabalhoService = horarioTrabalhoService;
        this.bloqueioService = bloqueioService;
        this.relogio = relogio;
    }

    @Transactional(readOnly = true)
    public List<AgendamentoResponse> listar(Long profissionalId, String data) {
        LocalDate dia = lerData(data);
        LocalDateTime inicioDia = dia.atStartOfDay();
        LocalDateTime fimDia = dia.plusDays(1).atStartOfDay();
        return repositorio
                .findByProfissionalIdAndInicioGreaterThanEqualAndInicioLessThanOrderByInicioAscIdAsc(
                        profissionalId,
                        inicioDia,
                        fimDia)
                .stream()
                .map(this::paraResposta)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AgendamentoResponse> listarPeriodo(
            String inicioValor,
            String fimValor,
            String profissionalIdValor) {
        PeriodoAgendamento periodo = PeriodoAgendamento.interpretar(
                inicioValor, fimValor, profissionalIdValor);
        if (periodo.profissionalId() != null) {
            profissionalService.exigirAtivo(periodo.profissionalId());
        }
        LocalDateTime inicioPeriodo = periodo.inicio().atStartOfDay();
        LocalDateTime fimPeriodo = periodo.fim().plusDays(1).atStartOfDay();
        List<Agendamento> encontrados = periodo.profissionalId() == null
                ? repositorio.findByInicioGreaterThanEqualAndInicioLessThanOrderByInicioAscIdAsc(
                        inicioPeriodo,
                        fimPeriodo)
                : repositorio
                        .findByProfissionalIdAndInicioGreaterThanEqualAndInicioLessThanOrderByInicioAscIdAsc(
                                periodo.profissionalId(),
                                inicioPeriodo,
                                fimPeriodo);
        return encontrados.stream().map(this::paraResposta).toList();
    }

    @Transactional
    public AgendamentoResponse criar(AgendamentoRequest requisicao) {
        Profissional profissional = profissionalService.buscarAtivoParaAtualizacao(requisicao.profissionalId());
        Servico servico = servicoService.buscarAtivo(requisicao.servicoId());
        Cliente cliente = clienteService.buscarAtivo(requisicao.clienteId());
        LocalDateTime inicio = lerDataHora(requisicao.inicio());
        int duracaoMinutos = servico.getDuracaoMinutos();
        BigDecimal preco = servico.getPreco();
        LocalDateTime fim = inicio.plusMinutes(duracaoMinutos);
        validarDisponibilidade(profissional.getId(), inicio, fim, null);

        Agendamento agendamento = new Agendamento(
                profissional.getId(),
                servico.getId(),
                cliente.getId(),
                inicio,
                fim,
                duracaoMinutos,
                preco);
        Agendamento salvo = repositorio.save(agendamento);
        return AgendamentoResponse.de(
                salvo,
                profissional.getNome(),
                servico.getNome(),
                cliente.getNome(),
                cliente.getTelefone());
    }

    @Transactional
    public AgendamentoResponse atualizar(Long id, AgendamentoRequest requisicao) {
        Agendamento agendamento = buscarPorId(id);
        if (agendamento.getStatus() == StatusAgendamento.CANCELADO) {
            throw new ConflitoAgendamentoException(MENSAGEM_CANCELADO);
        }

        Profissional profissional = profissionalService.buscarAtivoParaAtualizacao(requisicao.profissionalId());
        Servico servico = servicoService.buscarAtivo(requisicao.servicoId());
        Cliente cliente = clienteService.buscarAtivo(requisicao.clienteId());
        LocalDateTime inicio = lerDataHora(requisicao.inicio());
        boolean mesmoServico = agendamento.getServicoId().equals(servico.getId());
        int duracaoMinutos = mesmoServico
                ? agendamento.getDuracaoMinutos()
                : servico.getDuracaoMinutos();
        BigDecimal preco = mesmoServico ? agendamento.getPreco() : servico.getPreco();
        LocalDateTime fim = inicio.plusMinutes(duracaoMinutos);
        validarDisponibilidade(profissional.getId(), inicio, fim, agendamento.getId());

        agendamento.atualizar(
                profissional.getId(),
                servico.getId(),
                cliente.getId(),
                inicio,
                fim,
                duracaoMinutos,
                preco);
        return AgendamentoResponse.de(
                agendamento,
                profissional.getNome(),
                servico.getNome(),
                cliente.getNome(),
                cliente.getTelefone());
    }

    @Transactional
    public AgendamentoResponse cancelar(Long id) {
        Agendamento agendamento = buscarPorId(id);
        if (agendamento.getStatus() != StatusAgendamento.CANCELADO) {
            agendamento.cancelar();
        }
        return paraResposta(agendamento);
    }

    private Agendamento buscarPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(MENSAGEM_NAO_ENCONTRADO));
    }

    private void validarDisponibilidade(
            Long profissionalId,
            LocalDateTime inicio,
            LocalDateTime fim,
            Long ignoradoId) {
        LocalDateTime agora = LocalDateTime.now(relogio);
        if (!inicio.isAfter(agora)) {
            throw new DadosInvalidosException("inicio", MENSAGEM_INICIO_NO_PASSADO);
        }
        if (!horarioTrabalhoService.cabeEmTurno(profissionalId, inicio, fim)) {
            throw new DadosInvalidosException("inicio", MENSAGEM_FORA_DO_EXPEDIENTE);
        }
        if (bloqueioService.existeBloqueioNoIntervalo(profissionalId, inicio, fim)) {
            throw new ConflitoAgendamentoException("inicio", MENSAGEM_BLOQUEIO);
        }
        if (existeSobreposicaoAgendamento(profissionalId, inicio, fim, ignoradoId)) {
            throw new ConflitoAgendamentoException("inicio", MENSAGEM_SOBREPOSICAO);
        }
    }

    private boolean existeSobreposicaoAgendamento(
            Long profissionalId,
            LocalDateTime inicio,
            LocalDateTime fim,
            Long ignoradoId) {
        return repositorio
                .findByProfissionalIdAndStatusAndInicioLessThanAndFimGreaterThan(
                        profissionalId,
                        StatusAgendamento.AGENDADO,
                        fim,
                        inicio)
                .stream()
                .anyMatch(existente -> ignoradoId == null || !ignoradoId.equals(existente.getId()));
    }

    private AgendamentoResponse paraResposta(Agendamento agendamento) {
        String profissionalNome = profissionalService.buscarPorId(agendamento.getProfissionalId()).getNome();
        String servicoNome = servicoService.buscarPorId(agendamento.getServicoId()).getNome();
        Cliente cliente = clienteService.buscarPorId(agendamento.getClienteId());
        return AgendamentoResponse.de(
                agendamento,
                profissionalNome,
                servicoNome,
                cliente.getNome(),
                cliente.getTelefone());
    }

    private LocalDateTime lerDataHora(String valor) {
        try {
            return LocalDateTime.parse(valor.trim(), FORMATO_DATA_HORA);
        } catch (DateTimeParseException excecao) {
            throw new DadosInvalidosException("inicio", MENSAGEM_FORMATO_DATA_HORA);
        }
    }

    private LocalDate lerData(String valor) {
        try {
            return LocalDate.parse(valor.trim(), FORMATO_DATA);
        } catch (DateTimeParseException | NullPointerException excecao) {
            throw new DadosInvalidosException("data", MENSAGEM_FORMATO_DATA);
        }
    }
}
