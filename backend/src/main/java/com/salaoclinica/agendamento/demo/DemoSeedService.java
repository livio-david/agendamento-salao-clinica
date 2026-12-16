package com.salaoclinica.agendamento.demo;

import com.salaoclinica.agendamento.agendamento.AgendamentoRepository;
import com.salaoclinica.agendamento.bloqueio.BloqueioRepository;
import com.salaoclinica.agendamento.cliente.ClienteRepository;
import com.salaoclinica.agendamento.cliente.ClienteRequest;
import com.salaoclinica.agendamento.cliente.ClienteService;
import com.salaoclinica.agendamento.demo.DemoSeedCatalogo.ClienteDemo;
import com.salaoclinica.agendamento.demo.DemoSeedCatalogo.ProfissionalDemo;
import com.salaoclinica.agendamento.demo.DemoSeedCatalogo.ServicoDemo;
import com.salaoclinica.agendamento.demo.DemoSeedCatalogo.TurnoDemo;
import com.salaoclinica.agendamento.horariotrabalho.HorarioTrabalhoRepository;
import com.salaoclinica.agendamento.horariotrabalho.HorarioTrabalhoRequest;
import com.salaoclinica.agendamento.horariotrabalho.HorarioTrabalhoService;
import com.salaoclinica.agendamento.profissional.ProfissionalRepository;
import com.salaoclinica.agendamento.profissional.ProfissionalRequest;
import com.salaoclinica.agendamento.profissional.ProfissionalService;
import com.salaoclinica.agendamento.servico.ServicoRepository;
import com.salaoclinica.agendamento.servico.ServicoRequest;
import com.salaoclinica.agendamento.servico.ServicoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

@Service
public class DemoSeedService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DemoSeedService.class);
    private static final String TIPO_PROFISSIONAL = "PROFISSIONAL";
    private static final String TIPO_SERVICO = "SERVICO";
    private static final String TIPO_CLIENTE = "CLIENTE";
    private static final String TIPO_HORARIO = "HORARIO";
    private static final String TIPO_BLOQUEIO = "BLOQUEIO";
    private static final String TIPO_AGENDAMENTO = "AGENDAMENTO";

    private final ProfissionalRepository profissionalRepository;
    private final ServicoRepository servicoRepository;
    private final ClienteRepository clienteRepository;
    private final HorarioTrabalhoRepository horarioTrabalhoRepository;
    private final BloqueioRepository bloqueioRepository;
    private final AgendamentoRepository agendamentoRepository;
    private final ProfissionalService profissionalService;
    private final ServicoService servicoService;
    private final ClienteService clienteService;
    private final HorarioTrabalhoService horarioTrabalhoService;
    private final DemoSeedAgendaService demoSeedAgendaService;
    private final DemoSeedRegistroRepository registroRepository;

    public DemoSeedService(
            ProfissionalRepository profissionalRepository,
            ServicoRepository servicoRepository,
            ClienteRepository clienteRepository,
            HorarioTrabalhoRepository horarioTrabalhoRepository,
            BloqueioRepository bloqueioRepository,
            AgendamentoRepository agendamentoRepository,
            ProfissionalService profissionalService,
            ServicoService servicoService,
            ClienteService clienteService,
            HorarioTrabalhoService horarioTrabalhoService,
            DemoSeedAgendaService demoSeedAgendaService,
            DemoSeedRegistroRepository registroRepository) {
        this.profissionalRepository = profissionalRepository;
        this.servicoRepository = servicoRepository;
        this.clienteRepository = clienteRepository;
        this.horarioTrabalhoRepository = horarioTrabalhoRepository;
        this.bloqueioRepository = bloqueioRepository;
        this.agendamentoRepository = agendamentoRepository;
        this.profissionalService = profissionalService;
        this.servicoService = servicoService;
        this.clienteService = clienteService;
        this.horarioTrabalhoService = horarioTrabalhoService;
        this.demoSeedAgendaService = demoSeedAgendaService;
        this.registroRepository = registroRepository;
    }

    @Transactional
    public void executar() {
        garantirAusenciaDeDadosReais();
        removerAgendamentosEBloqueiosDemo();
        DadosDemo dados = garantirDadosBase();
        demoSeedAgendaService.criarAgenda(dados.profissionais(), dados.servicos(), dados.clientes());
        LOGGER.info("Dados de demonstração preparados.");
    }

    private void garantirAusenciaDeDadosReais() {
        verificarDadosReais(
                "profissionais",
                profissionalRepository.findAll().stream().map(profissional -> profissional.getId()).toList(),
                TIPO_PROFISSIONAL);
        verificarDadosReais(
                "servicos",
                servicoRepository.findAll().stream().map(servico -> servico.getId()).toList(),
                TIPO_SERVICO);
        verificarDadosReais(
                "clientes",
                clienteRepository.findAll().stream().map(cliente -> cliente.getId()).toList(),
                TIPO_CLIENTE);
        verificarDadosReais(
                "horarios_trabalho",
                horarioTrabalhoRepository.findAll().stream().map(horario -> horario.getId()).toList(),
                TIPO_HORARIO);
        verificarDadosReais(
                "bloqueios",
                bloqueioRepository.findAll().stream().map(bloqueio -> bloqueio.getId()).toList(),
                TIPO_BLOQUEIO);
        verificarDadosReais(
                "agendamentos",
                agendamentoRepository.findAll().stream().map(agendamento -> agendamento.getId()).toList(),
                TIPO_AGENDAMENTO);
    }

    private void verificarDadosReais(String tabela, List<Long> existentes, String tipo) {
        Set<Long> demo = registroRepository.listarRegistroIds(tipo);
        boolean existeReal = existentes.stream().anyMatch(id -> !demo.contains(id));
        if (existeReal) {
            throw new IllegalStateException(
                    "DEMO_SEED não pode ser executado: existem dados não demonstrativos em " + tabela + ".");
        }
    }

    private void removerAgendamentosEBloqueiosDemo() {
        removerPorTipo(TIPO_AGENDAMENTO, agendamentoRepository::deleteAllByIdInBatch);
        removerPorTipo(TIPO_BLOQUEIO, bloqueioRepository::deleteAllByIdInBatch);
    }

    private void removerPorTipo(String tipo, Consumer<Set<Long>> removedor) {
        Set<Long> ids = registroRepository.listarRegistroIds(tipo);
        if (!ids.isEmpty()) {
            removedor.accept(ids);
        }
        registroRepository.excluirPorTipo(tipo);
    }

    private DadosDemo garantirDadosBase() {
        List<Long> profissionais = new ArrayList<>();
        for (ProfissionalDemo demo : DemoSeedCatalogo.PROFISSIONAIS) {
            long id = garantirProfissional(demo);
            profissionais.add(id);
            garantirHorarios(id, demo.chave());
        }
        List<Long> servicos = DemoSeedCatalogo.SERVICOS.stream().map(this::garantirServico).toList();
        List<Long> clientes = DemoSeedCatalogo.CLIENTES.stream().map(this::garantirCliente).toList();
        return new DadosDemo(profissionais, servicos, clientes);
    }

    private long garantirProfissional(ProfissionalDemo demo) {
        Optional<Long> existente = registroRepository.buscarRegistroId(TIPO_PROFISSIONAL, demo.chave());
        if (existente.isPresent() && profissionalRepository.existsById(existente.get())) {
            return existente.get();
        }
        long id = profissionalService.criar(new ProfissionalRequest(
                demo.nome(),
                demo.telefone(),
                demo.especialidade())).id();
        registroRepository.salvar(TIPO_PROFISSIONAL, demo.chave(), id);
        return id;
    }

    private long garantirServico(ServicoDemo demo) {
        Optional<Long> existente = registroRepository.buscarRegistroId(TIPO_SERVICO, demo.chave());
        if (existente.isPresent() && servicoRepository.existsById(existente.get())) {
            return existente.get();
        }
        long id = servicoService.criar(new ServicoRequest(
                demo.nome(),
                demo.duracaoMinutos(),
                demo.preco())).id();
        registroRepository.salvar(TIPO_SERVICO, demo.chave(), id);
        return id;
    }

    private long garantirCliente(ClienteDemo demo) {
        Optional<Long> existente = registroRepository.buscarRegistroId(TIPO_CLIENTE, demo.chave());
        if (existente.isPresent() && clienteRepository.existsById(existente.get())) {
            return existente.get();
        }
        long id = clienteService.criar(new ClienteRequest(
                demo.nome(),
                demo.telefone(),
                demo.email(),
                "Cliente fictício de demonstração.")).id();
        registroRepository.salvar(TIPO_CLIENTE, demo.chave(), id);
        return id;
    }

    private void garantirHorarios(long profissionalId, String chaveProfissional) {
        for (TurnoDemo turno : DemoSeedCatalogo.TURNOS) {
            String chave = "turno:" + chaveProfissional + ":" + turno.diaSemana() + ":" + turno.horaInicio();
            Optional<Long> existente = registroRepository.buscarRegistroId(TIPO_HORARIO, chave);
            if (existente.isPresent() && horarioTrabalhoRepository.existsById(existente.get())) {
                continue;
            }
            long id = horarioTrabalhoService.criar(
                    profissionalId,
                    new HorarioTrabalhoRequest(turno.diaSemana(), turno.horaInicio(), turno.horaFim())).id();
            registroRepository.salvar(TIPO_HORARIO, chave, id);
        }
    }

    private record DadosDemo(List<Long> profissionais, List<Long> servicos, List<Long> clientes) {
    }
}
