# Glossary

The project's domain vocabulary — the opinionated terms code and docs MUST use. One term per entry.

## Core terms

**Profissional** — pessoa que atende no estabelecimento. Na v1, qualquer profissional pode realizar qualquer serviço; não existe vínculo profissional-serviço.

**Serviço** — trabalho oferecido pelo estabelecimento, com nome, duração em minutos e preço.

**Cliente** — pessoa atendida pelo estabelecimento, com nome, telefone, e-mail opcional e observações opcionais.

**Cadastro base** — conjunto de profissionais, serviços e clientes necessário para criar agendamentos.

**Exclusão lógica** — remoção operacional que marca o registro como inativo (`ativo = false`) em vez de apagá-lo; registros inativos não aparecem nas listagens nem nas consultas por id.

## How to use this file

- Define each core entity and the relationships between them (what is distinct from what, and why).
- When two concepts are easy to conflate, say explicitly how they differ.
- Keep it current: when a term's meaning changes, update it here (via `sync-living-docs`), do not append a note.
