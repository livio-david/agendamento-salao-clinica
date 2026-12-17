# Backlog

Issue-ready epics → stories with stable IDs and acceptance criteria. Detailed agent-ready specs live under
[`../specs/`](../specs/); this is the index + AC source. Keep AC summaries observable (see
[spec-standards.md](../../.claude/rules/spec-standards.md)).

Legend: priority P0 (blocker) · P1 (core) · P2 (nice-to-have). Status: pending · review · done.

## EPIC CORE — Sistema de Agendamento para Salão e Clínica

| ID | Story | Pri | Spec | Status | Acceptance (summary) |
|---|---|---|---|---|---|
| SLICE-00 | Setup de backend, frontend, banco, Flyway e tela inicial | P0 | [00-scaffold.md](../specs/00-scaffold.md) | done | Backend Spring Boot responde a status, Flyway migra base, frontend Vite renderiza tela inicial e docker-compose disponível |
| SLICE-01 | Cadastros base: Profissionais, Serviços e Clientes | P0 | [01-cadastros-base.md](../specs/01-cadastros-base.md) | review | CRUD completo de profissionais, serviços e clientes com validação de dados |
| SLICE-02 | Horários de trabalho (dois turnos) e bloqueios por profissional | P0 | [02-expediente-bloqueios.md](../specs/02-expediente-bloqueios.md) | review | Configuração de expediente semanal com turno duplo e gestão de bloqueios |
| SLICE-03 | Criação de agendamento e algoritmo anticonflito | P0 | [03-agendamentos.md](../specs/03-agendamentos.md) | review | Criação, edição e cancelamento de agendamentos, com cálculo de fim, snapshot do serviço, validação de conflito e tela Agenda |
| SLICE-04 | Agenda semanal por profissional e lembrete de WhatsApp | P1 | [04-agenda-semana-whatsapp.md](../specs/04-agenda-semana-whatsapp.md) | review | Visão de segunda a domingo com filtro por profissional, resumo de ativos e receita prevista, abertura da agenda diária e botão de lembrete WhatsApp com telefone normalizado |
| SLICE-05 | Cancelamento e reagendamento com checagem de conflito | P1 | [05-cancelar-reagendar.md](../specs/05-cancelar-reagendar.md) | pending | Cancelamento libera horário e reagendamento valida novo slot ignorando próprio ID |
| SLICE-06 | Gerador de link e mensagem de lembrete WhatsApp | P1 | [06-lembrete-whatsapp.md](../specs/06-lembrete-whatsapp.md) | pending | Geração de texto formatado e link wa.me pronto com telefone sanitizado |
| SLICE-07 | Login do dono com sessão em cookie e proteção da API | P1 | [05-login-dono.md](../specs/05-login-dono.md) | review | Login via OWNER_EMAIL/OWNER_PASSWORD com hash BCrypt, sessão HttpOnly de 8h, CSRF, logout, rate limit e tela de login |
| SLICE-08 | Design system e identidade visual | P1 | [06-design-system.md](../specs/06-design-system.md) | review | Tema centralizado, shell responsivo, componentes visuais reutilizáveis, cor por profissional, estados vazios e destaque do dia atual sem alterar API ou banco |
| SLICE-09 | Dados de demonstração | P2 | [07-dados-demonstracao.md](../specs/07-dados-demonstracao.md) | review | Com `DEMO_SEED=true`, salão fictício completo com agenda relativa ao dia atual, idempotente e sem tocar dados reais |
| SLICE-10 | Marca Agenda Viva e profissionalização visual | P1 | [08-marca-agenda-viva.md](../specs/08-marca-agenda-viva.md) | review | Marca Agenda Viva em SVG próprio, favicon, login com painel de marca, cards com avatar, estados vazios ilustrados e Início como painel do dia sem alterar backend, API ou banco |
| SLICE-11 | Tela pública de apresentação | P1 | [09-tela-apresentacao.md](../specs/09-tela-apresentacao.md) | review | Rota pública `/apresentacao` sem login com chamada, dores, como funciona, recursos, prévia visual própria, planos, FAQ, WhatsApp opcional por `VITE_WHATSAPP_NUMERO`, chamada final e rodapé, sem alterar backend, API ou banco |
