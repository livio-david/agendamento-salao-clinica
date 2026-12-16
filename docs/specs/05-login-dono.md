# Spec: SLICE-07 — Login do Dono e Proteção da API

**Status:** review  
**Depends on:** [ADR-0001](../decisions/adr/0001-technology-stack.md), [00-scaffold.md](./00-scaffold.md), [01-cadastros-base.md](./01-cadastros-base.md), [02-expediente-bloqueios.md](./02-expediente-bloqueios.md), [03-agendamentos.md](./03-agendamentos.md), [04-agenda-semana-whatsapp.md](./04-agenda-semana-whatsapp.md)

### Objective

Proteger a API do sistema com autenticação de um único usuário dono do estabelecimento. O dono entra
com e-mail e senha configurados por ambiente, recebe uma sessão em cookie HttpOnly, pode consultar a
sessão atual, sair e é redirecionado para o login quando a sessão expira. Tentativas repetidas de login
são limitadas para reduzir força bruta.

### Scope

In scope:
- Login único do dono via `POST /api/auth/login`, sessão no servidor, logout, consulta da sessão atual e
  endpoint para obtenção do token CSRF.
- Credenciais lidas de `OWNER_EMAIL` e `OWNER_PASSWORD`; senha convertida para hash BCrypt na
  inicialização e nunca armazenada ou registrada em texto puro.
- Validação de configuração na inicialização: ausência de credenciais ou senha com menos de 10 caracteres
  encerra a subida da aplicação com mensagem clara.
- Sessão em cookie HttpOnly, SameSite=Lax, Secure configurável por ambiente e expiração de 8 horas por
  inatividade.
- Proteção CSRF por cookie/header compatível com a SPA via proxy do Vite.
- Proteção de todos os endpoints `/api/**`, exceto login, token CSRF, status e preflight CORS.
- Rate limit de login: cinco falhas seguidas para o mesmo e-mail e IP bloqueiam novas tentativas por 15
  minutos com resposta `429` genérica; login bem-sucedido zera o contador.
- Respostas de erro de autenticação/autorização em JSON no padrão `ErroResponse`.
- Tela de login, verificação de sessão ao carregar, tratamento central de `401`, retorno à tela
  anteriormente aberta após login e botão `Sair` no frontend.

Out of scope (não fazer nesta fatia):
- Cadastro público, múltiplos usuários, perfis/permissões, recuperação ou troca de senha, login social,
  MFA ou "lembrar de mim".
- Persistência de usuários ou sessões no banco; não criar ou alterar migrations.
- Dados de demonstração, seed de dados ou documentação final de entrega.
- JWT, token em `localStorage` ou autenticação entre múltiplos serviços.
- Rate limit distribuído, Redis ou bloqueio por conta entre múltiplas instâncias.
- Envio de e-mails, CAPTCHA ou auditoria persistida de tentativas de login.

### Behaviour / requirements

1. **Configuração do dono:**
   - O backend lê `OWNER_EMAIL` e `OWNER_PASSWORD` do ambiente.
   - `OWNER_EMAIL` ausente ou vazio, `OWNER_PASSWORD` ausente ou vazio, ou senha com menos de 10
     caracteres impedem a inicialização com `IllegalStateException` contendo mensagem em português.
   - A senha é codificada com BCrypt na inicialização; apenas o hash é mantido em memória.
   - A senha em texto puro não é armazenada, retornada em respostas nem escrita em logs.

2. **Sessão e cookie:**
   - `server.servlet.session.timeout` é `8h`.
   - O cookie de sessão é `HttpOnly`, `SameSite=Lax` e `Secure` quando `SESSION_COOKIE_SECURE=true`.
   - O cookie de sessão não é acessível por JavaScript e nenhum token é salvo no `localStorage`.
   - Em login bem-sucedido, a sessão existente tem seu identificador renovado antes de autenticar o
     contexto.

3. **CSRF:**
   - Com `app.security.csrf-enabled=true` (padrão), requisições mutantes em `/api/**` exigem token CSRF
     válido.
   - O token é exposto em cookie `XSRF-TOKEN` (legível pelo frontend) e deve ser enviado no header
     `X-XSRF-TOKEN`.
   - `GET /api/auth/csrf` é público e retorna `{"token":"..."}` para permitir que a SPA obtenha o cookie
     antes do login.
   - No perfil `test`, `app.security.csrf-enabled=false` evita que os testes existentes de API precisem
     montar o token em cada chamada; o comportamento habilitado é coberto por teste dedicado.

4. **Endpoints de autenticação:**
   - `POST /api/auth/login` recebe `{ "email": "...", "senha": "..." }`.
   - Credenciais corretas retornam `200` com `{ "email": "..." }`, criam a sessão autenticada e renovam o
     id da sessão.
   - Credenciais incorretas, e-mail inexistente ou senha errada retornam o mesmo `401` com
     `{"mensagem":"Email ou senha inválidos."}`.
   - `GET /api/auth/eu` exige sessão e retorna `200` com `{ "email": "..." }`.
   - `POST /api/auth/logout` exige sessão, invalida a sessão e retorna `204` sem corpo.
   - `GET /api/auth/csrf` é público e retorna `200` com o token CSRF.
   - `GET /api/status` permanece público.
   - Qualquer outro endpoint `/api/**` exige sessão; sem sessão retorna `401` com
     `{"mensagem":"Autenticação necessária."}` e `Content-Type` JSON.
   - Requisições sem sessão não são redirecionadas para página HTML de login.

5. **Rate limit de login:**
   - Falhas consecutivas são contadas por e-mail normalizado (trim + minúsculas) combinado com o IP
     remoto da requisição.
   - As cinco primeiras falhas retornam `401`; a partir da sexta tentativa dentro de 15 minutos a
     resposta é `429` com `{"mensagem":"Muitas tentativas de login. Tente novamente mais tarde."}`, mesmo
     que a senha esteja correta.
   - Um login bem-sucedido antes do bloqueio zera o contador daquela combinação e-mail + IP.
   - Após 15 minutos o contador expira e novas tentativas são permitidas.
   - A mensagem e o status de bloqueio não revelam se o e-mail pertence ao dono.
   - Cada falha é registrada em log com e-mail e IP; ativação e tentativas durante o bloqueio também são
     registradas. A senha nunca aparece em log.
   - O estado é mantido em memória; a limitação de instância única fica documentada no README.

6. **Frontend:**
   - Ao carregar, o frontend consulta `GET /api/auth/eu`; enquanto verifica exibe estado de carregamento.
   - Sem sessão, exibe a tela de login com campos de e-mail e senha e botão `Entrar`.
   - Credenciais inválidas exibem a mensagem genérica retornada pela API; erro de rede exibe a mensagem
     padrão do frontend.
   - Após login bem-sucedido, a tela anteriormente selecionada é preservada e exibida.
   - Requisições mutantes enviam o header `X-XSRF-TOKEN` obtido do cookie ou de `GET /api/auth/csrf`.
   - Qualquer `401` em rota autenticada (exceto login e verificação inicial) leva à tela de login sem
     quebrar a aplicação.
   - A barra superior exibe o e-mail do dono e o botão `Sair`; sair chama `POST /api/auth/logout` e volta
     à tela de login.
   - Falha ao sair por erro diferente de sessão expirada é exibida ao usuário, sem descartar a sessão
     silenciosamente.
   - Os cabeçalhos de segurança padrão do Spring Security permanecem ativos.

### Contracts

| Método | Caminho | Autenticação | Sucesso | Corpo de sucesso |
|---|---|---|---|---|
| GET | `/api/status` | pública | 200 | `StatusResponse` |
| GET | `/api/auth/csrf` | pública | 200 | `{"token":"..."}` |
| POST | `/api/auth/login` | pública | 200 | `{"email":"dono@exemplo.com"}` |
| GET | `/api/auth/eu` | sessão | 200 | `{"email":"dono@exemplo.com"}` |
| POST | `/api/auth/logout` | sessão | 204 | sem corpo |

`POST /api/auth/login`:

```json
{
  "email": "dono@exemplo.com",
  "senha": "senha-com-no-minimo-10-caracteres"
}
```

Erros:
- `401` credenciais inválidas: `{"mensagem":"Email ou senha inválidos."}`
- `429` bloqueado: `{"mensagem":"Muitas tentativas de login. Tente novamente mais tarde."}`
- `401` rota protegida sem sessão: `{"mensagem":"Autenticação necessária."}`
- `403` CSRF ausente/inválido: `{"mensagem":"Acesso negado."}`
- `400` corpo inválido/validação: padrão existente de `ApiExceptionHandler`.

### Edge cases & failure behaviour

- `OWNER_EMAIL` vazio, `OWNER_PASSWORD` vazio ou senha com menos de 10 caracteres → aplicação não inicia
  e a mensagem cita a variável inválida.
- Senha ou e-mail errados → mesmo `401` genérico, sem indicar qual campo falhou.
- E-mail com maiúsculas/espaços nas tentativas → contabilizado na mesma chave normalizada.
- Quinta falha → ainda `401`; sexta tentativa → `429`; login correto durante bloqueio ativo → `429`.
- Login correto antes de atingir cinco falhas → contador zerado; novas falhas recomeçam de zero.
- Bloqueio expirado após 15 minutos → novas tentativas voltam a ser avaliadas normalmente.
- Logout com sessão ativa → `204`, sessão invalidada e próxima chamada protegida retorna `401`.
- Logout sem sessão → `401` JSON.
- Requisição mutante sem CSRF em produção → `403` JSON; com token de `/api/auth/csrf` no cookie e header
  `X-XSRF-TOKEN` → aceita.
- Backend indisponível na verificação inicial → tela de login; tentativa de login exibe mensagem padrão de
  conexão.
- Backend indisponível ao clicar `Sair` → mensagem de erro visível e sessão não é descartada localmente.
- Erro `401` em qualquer tela autenticada → volta ao login preservando a última visualização para depois
  do próximo login.

### Acceptance criteria

- AC-1: `GET /api/status` retorna `200` sem sessão e com cabeçalho `X-Content-Type-Options: nosniff`;
  `GET /api/auth/csrf` retorna `200` com token não vazio sem sessão.
- AC-2: `GET /api/profissionais` sem sessão retorna `401` JSON com
  `mensagem = Autenticação necessária.`.
- AC-3: `POST /api/auth/login` com credenciais do perfil de teste retorna `200` com o e-mail do dono e a
  sessão criada permite acessar `GET /api/profissionais` com `200`.
- AC-4: `POST /api/auth/login` com senha errada e com e-mail inexistente retornam o mesmo corpo `401`
  `{"mensagem":"Email ou senha inválidos."}`.
- AC-5: `POST /api/auth/login` após cinco falhas seguidas retorna `429` com
  `Muitas tentativas de login. Tente novamente mais tarde.`; esse bloqueio também vale para a senha
  correta e expira após 15 minutos.
- AC-6: login correto antes de cinco falhas zera o contador, de modo que novas falhas não ativam o
  bloqueio na quinta tentativa acumulada.
- AC-7: respostas de bloqueio para um e-mail existente e para um e-mail inexistente são idênticas.
- AC-8: `POST /api/auth/logout` com sessão retorna `204`, invalida a sessão e uma chamada protegida sem
  sessão passa a retornar `401`.
- AC-9: com CSRF habilitado, `POST /api/auth/login` sem token retorna `403` JSON; com cookie `XSRF-TOKEN`
  e header `X-XSRF-TOKEN` obtidos de `GET /api/auth/csrf` retorna `200`.
- AC-10: `OwnerAccount.criar` rejeita e-mail/senha ausentes, em branco e senha com menos de 10 caracteres,
  com mensagem citando a variável; aceita senha válida gerando hash BCrypt diferente da senha pura e
  compatível com a senha original.
- AC-11: o frontend consulta `/api/auth/eu` ao carregar, mostra a tela de login sem sessão, envia CSRF nas
  requisições mutantes, trata `401` globalmente, retorna à visualização anterior após login e oferece
  `Sair`.
- AC-12: `mvn.cmd test -f backend/pom.xml`, `npm.cmd test --prefix frontend` e
  `npm.cmd run build --prefix frontend` passam sem erros.

### Verification commands

```bash
# 1. Testes automatizados do backend
mvn.cmd test -f backend/pom.xml

# 2. Testes automatizados do frontend
npm.cmd test --prefix frontend

# 3. Build de produção do frontend
npm.cmd run build --prefix frontend
```

### Files to touch

- `docs/specs/05-login-dono.md` — esta especificação.
- `backend/pom.xml` — dependências `spring-boot-starter-security` e `spring-security-test`.
- `backend/src/main/resources/application.yml` — sessão de 8h, cookie HttpOnly/SameSite/Secure e CSRF.
- `backend/src/test/resources/application-test.yml` — credenciais de teste e CSRF desabilitado no perfil de teste.
- `backend/src/main/java/com/salaoclinica/agendamento/autenticacao/OwnerAccount.java` — validação e hash da conta do dono.
- `backend/src/main/java/com/salaoclinica/agendamento/autenticacao/SecurityConfig.java` — filtros, CSRF, sessão, entry point e provider.
- `backend/src/main/java/com/salaoclinica/agendamento/autenticacao/AuthController.java` — login, logout, eu e csrf.
- `backend/src/main/java/com/salaoclinica/agendamento/autenticacao/LoginRequest.java` — payload de login.
- `backend/src/main/java/com/salaoclinica/agendamento/autenticacao/LoginResponse.java` — e-mail autenticado.
- `backend/src/main/java/com/salaoclinica/agendamento/autenticacao/CsrfResponse.java` — token CSRF.
- `backend/src/main/java/com/salaoclinica/agendamento/autenticacao/TentativasLoginService.java` — rate limit em memória e logs.
- `backend/src/test/java/com/salaoclinica/agendamento/autenticacao/AuthApiTest.java` — testes dos endpoints, sessão e rate limit.
- `backend/src/test/java/com/salaoclinica/agendamento/autenticacao/CsrfApiTest.java` — teste do CSRF habilitado.
- `backend/src/test/java/com/salaoclinica/agendamento/autenticacao/OwnerAccountTest.java` — testes da configuração do dono.
- `backend/src/test/java/com/salaoclinica/agendamento/autenticacao/TentativasLoginServiceTest.java` — teste de expiração do bloqueio de 15 minutos.
- `backend/src/test/java/com/salaoclinica/agendamento/CadastroApiTestBase.java` — contexto autenticado para os testes existentes.
- `backend/src/test/java/com/salaoclinica/agendamento/agendamento/AgendamentosConcorrenciaApiTest.java` — contexto autenticado nas requisições concorrentes.
- `backend/src/test/java/com/salaoclinica/agendamento/status/StatusControllerTest.java` — teste unitário do status isolado da segurança.
- `.env.example` — variáveis do dono e cookie Secure sem credenciais reais.
- `README.md` — login, variáveis, sessão, CSRF e limitação de instância única.
- `frontend/src/api/http.ts` — CSRF, cookie e evento central de `401`.
- `frontend/src/api/auth.ts` — funções de login, logout, sessão e token CSRF.
- `frontend/src/pages/LoginPage.tsx` — tela de login.
- `frontend/src/App.tsx` — verificação de sessão, tela de login, `Sair` e tratamento de expiração.
- `frontend/src/main.tsx` — importação dos estilos de autenticação.
- `frontend/src/styles/autenticacao.css` — estilos da tela de login e ações do dono.
- `docs/backlog/BACKLOG.md` — status e link da story de login.
- `GLOSSARY.md` — termos de sessão, login do dono e rate limit.
