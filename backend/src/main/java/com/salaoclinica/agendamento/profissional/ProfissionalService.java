package com.salaoclinica.agendamento.profissional;

import com.salaoclinica.agendamento.shared.Texto;
import com.salaoclinica.agendamento.web.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProfissionalService {

    private static final String MENSAGEM_NAO_ENCONTRADO = "Profissional não encontrado.";

    private final ProfissionalRepository repositorio;

    public ProfissionalService(ProfissionalRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional(readOnly = true)
    public List<ProfissionalResponse> listar() {
        return repositorio.findByAtivoTrueOrderByNomeAsc()
                .stream()
                .map(ProfissionalResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProfissionalResponse buscar(Long id) {
        return ProfissionalResponse.de(buscarAtivo(id));
    }

    @Transactional
    public ProfissionalResponse criar(ProfissionalRequest requisicao) {
        Profissional profissional = new Profissional(
                Texto.obrigatorio(requisicao.nome()),
                Texto.obrigatorio(requisicao.telefone()),
                Texto.opcional(requisicao.especialidade())
        );
        return ProfissionalResponse.de(repositorio.save(profissional));
    }

    @Transactional
    public ProfissionalResponse atualizar(Long id, ProfissionalRequest requisicao) {
        Profissional profissional = buscarAtivo(id);
        profissional.atualizar(
                Texto.obrigatorio(requisicao.nome()),
                Texto.obrigatorio(requisicao.telefone()),
                Texto.opcional(requisicao.especialidade())
        );
        return ProfissionalResponse.de(profissional);
    }

    @Transactional
    public void excluir(Long id) {
        Profissional profissional = repositorio.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(MENSAGEM_NAO_ENCONTRADO));
        profissional.desativar();
    }

    public void exigirAtivo(Long id) {
        buscarAtivo(id);
    }

    public Profissional buscarAtivo(Long id) {
        return repositorio.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(MENSAGEM_NAO_ENCONTRADO));
    }

    @Transactional
    public Profissional buscarAtivoParaAtualizacao(Long id) {
        return repositorio.buscarAtivoParaAtualizacao(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(MENSAGEM_NAO_ENCONTRADO));
    }

    public Profissional buscarPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(MENSAGEM_NAO_ENCONTRADO));
    }
}
