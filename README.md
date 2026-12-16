# Agendamento Fácil — Salão & Clínica

Sistema web para salões, barbearias e clínicas gerenciarem profissionais, serviços, clientes e agendamentos sem conflito de horário, com geração de lembrete para WhatsApp.

## Objetivo

Evitar sobreposição de agendamentos por profissional, respeitar expediente e bloqueios da agenda e oferecer uma visão diária e semanal para o dono do estabelecimento. O projeto é construído em fatias incrementais e testáveis, com foco em um código que o desenvolvedor consiga explicar e defender.

## Stack

- **Backend:** Java 21, Spring Boot 3.5.16, Spring Data JPA, Flyway, PostgreSQL.
- **Frontend:** React 19, TypeScript, Vite, CSS organizado (sem framework de UI nesta v1).
- **Banco local:** PostgreSQL 16 via Docker Compose ou instância instalada na máquina.
- **Testes:** JUnit 5, Spring Boot Test, MockMvc, H2 em memória no perfil de teste.

## Estrutura do repositório

```text
backend/       API REST Spring Boot e migrações Flyway
frontend/      SPA React + TypeScript + Vite
docs/          especificações, decisões (ADRs) e backlog
docker-compose.yml  PostgreSQL para desenvolvimento com um comando
.env.example         variáveis de ambiente com valores padrão locais
```

## Como rodar

### Com Docker

Pré-requisitos: Docker Desktop ou Docker Engine com Compose, Java 21 e Node.js.

```bash
# 1. Na raiz: sobe apenas o PostgreSQL
docker compose up -d postgres

# 2. Backend (as variáveis padrão batem com o Compose)
mvn -f backend/pom.xml spring-boot:run

# 3. Em outro terminal: frontend
npm --prefix frontend install
npm --prefix frontend run dev
```

Acesse `http://localhost:5173`. A API fica em `http://localhost:8080`.

### Sem Docker (PostgreSQL instalado localmente)

Pré-requisitos: Java 21, Node.js e PostgreSQL local rodando na porta `5432`.

1. Crie o banco `agendamento_db` (ou use outro nome ajustando as variáveis):

```bash
psql -U postgres -c "CREATE DATABASE agendamento_db;"
```

2. Garanta que usuário, senha e porta do seu PostgreSQL local batem com os padrões do projeto (`postgres` / `postgres` / `5432`). Se forem diferentes, defina as variáveis no terminal.

**PowerShell (Windows):**

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/agendamento_db"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="sua_senha_local"
mvn.cmd -f backend/pom.xml spring-boot:run
```

**Bash (Linux/macOS):**

```bash
export DB_URL="jdbc:postgresql://localhost:5432/agendamento_db"
export DB_USERNAME="postgres"
export DB_PASSWORD="sua_senha_local"
mvn -f backend/pom.xml spring-boot:run
```

3. Em outro terminal, suba o frontend:

```bash
npm --prefix frontend install
npm --prefix frontend run dev
```

> No Windows PowerShell, se o `npm` for bloqueado pela política de execução de scripts, use `npm.cmd`.

### Variáveis de ambiente

Copie `.env.example` para `.env` apenas se quiser customizar valores. Credenciais reais nunca são commitadas; `.env` está no `.gitignore`.

| Variável | Padrão | Uso |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/agendamento_db` | Conexão JDBC do backend |
| `DB_NAME` | `agendamento_db` | Nome do banco no Compose |
| `DB_USERNAME` | `postgres` | Usuário do banco |
| `DB_PASSWORD` | `postgres` | Senha local do banco |
| `SERVER_PORT` | `8080` | Porta da API |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Origens permitidas |
| `APP_TIMEZONE` | `America/Sao_Paulo` | Fuso horário de negócio |
| `OWNER_EMAIL` | `admin@salao.com` | Usado na fatia de autenticação |
| `OWNER_PASSWORD` | `admin123` | Usado na fatia de autenticação |

O Spring Boot **não lê o arquivo `.env` automaticamente**; ele lê variáveis do processo. O `.env` serve para o `docker compose`. No backend local, exporte as variáveis no terminal ou use os valores padrão.

## Verificação

```bash
# Testes automatizados do backend
mvn -f backend/pom.xml test

# Build e checagem de tipos do frontend
npm --prefix frontend run build
```

Endpoint de status:

```http
GET http://localhost:8080/api/status
```

Resposta esperada:

```json
{
  "status": "UP",
  "fusoHorario": "America/Sao_Paulo",
  "versao": "1.0.0"
}
```

## Principais decisões

- **Stack e arquitetura:** registradas em [ADR-0001](docs/decisions/adr/0001-technology-stack.md).
- **Backend em camadas:** controllers finos, regras de negócio em services, repositórios Spring Data JPA e DTOs separados das entidades.
- **Migrações versionadas:** todo schema nasce em `backend/src/main/resources/db/migration/` via Flyway; nenhuma alteração manual é necessária.
- **Configuração por ambiente:** credenciais e portas vêm de variáveis de ambiente com padrões locais compatíveis com o Compose.
- **Testes:** H2 em memória no perfil `test` valida a inicialização e as migrações sem exigir banco externo; a aplicação real usa PostgreSQL.
- **CSS comum:** evita dependência extra de Tailwind na v1 e mantém os estilos fáceis de auditar.
- **Fuso horário:** `America/Sao_Paulo` como padrão de negócio.
- **Escopo da v1:** sem pagamento, multitenancy, app móvel, envio automático por API do WhatsApp ou cadastro público de clientes.

## Fatias do projeto

O plano completo está em [docs/backlog/BACKLOG.md](docs/backlog/BACKLOG.md). Cada fatia possui especificação em `docs/specs/` antes da implementação, com critérios de aceite e comandos de verificação.

## Prints futuros

Espaço reservado para capturas de tela da agenda diária, agenda semanal e geração de lembrete após as fatias correspondentes.

## Documentação

- [Backlog](docs/backlog/BACKLOG.md)
- [ADR-0001 — Stack](docs/decisions/adr/0001-technology-stack.md)
- [ADR-0002 — Exclusão lógica nos cadastros](docs/decisions/adr/0002-exclusao-logica-cadastros.md)
- [Spec da Fatia 0](docs/specs/00-scaffold.md)
- [Spec da Fatia 1 — Cadastros base](docs/specs/01-cadastros-base.md)
- [Spec da Fatia 2 — Expediente e bloqueios](docs/specs/02-expediente-bloqueios.md)
