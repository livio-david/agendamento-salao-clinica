package com.salaoclinica.agendamento.cliente;

import com.salaoclinica.agendamento.shared.Texto;
import com.salaoclinica.agendamento.web.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private static final String MENSAGEM_NAO_ENCONTRADO = "Cliente não encontrado.";

    private final ClienteRepository repositorio;

    public ClienteService(ClienteRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return repositorio.findByAtivoTrueOrderByNomeAsc()
                .stream()
                .map(ClienteResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscar(Long id) {
        return ClienteResponse.de(buscarAtivo(id));
    }

    @Transactional
    public ClienteResponse criar(ClienteRequest requisicao) {
        Cliente cliente = new Cliente(
                Texto.obrigatorio(requisicao.nome()),
                Texto.obrigatorio(requisicao.telefone()),
                Texto.opcional(requisicao.email()),
                Texto.opcional(requisicao.observacoes())
        );
        return ClienteResponse.de(repositorio.save(cliente));
    }

    @Transactional
    public ClienteResponse atualizar(Long id, ClienteRequest requisicao) {
        Cliente cliente = buscarAtivo(id);
        cliente.atualizar(
                Texto.obrigatorio(requisicao.nome()),
                Texto.obrigatorio(requisicao.telefone()),
                Texto.opcional(requisicao.email()),
                Texto.opcional(requisicao.observacoes())
        );
        return ClienteResponse.de(cliente);
    }

    @Transactional
    public void excluir(Long id) {
        Cliente cliente = repositorio.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(MENSAGEM_NAO_ENCONTRADO));
        cliente.desativar();
    }

    public Cliente buscarAtivo(Long id) {
        return repositorio.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(MENSAGEM_NAO_ENCONTRADO));
    }

    public Cliente buscarPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(MENSAGEM_NAO_ENCONTRADO));
    }
}
