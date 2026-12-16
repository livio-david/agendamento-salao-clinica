package com.salaoclinica.agendamento.horariotrabalho;

import com.salaoclinica.agendamento.profissional.ProfissionalService;
import com.salaoclinica.agendamento.web.DadosInvalidosException;
import com.salaoclinica.agendamento.web.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;

@Service
public class HorarioTrabalhoService {

    private static final String MENSAGEM_NAO_ENCONTRADO = "Horário de trabalho não encontrado.";
    private static final String MENSAGEM_FORMATO_HORA = "Informe o horário no formato HH:mm.";
    private static final String MENSAGEM_FAIXA_INVERTIDA =
            "O horário de fim deve ser posterior ao horário de início.";
    private static final String MENSAGEM_SOBREPOSICAO =
            "Já existe um turno nesse intervalo para este profissional neste dia.";
    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);

    private final HorarioTrabalhoRepository repositorio;
    private final ProfissionalService profissionalService;

    public HorarioTrabalhoService(
            HorarioTrabalhoRepository repositorio,
            ProfissionalService profissionalService) {
        this.repositorio = repositorio;
        this.profissionalService = profissionalService;
    }

    @Transactional(readOnly = true)
    public List<HorarioTrabalhoResponse> listar(Long profissionalId) {
        profissionalService.exigirAtivo(profissionalId);
        return repositorio.findByProfissionalIdOrderByDiaSemanaAscHoraInicioAsc(profissionalId)
                .stream()
                .map(HorarioTrabalhoResponse::de)
                .toList();
    }

    @Transactional
    public HorarioTrabalhoResponse criar(Long profissionalId, HorarioTrabalhoRequest requisicao) {
        profissionalService.exigirAtivo(profissionalId);
        LocalTime horaInicio = lerHora(requisicao.horaInicio(), "horaInicio");
        LocalTime horaFim = lerHora(requisicao.horaFim(), "horaFim");
        validarFaixa(horaInicio, horaFim);
        validarSobreposicao(profissionalId, requisicao.diaSemana(), horaInicio, horaFim, null);

        HorarioTrabalho horario = new HorarioTrabalho(
                profissionalId,
                requisicao.diaSemana(),
                horaInicio,
                horaFim
        );
        return HorarioTrabalhoResponse.de(repositorio.save(horario));
    }

    @Transactional
    public HorarioTrabalhoResponse atualizar(
            Long profissionalId,
            Long horarioId,
            HorarioTrabalhoRequest requisicao) {
        profissionalService.exigirAtivo(profissionalId);
        HorarioTrabalho horario = buscarDoProfissional(profissionalId, horarioId);
        LocalTime horaInicio = lerHora(requisicao.horaInicio(), "horaInicio");
        LocalTime horaFim = lerHora(requisicao.horaFim(), "horaFim");
        validarFaixa(horaInicio, horaFim);
        validarSobreposicao(profissionalId, requisicao.diaSemana(), horaInicio, horaFim, horarioId);

        horario.atualizar(requisicao.diaSemana(), horaInicio, horaFim);
        return HorarioTrabalhoResponse.de(horario);
    }

    @Transactional
    public void excluir(Long profissionalId, Long horarioId) {
        profissionalService.exigirAtivo(profissionalId);
        repositorio.delete(buscarDoProfissional(profissionalId, horarioId));
    }

    @Transactional(readOnly = true)
    public boolean cabeEmTurno(Long profissionalId, LocalDateTime inicio, LocalDateTime fim) {
        int diaSemana = inicio.getDayOfWeek().getValue();
        LocalDate data = inicio.toLocalDate();
        return repositorio.findByProfissionalIdAndDiaSemanaOrderByHoraInicioAsc(profissionalId, diaSemana)
                .stream()
                .anyMatch(horario -> {
                    LocalDateTime inicioTurno = data.atTime(horario.getHoraInicio());
                    LocalDateTime fimTurno = data.atTime(horario.getHoraFim());
                    return !inicio.isBefore(inicioTurno) && !fim.isAfter(fimTurno);
                });
    }

    private HorarioTrabalho buscarDoProfissional(Long profissionalId, Long horarioId) {
        return repositorio.findByIdAndProfissionalId(horarioId, profissionalId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(MENSAGEM_NAO_ENCONTRADO));
    }

    private LocalTime lerHora(String valor, String campo) {
        try {
            return LocalTime.parse(valor.trim(), FORMATO_HORA);
        } catch (DateTimeParseException excecao) {
            throw new DadosInvalidosException(campo, MENSAGEM_FORMATO_HORA);
        }
    }

    private void validarFaixa(LocalTime horaInicio, LocalTime horaFim) {
        if (!horaInicio.isBefore(horaFim)) {
            throw new DadosInvalidosException("horaFim", MENSAGEM_FAIXA_INVERTIDA);
        }
    }

    private void validarSobreposicao(
            Long profissionalId,
            Integer diaSemana,
            LocalTime horaInicio,
            LocalTime horaFim,
            Long ignoradoId) {
        boolean sobrepoe = repositorio
                .findByProfissionalIdAndDiaSemanaOrderByHoraInicioAsc(profissionalId, diaSemana)
                .stream()
                .filter(existente -> ignoradoId == null || !ignoradoId.equals(existente.getId()))
                .anyMatch(existente -> horaInicio.isBefore(existente.getHoraFim())
                        && existente.getHoraInicio().isBefore(horaFim));
        if (sobrepoe) {
            throw new DadosInvalidosException("horaInicio", MENSAGEM_SOBREPOSICAO);
        }
    }
}
