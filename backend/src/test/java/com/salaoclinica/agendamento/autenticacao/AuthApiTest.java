package com.salaoclinica.agendamento.autenticacao;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthApiTest {

    private static final String EMAIL = "admin@teste.local";
    private static final String SENHA = "senha-de-teste-123";
    private static final String SENHA_ERRADA = "senha-errada-123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TentativasLoginService tentativasLogin;

    @BeforeEach
    void limparTentativas() {
        tentativasLogin.limpar();
    }

    @Test
    void statusECSRFPermanEcemPublicosComCabecalhosDeSeguranca() throws Exception {
        mockMvc.perform(get("/api/status"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));

        mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("XSRF-TOKEN"))
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void protegeEndpointsSemSessaoComErroJson() throws Exception {
        mockMvc.perform(get("/api/profissionais"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensagem").value("Autenticação necessária."));
    }

    @Test
    void loginCorretoCriaSessaoEPermiteAcessarApi() throws Exception {
        MockHttpSession sessao = loginComSessao();

        mockMvc.perform(get("/api/profissionais").session(sessao))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/auth/eu").session(sessao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL));
    }

    @Test
    void credenciaisInvalidasRetornamOMesmoErroGenerico() throws Exception {
        String senhaErrada = login(EMAIL, SENHA_ERRADA)
                .andExpect(status().isUnauthorized())
                .andReturn()
                .getResponse()
                .getContentAsString();
        String emailErrado = login("outro@teste.local", SENHA)
                .andExpect(status().isUnauthorized())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertEquals(senhaErrada, emailErrado);
        assertTrue(senhaErrada.contains(AuthController.MENSAGEM_CREDENCIAIS_INVALIDAS));
    }

    @Test
    void bloqueiaSextaTentativaAposCincoFalhas() throws Exception {
        for (int tentativa = 0; tentativa < 5; tentativa++) {
            login(EMAIL, SENHA_ERRADA).andExpect(status().isUnauthorized());
        }

        login(EMAIL, SENHA)
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.mensagem").value(AuthController.MENSAGEM_BLOQUEIO));
    }

    @Test
    void loginCorretoAntesDoLimiteZeraContadorDeFalhas() throws Exception {
        for (int tentativa = 0; tentativa < 4; tentativa++) {
            login(EMAIL, SENHA_ERRADA).andExpect(status().isUnauthorized());
        }
        login(EMAIL, SENHA).andExpect(status().isOk());

        for (int tentativa = 0; tentativa < 4; tentativa++) {
            login(EMAIL, SENHA_ERRADA).andExpect(status().isUnauthorized());
        }
        login(EMAIL, SENHA).andExpect(status().isOk());
    }

    @Test
    void bloqueioNaoRevelaSeEmailExiste() throws Exception {
        for (int tentativa = 0; tentativa < 5; tentativa++) {
            login(EMAIL, SENHA_ERRADA).andExpect(status().isUnauthorized());
        }
        for (int tentativa = 0; tentativa < 5; tentativa++) {
            login("inexistente@teste.local", SENHA_ERRADA).andExpect(status().isUnauthorized());
        }

        String bloqueioEmailExistente = login(EMAIL, SENHA_ERRADA)
                .andExpect(status().isTooManyRequests())
                .andReturn()
                .getResponse()
                .getContentAsString();
        String bloqueioEmailInexistente = login("inexistente@teste.local", SENHA_ERRADA)
                .andExpect(status().isTooManyRequests())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertEquals(bloqueioEmailExistente, bloqueioEmailInexistente);
    }

    @Test
    void logoutInvalidaSessaoEProtegeNovamente() throws Exception {
        MockHttpSession sessao = loginComSessao();

        mockMvc.perform(post("/api/auth/logout").session(sessao))
                .andExpect(status().isNoContent());
        assertTrue(sessao.isInvalid());

        mockMvc.perform(get("/api/profissionais"))
                .andExpect(status().isUnauthorized());
    }

    private ResultActions login(String email, String senha) throws Exception {
        String corpo = objectMapper.writeValueAsString(Map.of("email", email, "senha", senha));
        return mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo));
    }

    private MockHttpSession loginComSessao() throws Exception {
        MvcResult resultado = login(EMAIL, SENHA)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andReturn();
        MockHttpSession sessao = (MockHttpSession) resultado.getRequest().getSession(false);
        assertNotNull(sessao);
        return sessao;
    }
}
