# Glossary

The project's domain vocabulary — the opinionated terms code and docs MUST use. One term per entry.

## Core terms

**Profissional** — pessoa que atende no estabelecimento. Na v1, qualquer profissional pode realizar qualquer serviço; não existe vínculo profissional-serviço.

**Serviço** — trabalho oferecido pelo estabelecimento, com nome, duração em minutos e preço.

**Cliente** — pessoa atendida pelo estabelecimento, com nome, telefone, e-mail opcional e observações opcionais.

**Cadastro base** — conjunto de profissionais, serviços e clientes necessário para criar agendamentos.

**Exclusão lógica** — remoção operacional que marca o registro como inativo (`ativo = false`) em vez de apagá-lo; registros inativos não aparecem nas listagens nem nas consultas por id.

**Horário de trabalho (expediente)** — faixa semanal de atendimento de um profissional, identificada por dia da semana (`1` a `7`, segunda a domingo) e por hora de início e fim (`HH:mm`); o profissional pode ter vários turnos no mesmo dia desde que as faixas não se sobreponham.

**Bloqueio** — indisponibilidade pontual de um profissional, com início, fim (`AAAA-MM-DDTHH:mm`) e motivo; não altera o expediente semanal e impede agendamentos que se sobreponham a ele.

**Agendamento** — reserva de um serviço para um cliente com um profissional, com início, fim calculado a partir da duração do serviço, status (`AGENDADO` ou `CANCELADO`) e snapshot de duração e preço do serviço.

**Snapshot do serviço** — cópia de `duracaoMinutos` e `preco` no agendamento no momento da criação; mudanças posteriores no serviço não alteram agendamentos existentes, e a troca de serviço na edição gera novo snapshot.

**Agenda semanal** — visão da semana de segunda a domingo com os agendamentos de todos os profissionais ou de um profissional filtrado, incluindo cancelados. O resumo da semana soma os agendamentos `AGENDADO` e seus preços snapshot para calcular a receita prevista.

**Lembrete de WhatsApp** — mensagem pronta com cliente, serviço, profissional, data e hora, aberta pelo botão `WhatsApp` em uma nova aba via link `wa.me`; não há envio automático. O telefone é normalizado removendo caracteres não numéricos, prefixando `55` em números locais de 10 ou 11 dígitos e mantendo números de 12 ou 13 dígitos já iniciados em `55`; outros formatos são inválidos para WhatsApp.

**Dono** — único usuário autenticado do sistema. As credenciais vêm de `OWNER_EMAIL` e `OWNER_PASSWORD`; a senha existe apenas como hash BCrypt em memória e nunca é armazenada em texto puro nem registrada em log.

**Sessão do dono** — sessão HTTP criada no login e identificada por cookie `HttpOnly`, `SameSite=Lax` e `Secure` quando configurado. Expira após 8 horas de inatividade; não há token em `localStorage`.

**Token CSRF** — token exposto no cookie `XSRF-TOKEN` e exigido no header `X-XSRF-TOKEN` em requisições mutantes. A SPA obtém o token em `GET /api/auth/csrf` quando o cookie ainda não existe.

**Rate limit de login** — bloqueio de 15 minutos após cinco falhas seguidas de login para o mesmo e-mail normalizado e IP. O contador fica em memória por instância, é zerado em login bem-sucedido e não revela se o e-mail existe.

**Cor do profissional** — cor estável derivada do `id` do profissional pela função pura `corDoProfissional` sobre a paleta fixa `PALETA_PROFISSIONAIS` em `frontend/src/shared/cores.ts`; identifica o profissional na `Agenda` e na `Semana` sem persistência no banco.

**Agenda Viva** — nome e marca do produto, com a tagline "Seu salão com a agenda sempre viva" e símbolo SVG próprio de dois círculos sobrepostos em grafite e lima com ponteiros de relógio no encontro, aplicado no login, no shell, no favicon e na documentação.

**Identidade visual** — padrão de aparência da Agenda Viva centralizado em `frontend/src/styles/tema.css`, com fundo `#F7FBEF`, lateral grafite `#262A24`, destaque lima `#84CC16` com texto `#1A2E05`, ação principal `#4D7C0F`, textos `#20241C`, cards brancos de canto máximo 8px e tipografia do sistema; a marca e o logo ficam em `frontend/src/components/Brand.tsx`.

**Painel do dia** — tela `Início` do dono, com saudação conforme a hora local, data de hoje, total de agendamentos ativos, próximo cliente, receita prevista dos `AGENDADO`, lista dos agendamentos de hoje e atalhos para `Agenda`, `Semana` e `Novo agendamento`.

**Dados de demonstração (seed demo)** — catálogo fictício criado na inicialização apenas com `DEMO_SEED=true`, relativo ao dia atual e registrado em `demo_seed_registro`; é idempotente, nunca altera dados reais e recusa execução em banco com dados não demonstrativos.

**Página de apresentação** — rota pública `/apresentacao` do frontend, acessível sem login, que apresenta o Agenda Viva com chamada, dores, como funciona, recursos, prévia visual da semana, planos, perguntas frequentes, chamada final e rodapé. Os botões `Ver demonstração` e `Entrar` levam à tela de login existente em `/`; as demais telas continuam protegidas.

**WhatsApp da apresentação** — botão `Falar no WhatsApp` da página de apresentação, cujo link é montado por `montarLinkWhatsAppComercial` em `frontend/src/shared/whatsapp.ts` a partir de `VITE_WHATSAPP_NUMERO`; sem número válido, aponta para `#planos` e nunca exibe número fictício.

## How to use this file

- Define each core entity and the relationships between them (what is distinct from what, and why).
- When two concepts are easy to conflate, say explicitly how they differ.
- Keep it current: when a term's meaning changes, update it here (via `sync-living-docs`), do not append a note.
