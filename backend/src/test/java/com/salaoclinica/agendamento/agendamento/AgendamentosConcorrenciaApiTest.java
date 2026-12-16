package com.salaoclinica.agendamento.agendamento;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AgendamentosConcorrenciaApiTest extends AgendamentoApiTestBase {

    private static final String DIA = "2099-12-21";
    private static final int REQUISICOES = 2;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void serializaCriacoesConcorrentesDoMesmoProfissionalEHorario() throws Exception {
        long profissionalId = criarProfissional("Ana Souza");
        long servicoId = criarServico("Corte feminino", 60, 120.00);
        long clienteId = criarCliente("Maria Lima");

        try {
            criarTurno(profissionalId, 1, "08:00", "12:00");
            String payload = json(requisicao(profissionalId, servicoId, clienteId, DIA + "T09:00"));
            ExecutorService executor = Executors.newFixedThreadPool(REQUISICOES);
            CountDownLatch prontas = new CountDownLatch(REQUISICOES);
            CountDownLatch largada = new CountDownLatch(1);
            List<Future<Integer>> resultados = new ArrayList<>();

            try {
                for (int i = 0; i < REQUISICOES; i++) {
                    resultados.add(executor.submit(() -> {
                        prontas.countDown();
                        largada.await();
                        return mockMvc.perform(post(AGENDAMENTOS)
                                        .with(user("admin@teste.local").roles("DONO"))
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(payload))
                                .andReturn()
                                .getResponse()
                                .getStatus();
                    }));
                }
                prontas.await(10, TimeUnit.SECONDS);
                largada.countDown();

                List<Integer> status = new ArrayList<>();
                for (Future<Integer> resultado : resultados) {
                    status.add(resultado.get(10, TimeUnit.SECONDS));
                }
                assertThat(status).containsExactlyInAnyOrder(201, 409);
            } finally {
                executor.shutdownNow();
            }

            mockMvc.perform(get(AGENDAMENTOS)
                            .param("profissionalId", String.valueOf(profissionalId))
                            .param("data", DIA))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)));
        } finally {
            jdbcTemplate.update("delete from agendamentos where profissional_id = ?", profissionalId);
            jdbcTemplate.update("delete from horarios_trabalho where profissional_id = ?", profissionalId);
            jdbcTemplate.update("delete from servicos where id = ?", servicoId);
            jdbcTemplate.update("delete from clientes where id = ?", clienteId);
            jdbcTemplate.update("delete from profissionais where id = ?", profissionalId);
        }
    }
}
