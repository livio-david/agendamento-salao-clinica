package com.salaoclinica.agendamento.cliente;

import com.salaoclinica.agendamento.CadastroApiTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.Map;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ClientesApiTest extends CadastroApiTestBase {

    private static final String CAMINHO = "/api/clientes";

    @Test
    void criaAtualizaEBuscaCliente() throws Exception {
        long id = criar(CAMINHO, Map.<String, Object>of(
                "nome", "Maria Lima",
                "telefone", "(11) 98888-1111",
                "email", "maria@example.com",
                "observacoes", "Prefere manhã"
        ));

        mockMvc.perform(get(CAMINHO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value((int) id))
                .andExpect(jsonPath("$[0].nome").value("Maria Lima"))
                .andExpect(jsonPath("$[0].telefone").value("(11) 98888-1111"))
                .andExpect(jsonPath("$[0].email").value("maria@example.com"))
                .andExpect(jsonPath("$[0].observacoes").value("Prefere manhã"));

        mockMvc.perform(put(CAMINHO + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.<String, Object>of(
                                "nome", "Maria Lima Souza",
                                "telefone", "(11) 97777-2222",
                                "email", "maria.souza@example.com",
                                "observacoes", "Prefere tarde"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value((int) id))
                .andExpect(jsonPath("$.nome").value("Maria Lima Souza"))
                .andExpect(jsonPath("$.telefone").value("(11) 97777-2222"))
                .andExpect(jsonPath("$.email").value("maria.souza@example.com"))
                .andExpect(jsonPath("$.observacoes").value("Prefere tarde"));

        mockMvc.perform(get(CAMINHO + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Maria Lima Souza"))
                .andExpect(jsonPath("$.email").value("maria.souza@example.com"));
    }

    @Test
    void rejeitaClienteComCamposInvalidos() throws Exception {
        mockMvc.perform(post(CAMINHO)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "nome", "",
                                "telefone", "   ",
                                "email", "invalido"
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
                .andExpect(jsonPath("$.erros.nome").value("Informe o nome do cliente."))
                .andExpect(jsonPath("$.erros.telefone").value("Informe o telefone do cliente."))
                .andExpect(jsonPath("$.erros.email").value("Informe um e-mail válido."));
    }

    @Test
    void criaClienteComCamposOpcionaisEmBranco() throws Exception {
        mockMvc.perform(post(CAMINHO)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "nome", "João Pereira",
                                "telefone", "(11) 96666-4444",
                                "email", "",
                                "observacoes", "   "
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("João Pereira"))
                .andExpect(jsonPath("$.email").value(nullValue()))
                .andExpect(jsonPath("$.observacoes").value(nullValue()));
    }

    @Test
    void excluiClienteLogicamente() throws Exception {
        long id = criar(CAMINHO, Map.<String, Object>of(
                "nome", "Maria Lima",
                "telefone", "(11) 98888-1111",
                "email", "maria@example.com",
                "observacoes", "Prefere manhã"
        ));

        mockMvc.perform(delete(CAMINHO + "/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(CAMINHO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(get(CAMINHO + "/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Cliente não encontrado."));

        mockMvc.perform(put(CAMINHO + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.<String, Object>of(
                                "nome", "Maria Lima",
                                "telefone", "(11) 98888-1111",
                                "email", "maria@example.com",
                                "observacoes", "Prefere manhã"
                        ))))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete(CAMINHO + "/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete(CAMINHO + "/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Cliente não encontrado."));
    }
}
