package com.salaoclinica.agendamento.demo;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public class DemoSeedRegistroRepository {

    private final JdbcTemplate jdbcTemplate;

    public DemoSeedRegistroRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<Long> buscarRegistroId(String tipo, String chave) {
        List<Long> encontrados = jdbcTemplate.query(
                "select registro_id from demo_seed_registro where tipo = ? and chave = ?",
                (resultado, numeroLinha) -> resultado.getLong(1),
                tipo,
                chave);
        return encontrados.stream().findFirst();
    }

    public Set<Long> listarRegistroIds(String tipo) {
        List<Long> ids = jdbcTemplate.queryForList(
                "select registro_id from demo_seed_registro where tipo = ?",
                Long.class,
                tipo);
        return new HashSet<>(ids);
    }

    public void salvar(String tipo, String chave, long registroId) {
        int atualizados = jdbcTemplate.update(
                "update demo_seed_registro set registro_id = ?, atualizado_em = CURRENT_TIMESTAMP "
                        + "where tipo = ? and chave = ?",
                registroId,
                tipo,
                chave);
        if (atualizados == 0) {
            jdbcTemplate.update(
                    "insert into demo_seed_registro (tipo, chave, registro_id) values (?, ?, ?)",
                    tipo,
                    chave,
                    registroId);
        }
    }

    public void excluirPorTipo(String tipo) {
        jdbcTemplate.update("delete from demo_seed_registro where tipo = ?", tipo);
    }
}
