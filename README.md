# Agenda Viva — Salão, Barbearia & Clínica

**Seu salão com a agenda sempre viva.** Sistema web para salões, barbearias e clínicas gerenciarem profissionais, serviços, clientes e agendamentos sem conflito de horário, com geração de lembrete para WhatsApp.

## Capturas de tela

<img src="docs/capturas/07-apresentacao-desktop.png" alt="Página de apresentação no computador" width="900" />

Página de apresentação com prévia da semana organizada por profissional.

<img src="docs/capturas/01-apresentacao-celular.png" alt="Página de apresentação no celular" width="280" />

Apresentação no celular.

<img src="docs/capturas/02-inicio-celular.png" alt="Painel do dia no celular" width="280" />

Painel do dia no celular: agendamentos de hoje, próximo cliente e receita prevista.

<img src="docs/capturas/03-agenda-celular.png" alt="Agenda do dia no celular" width="280" />

Agenda do dia em cartões no celular, com lembrete por WhatsApp e cancelamento em um toque. O cancelado continua visível, riscado, e libera o horário.

<img src="docs/capturas/04a-semana-resumo-celular.png" alt="Resumo da semana no celular" width="280" /> <img src="docs/capturas/04b-semana-cartoes-celular.png" alt="Cartões da semana no celular" width="280" />

Semana no celular: resumo com receita prevista e dias empilhados. Cada cor é um profissional; profissionais diferentes atendem ao mesmo tempo sem conflito, porque são agendas separadas. O sistema só bloqueia colisão do mesmo profissional.

<img src="docs/capturas/05-novo-agendamento-celular.png" alt="Novo agendamento no celular" width="280" />

Novo agendamento aberto direto pelo atalho do Início.

<img src="docs/capturas/06-semana-desktop.png" alt="Semana completa no computador" width="900" />

Semana completa no computador, os 7 dias lado a lado sem rolagem lateral.

## Objetivo

Evitar sobreposição de agendamentos por profissional, respeitar expediente e bloqueios e oferecer uma visão diária e semanal para o dono do estabelecimento. O projeto é construído em fatias incrementais e testáveis, com foco em um código que o desenvolvedor consiga explicar e defender.

## Stack

- **Backend:** Java 21, Spring Boot 3.5.16, Spring Data JPA, Spring Security, Flyway, PostgreSQL.
- **Frontend:** React 19, TypeScript, Vite, CSS organizado (sem framework de UI).
- **Banco local:** PostgreSQL 16 via Docker Compose ou instância instalada na máquina.
- **Testes:** JUnit 5, Spring Boot Test, MockMvc, Spring Security Test, H2 em memória no perfil de teste.

## Estrutura

```text
backend/       API REST Spring Boot e migrações Flyway
frontend/      SPA React + TypeScript + Vite
docs/          especificações, ADRs e backlog
docker-compose.yml  PostgreSQL local via Docker
.env.example         variáveis de ambiente documentadas
```

## Como rodar

### Com Docker

Pré-requisitos: Docker com Compose, Java 21 e Node.js.

```bash
# 1. Na raiz: sobe apenas o PostgreSQL
docker compose up -d postgres

# 2. Backend — credenciais obrigatórias do dono
export OWNER_EMAIL="dono@exemplo.com"
export OWNER_PASSWORD="defina-uma-senha-com-10-caracteres"
mvn -f backend/pom.xml spring-boot:run

# 3. Em outro terminal: frontend
npm --prefix frontend install
npm --prefix frontend run dev
```

Acesse `http://localhost:5173`; a página pública de apresentação fica em
`http://localhost:5173/apresentacao` e a API em `http://localhost:8080`. No PowerShell use `$env:OWNER_EMAIL=...`,
`$env:OWNER_PASSWORD=...`, `mvn.cmd` e `npm.cmd`. O backend não inicia sem `OWNER_EMAIL` e `OWNER_PASSWORD`;
a senha precisa ter pelo menos 10 caracteres.

### Sem Docker (PostgreSQL local)

Crie o banco `agendamento_db` e garanta usuário/senha/porta compatíveis ou ajuste as variáveis:

```powershell
psql -U postgres -c "CREATE DATABASE agendamento_db;"
$env:DB_URL="jdbc:postgresql://localhost:5432/agendamento_db"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="sua_senha_local"
$env:OWNER_EMAIL="dono@exemplo.com"
$env:OWNER_PASSWORD="defina-uma-senha-com-10-caracteres"
mvn.cmd -f backend/pom.xml spring-boot:run
```

Em Bash, use `export` para as mesmas variáveis e `mvn`. Em outro terminal: `npm --prefix frontend install` e
`npm --prefix frontend run dev`.

### Variáveis de ambiente

Copie `.env.example` para `.env` apenas para customizar; `.env` é gitignored e credenciais reais nunca são
commitadas. O Spring Boot lê variáveis do processo, não o arquivo `.env`.

| Variável | Padrão | Uso |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/agendamento_db` | Conexão JDBC |
| `DB_NAME` | `agendamento_db` | Nome do banco no Compose |
| `DB_USERNAME` | `postgres` | Usuário do banco |
| `DB_PASSWORD` | `postgres` | Senha local do banco |
| `SERVER_PORT` | `8080` | Porta da API |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Origens permitidas |
| `APP_TIMEZONE` | `America/Sao_Paulo` | Fuso horário de negócio |
| `OWNER_EMAIL` | — (obrigatório) | E-mail do dono para login |
| `OWNER_PASSWORD` | — (obrigatório) | Senha do dono; mínimo de 10 caracteres |
| `SESSION_COOKIE_SECURE` | `false` | Marca o cookie de sessão como `Secure`; `true` com HTTPS |
| `DEMO_SEED` | `false` | Prepara dados fictícios de demonstração ao iniciar; exige banco sem dados reais |
| `VITE_WHATSAPP_NUMERO` | — (opcional) | Número do botão `Falar no WhatsApp` em `/apresentacao`; vazio aponta para a seção de planos |

## Dados de demonstração

Com `DEMO_SEED=true`, o backend prepara ao iniciar um salão fictício completo: 3 profissionais, 6 serviços,
8 clientes, expediente de segunda a sábado em dois turnos, 1 bloqueio e agendamentos na semana atual e na
próxima, incluindo 1 cancelado. As datas são relativas ao dia atual.

```powershell
# PowerShell
$env:DEMO_SEED="true"
mvn.cmd -f backend/pom.xml spring-boot:run
```

Em Bash: `DEMO_SEED=true mvn -f backend/pom.xml spring-boot:run`. O padrão é `false`.

O seed é idempotente: reiniciar com a flag ligada reaproveita a base demo e atualiza apenas bloqueio e
agendamentos demo, sem duplicar. Se o banco já tiver qualquer dado real, o backend recusa executar o seed e
preserva tudo. Em domingos ou após o fim do expediente de sábado, a semana atual pode ficar sem agendamentos
futuros; a próxima semana é preenchida.

## Autenticação do dono

O sistema tem um único usuário, o dono do estabelecimento. A API expõe `POST /api/auth/login`,
`GET /api/auth/eu`, `POST /api/auth/logout`, `GET /api/auth/csrf` e o público `GET /api/status`. Todos os
demais endpoints `/api/**` exigem sessão e retornam `401` em JSON sem autenticação.

A sessão fica em cookie `HttpOnly`, `SameSite=Lax` e `Secure` quando configurado, com expiração de 8 horas
por inatividade; nenhum token é salvo em `localStorage`. A senha vira hash BCrypt na inicialização e nunca é
armazenada ou registrada em texto puro.

Com CSRF habilitado (padrão), a SPA lê o cookie `XSRF-TOKEN` e envia o header `X-XSRF-TOKEN` em requisições
mutantes. O login limita cinco falhas seguidas por e-mail normalizado + IP, bloqueando novas tentativas por
15 minutos com `429`; login correto zera o contador. Esse controle é em memória e vale para uma única
instância do backend.

## Identidade visual

A marca **Agenda Viva** usa logo SVG próprio definido em `frontend/src/components/Brand.tsx`, com tagline
"Seu salão com a agenda sempre viva" e favicon em `frontend/public/favicon.svg`. Cores, tipografia,
espaçamentos, raios, sombras, foco e movimento ficam em `frontend/src/styles/tema.css`; os demais estilos
consomem esses tokens, com fundo `#F7FBEF`, lateral grafite `#262A24`, destaque lima `#84CC16` e ação
principal `#4D7C0F`. No desktop, o app autenticado usa barra lateral grafite; no celular, topo compacto e
navegação inferior com alvos de toque de 44px. A tela `Início` funciona como painel do dia. A cor de cada
profissional é derivada do seu `id` por `corDoProfissional` em `frontend/src/shared/cores.ts`, sem
persistência no banco, e aparece nos cards de profissional, na `Agenda` e na `Semana`.

## Página pública de apresentação

A rota `/apresentacao` é pública, acessível sem login e renderiza a apresentação do Agenda Viva com chamada,
dores, como funciona, recursos, prévia visual própria da semana, planos, perguntas frequentes, chamada final
e rodapé. Os botões `Ver demonstração` e `Entrar` levam à tela de login existente em `/`; as demais telas
continuam protegidas. A página não depende da API para aparecer.

O botão `Falar no WhatsApp` usa `VITE_WHATSAPP_NUMERO`, normalizado por `montarLinkWhatsAppComercial` em
`frontend/src/shared/whatsapp.ts`. Informe apenas dígitos com DDD/DDI (por exemplo, no ambiente ou em
`frontend/.env`); sem número válido, o botão aponta para a seção de planos e nenhum número é exibido.

## Verificação

```bash
mvn.cmd test -f backend/pom.xml
npm.cmd test --prefix frontend
npm.cmd run build --prefix frontend
```

Endpoint de status: `GET http://localhost:8080/api/status` retorna
`{"status":"UP","fusoHorario":"America/Sao_Paulo","versao":"1.0.0"}`.

## Principais decisões

- **Arquitetura:** [ADR-0001](docs/decisions/adr/0001-technology-stack.md); controllers finos, services com regras de negócio, repositórios Spring Data JPA e DTOs separados das entidades.
- **Migrações:** todo schema nasce em `backend/src/main/resources/db/migration/` via Flyway.
- **Configuração:** credenciais, portas e flags vêm de variáveis de ambiente.
- **Segurança:** sessão em cookie e CSRF por cookie/header, sem JWT ou token no navegador.
- **Testes:** H2 em memória no perfil `test` valida inicialização e migrações; a aplicação real usa PostgreSQL.
- **Escopo da v1:** sem pagamento, multitenancy, app móvel, envio automático por API do WhatsApp ou cadastro público de clientes.

## Documentação

- [Backlog](docs/backlog/BACKLOG.md) · [Glossário](GLOSSARY.md)
- [ADR-0001 — Stack](docs/decisions/adr/0001-technology-stack.md) · [ADR-0002 — Exclusão lógica](docs/decisions/adr/0002-exclusao-logica-cadastros.md)
- Specs: [00](docs/specs/00-scaffold.md) · [01](docs/specs/01-cadastros-base.md) · [02](docs/specs/02-expediente-bloqueios.md) · [03](docs/specs/03-agendamentos.md) · [04](docs/specs/04-agenda-semana-whatsapp.md) · [05](docs/specs/05-login-dono.md) · [06](docs/specs/06-design-system.md) · [07](docs/specs/07-dados-demonstracao.md) · [08](docs/specs/08-marca-agenda-viva.md) · [09](docs/specs/09-tela-apresentacao.md)
