package com.salaoclinica.agendamento.servico;

import com.salaoclinica.agendamento.CadastroApiTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ServicosApiTest extends CadastroApiTestBase {

    private static final String CAMINHO = "/api/servicos";

    @Test
    void criaAtualizaEBuscaServico() throws Exception {
        long id = criar(CAMINHO, Map.<String, Object>of(
                "nome", "Corte feminino",
                "duracaoMinutos", 60,
                "preco", 120.00
        ));

        mockMvc.perform(get(CAMINHO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value((int) id))
                .andExpect(jsonPath("$[0].nome").value("Corte feminino"))
                .andExpect(jsonPath("$[0].duracaoMinutos").value(60))
                .andExpect(jsonPath("$[0].preco").value(120.0));

        mockMvc.perform(put(CAMINHO + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.<String, Object>of(
                                "nome", "Corte + escova",
                                "duracaoMinutos", 90,
                                "preco", 180.50
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value((int) id))
                .andExpect(jsonPath("$.nome").value("Corte + escova"))
                .andExpect(jsonPath("$.duracaoMinutos").value(90))
                .andExpect(jsonPath("$.preco").value(180.5));

        mockMvc.perform(get(CAMINHO + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Corte + escova"))
                .andExpect(jsonPath("$.duracaoMinutos").value(90))
                .andExpect(jsonPath("$.preco").value(180.5));
    }

    @Test
    void rejeitaServicoComNomeDuracaoEPrecoInvalidos() throws Exception {
        mockMvc.perform(post(CAMINHO)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.<String, Object>of(
                                "nome", " ",
                                "duracaoMinutos", 0,
                                "preco", -1
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
                .andExpect(jsonPath("$.erros.nome").value("Informe o nome do serviço."))
                .andExpect(jsonPath("$.erros.duracaoMinutos").value("A duração deve ser de pelo menos 1 minuto."))
                .andExpect(jsonPath("$.erros.preco").value("O preço não pode ser negativo."));
    }

    @Test
    void excluiServicoLogicamente() throws Exception {
        long id = criar(CAMINHO, Map.<String, Object>of(
                "nome", "Corte feminino",
                "duracaoMinutos", 60,
                "preco", 120.00
        ));

        mockMvc.perform(delete(CAMINHO + "/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(CAMINHO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(get(CAMINHO + "/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Serviço não encontrado."));

        mockMvc.perform(put(CAMINHO + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.<String, Object>of(
                                "nome", "Corte feminino",
                                "duracaoMinutos", 60,
                                "preco", 120.00
                        ))))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete(CAMINHO + "/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete(CAMINHO + "/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Serviço não encontrado."));
    }
}
