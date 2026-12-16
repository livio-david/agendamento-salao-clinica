package com.salaoclinica.agendamento.profissional;

import com.salaoclinica.agendamento.CadastroApiTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ProfissionaisApiTest extends CadastroApiTestBase {

    private static final String CAMINHO = "/api/profissionais";

    @Test
    void criaAtualizaEBuscaProfissional() throws Exception {
        long id = criar(CAMINHO, Map.<String, Object>of(
                "nome", "Ana Souza",
                "telefone", "(11) 99999-0000",
                "especialidade", "Cabeleireira"
        ));

        mockMvc.perform(get(CAMINHO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value((int) id))
                .andExpect(jsonPath("$[0].nome").value("Ana Souza"))
                .andExpect(jsonPath("$[0].telefone").value("(11) 99999-0000"))
                .andExpect(jsonPath("$[0].especialidade").value("Cabeleireira"));

        mockMvc.perform(put(CAMINHO + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.<String, Object>of(
                                "nome", "Ana Souza Lima",
                                "telefone", "(11) 98888-0000",
                                "especialidade", "Colorista"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value((int) id))
                .andExpect(jsonPath("$.nome").value("Ana Souza Lima"))
                .andExpect(jsonPath("$.telefone").value("(11) 98888-0000"))
                .andExpect(jsonPath("$.especialidade").value("Colorista"));

        mockMvc.perform(get(CAMINHO + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Ana Souza Lima"))
                .andExpect(jsonPath("$.especialidade").value("Colorista"));
    }

    @Test
    void rejeitaProfissionalComCamposObrigatoriosVazios() throws Exception {
        mockMvc.perform(post(CAMINHO)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "nome", "",
                                "telefone", "   ",
                                "especialidade", ""
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
                .andExpect(jsonPath("$.erros.nome").value("Informe o nome do profissional."))
                .andExpect(jsonPath("$.erros.telefone").value("Informe o telefone do profissional."));
    }

    @Test
    void criaProfissionalComEspecialidadeEmBranco() throws Exception {
        mockMvc.perform(post(CAMINHO)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.<String, Object>of(
                                "nome", "Bia Nunes",
                                "telefone", "(11) 97777-3333",
                                "especialidade", "   "
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Bia Nunes"))
                .andExpect(jsonPath("$.especialidade").value(nullValue()));
    }

    @Test
    void permiteNomesDuplicados() throws Exception {
        criar(CAMINHO, Map.<String, Object>of("nome", "Ana Souza", "telefone", "(11) 99999-0000"));
        criar(CAMINHO, Map.<String, Object>of("nome", "Ana Souza", "telefone", "(11) 98888-0000"));

        mockMvc.perform(get(CAMINHO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void rejeitaCorpoJsonMalformado() throws Exception {
        mockMvc.perform(post(CAMINHO)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Corpo da requisição inválido."));
    }

    @Test
    void excluiProfissionalLogicamente() throws Exception {
        long id = criar(CAMINHO, Map.<String, Object>of(
                "nome", "Ana Souza",
                "telefone", "(11) 99999-0000",
                "especialidade", "Cabeleireira"
        ));

        mockMvc.perform(delete(CAMINHO + "/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(CAMINHO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(get(CAMINHO + "/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Profissional não encontrado."));

        mockMvc.perform(put(CAMINHO + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.<String, Object>of(
                                "nome", "Ana Souza",
                                "telefone", "(11) 99999-0000",
                                "especialidade", "Cabeleireira"
                        ))))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete(CAMINHO + "/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete(CAMINHO + "/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Profissional não encontrado."));
    }
}
