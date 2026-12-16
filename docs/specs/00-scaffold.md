# Spec: SLICE-00 — Scaffold Backend, Frontend, Banco e Tela Inicial

**Status:** done  
**Depends on:** [ADR-0001](../decisions/adr/0001-technology-stack.md)  

### Objective

Estabelecer a fundação técnica do projeto com arquitetura em camadas limpas no backend (Spring Boot 3 + Java 21 + Flyway + PostgreSQL) e frontend funcional (React + TypeScript + Vite), permitindo execução tanto via Docker Compose quanto localmente com banco PostgreSQL instalado, incluindo verificação automatizada de status do sistema.

### Scope

In scope:
- Configuração do `docker-compose.yml` para orquestração de serviços com PostgreSQL 16.
- Configuração do arquivo de variáveis de ambiente `.env.example` e suporte a variáveis de ambiente no Spring Boot com valores padrão locais.
- Projeto backend Spring Boot 3 em `backend/` com Maven wrapper/pom, dependências essenciais (Web, Data JPA, Validation, PostgreSQL, Flyway, Test).
- Migração inicial Flyway `V1__init.sql` criando tabela de metadados/sistema `configuracao_sistema`.
- Endpoint de monitoramento `GET /api/status` retornando status da aplicação, fuso horário configurado e versao.
- Projeto frontend Vite + React + TypeScript em `frontend/` com layout responsivo limpo em CSS.
- Tela inicial renderizando apresentação do sistema e consultando dinamicamente o status da API.
- Testes automatizados do backend cobrindo inicialização do contexto e resposta do endpoint de status.

Out of scope (não fazer nesta fatia):
- Autenticação e telas de login (movido para Fatia 07).
- Cadastro de entidades de domínio (Profissionais, Serviços, Clientes - Fatia 01).
- Agendamentos e regras de concorrência (Fatia 03).
- Seed de dados fictícios (Fatia 07).

### Behaviour / requirements

1. **Configuração de Banco e Ambiente:**
   - O backend lê as variáveis `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` do ambiente; caso ausentes, adota os valores padrão `jdbc:postgresql://localhost:5432/agendamento_db`, `postgres`, `postgres`.
   - Fuso horário padrão da aplicação configurado para `America/Sao_Paulo`.
2. **Flyway Migration:**
   - Ao iniciar o backend, a migration `V1__init.sql` é executada automaticamente, criando a tabela `configuracao_sistema` com chave primária e campos informativos de sistema.
3. **Endpoint de Verificação:**
   - O endpoint `GET /api/status` responde com status HTTP 200 e payload JSON:
     `{"status":"UP","fusoHorario":"America/Sao_Paulo","versao":"1.0.0"}`.
4. **CORS:**
   - Backend configurado para aceitar requisições originadas do frontend (`http://localhost:5173` ou `${CORS_ALLOWED_ORIGINS}`).
5. **Frontend:**
   - Aplicação SPA exibe a marca **Agenda Viva** ("Seu salão com a agenda sempre viva") e, na tela inicial, o painel do dia com o resumo da agenda e atalhos, usando a identidade visual das specs [06](06-design-system.md) e [08](08-marca-agenda-viva.md).

### Contracts

- `GET /api/status`:
  - Response 200 OK:
    ```json
    {
      "status": "UP",
      "fusoHorario": "America/Sao_Paulo",
      "versao": "1.0.0"
    }
    ```

### Edge cases & failure behaviour

- Backend sem conexão ao PostgreSQL na inicialização → Flyway / Spring falha na inicialização com mensagem explícita no log de conexão recusada.
- Frontend com backend desligado → A tela inicial exibe mensagem de erro visível de que a API está indisponível, mantendo a interface e os atalhos utilizáveis.

### Acceptance criteria

- AC-1: `GET /api/status` no backend em execução retorna código HTTP 200 e corpo contendo `"status":"UP"` e `"fusoHorario":"America/Sao_Paulo"`.
- AC-2: Execução dos testes automatizados no backend (`mvn test` em `backend/`) passa com 100% de sucesso.
- AC-3: Execução do build do frontend (`npm run build` em `frontend/`) compila os tipos TypeScript e empacota os arquivos estáticos sem erros.
- AC-4: `docker-compose.yml` na raiz define serviço PostgreSQL funcional com porta 5432 mapeada e credenciais padrão documentadas.

### Verification commands

```bash
# 1. Testes automatizados do backend
mvn.cmd test -f backend/pom.xml

# 2. Build de produção do frontend
npm.cmd run build --prefix frontend
```

### Files to touch

- `docker-compose.yml` — definição do serviço PostgreSQL e variáveis
- `.env.example` — exemplo documentado de variáveis de ambiente
- `backend/pom.xml` — dependências e plugins Maven do Spring Boot
- `backend/src/main/resources/application.yml` — configuração com env vars e fallbacks locais
- `backend/src/main/resources/db/migration/V1__init.sql` — migração inicial Flyway
- `backend/src/main/java/com/salaoclinica/agendamento/AgendamentoApplication.java` — classe principal Spring Boot
- `backend/src/main/java/com/salaoclinica/agendamento/config/WebConfig.java` — configuração de CORS
- `backend/src/main/java/com/salaoclinica/agendamento/status/StatusController.java` — endpoint de status
- `backend/src/main/java/com/salaoclinica/agendamento/status/StatusResponse.java` — DTO de status
- `backend/src/test/java/com/salaoclinica/agendamento/status/StatusControllerTest.java` — teste do endpoint de status
- `frontend/package.json` — dependências React, TypeScript e Vite
- `frontend/vite.config.ts` — configuração Vite com proxy opcional para /api
- `frontend/src/App.tsx` — tela inicial com status da API
- `frontend/src/api/status.ts` — cliente HTTP tipado para `/api/status`
- `frontend/src/main.tsx` — ponto de entrada React
- `frontend/src/index.css` — estilos organizados e limpos
- `frontend/index.html` — HTML base da aplicação
- `frontend/package.json`, `frontend/tsconfig.json`, `frontend/vite.config.ts` — configuração do Vite/TypeScript
- `backend/src/test/java/com/salaoclinica/agendamento/AgendamentoApplicationTests.java` — teste de inicialização do contexto e Flyway
- `README.md` — instruções de como rodar com e sem Docker
