# ADR-0002 — Exclusão lógica nos cadastros base

**Status:** Accepted  
**Date:** 2026-12-16  

## Context

Os cadastros de profissionais, serviços e clientes serão referenciados por agendamentos nas próximas fatias. Excluir fisicamente um registro pode apagar dados históricos e quebrar referências necessárias para a agenda e para a geração de lembretes. O dono do estabelecimento precisa remover registros da operação corrente sem perder o histórico.

## Decision

Adotamos exclusão lógica por meio do campo `ativo` nas tabelas `profissionais`, `servicos` e `clientes`. O endpoint `DELETE` marca `ativo = false`; listagens e consultas por id consideram apenas registros ativos.

## Consequences

- **Positivas:** preserva o histórico, evita quebra de referências futuras e torna o `DELETE` repetido idempotente.
- **Custos aceitos:** registros inativos acumulam no banco; consultas precisam filtrar `ativo = true`; não há reativação nesta v1.

## Alternatives considered

- **Exclusão física** — descartada porque apagaria dados que agendamentos futuros podem referenciar.
- **Exclusão lógica com data de exclusão** — descartada nesta v1 por não haver requisito de auditoria temporal.
