package com.salaoclinica.agendamento.servico;

import com.salaoclinica.agendamento.shared.Texto;
import com.salaoclinica.agendamento.web.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServicoService {

    private static final String MENSAGEM_NAO_ENCONTRADO = "Serviço não encontrado.";

    private final ServicoRepository repositorio;

    public ServicoService(ServicoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional(readOnly = true)
    public List<ServicoResponse> listar() {
        return repositorio.findByAtivoTrueOrderByNomeAsc()
                .stream()
                .map(ServicoResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public ServicoResponse buscar(Long id) {
        return ServicoResponse.de(buscarAtivo(id));
    }

    @Transactional
    public ServicoResponse criar(ServicoRequest requisicao) {
        Servico servico = new Servico(
                Texto.obrigatorio(requisicao.nome()),
                requisicao.duracaoMinutos(),
                requisicao.preco()
        );
        return ServicoResponse.de(repositorio.save(servico));
    }

    @Transactional
    public ServicoResponse atualizar(Long id, ServicoRequest requisicao) {
        Servico servico = buscarAtivo(id);
        servico.atualizar(
                Texto.obrigatorio(requisicao.nome()),
                requisicao.duracaoMinutos(),
                requisicao.preco()
        );
        return ServicoResponse.de(servico);
    }

    @Transactional
    public void excluir(Long id) {
        Servico servico = repositorio.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(MENSAGEM_NAO_ENCONTRADO));
        servico.desativar();
    }

    public Servico buscarAtivo(Long id) {
        return repositorio.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(MENSAGEM_NAO_ENCONTRADO));
    }

    public Servico buscarPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(MENSAGEM_NAO_ENCONTRADO));
    }
}
