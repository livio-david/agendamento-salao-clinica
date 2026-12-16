# Spec: SLICE-09 — Dados de demonstração

**Status:** review  
**Depends on:** [ADR-0001](../decisions/adr/0001-technology-stack.md), [ADR-0002](../decisions/adr/0002-exclusao-logica-cadastros.md), [00-scaffold.md](./00-scaffold.md), [01-cadastros-base.md](./01-cadastros-base.md), [02-expediente-bloqueios.md](./02-expediente-bloqueios.md), [03-agendamentos.md](./03-agendamentos.md), [04-agenda-semana-whatsapp.md](./04-agenda-semana-whatsapp.md)

### Objective

Permitir que um salão, barbearia ou clínica fictício seja apresentado com dados completos e uma agenda viva,
ativando `DEMO_SEED=true`. O seed cria profissionais, serviços, clientes, expediente, um bloqueio e
agendamentos relativos ao dia atual, sempre pelos serviços de domínio, de forma idempotente e sem tocar em
dados reais. Desligado por padrão, o seed não altera nada.

### Scope

In scope:
- Configuração `DEMO_SEED`, padrão `false`, ligada a `app.demo.seed-enabled`.
- Migration Flyway `V5__demo_seed.sql` com a tabela de registro `demo_seed_registro`, sem alterar `V1` a `V4`.
- Serviço e runner de seed em `backend/src/main/java/com/salaoclinica/agendamento/demo/`, executados apenas
  na inicialização quando `app.demo.seed-enabled=true`.
- Relógio injetável (`Clock`) no fuso `America/Sao_Paulo` para cálculo relativo ao dia atual e testes
  determinísticos, preservando o comportamento padrão das regras existentes.
- Catálogo fictício: 3 profissionais, 6 serviços, 8 clientes, expediente de segunda a sábado em dois turnos,
  1 bloqueio futuro e agendamentos na semana atual e na próxima, incluindo 1 `CANCELADO`.
- Reexecução idempotente: registros-base são reaproveitados; bloqueio e agendamentos demo são atualizados para
  a data corrente sem duplicar; nenhum registro real é apagado ou alterado.
- Recusa explícita do seed quando já existem dados não demonstrativos no banco.
- Testes automatizados do seed desligado, ligado, idempotência, ausência de conflitos e proteção de dados reais.
- Documentação em `.env.example`, `README.md`, `GLOSSARY.md` e backlog.

Out of scope (não fazer nesta fatia):
- Alterar telas, componentes visuais, identidade visual, endpoints, contratos de API ou respostas existentes.
- Adicionar etiqueta visual de modo demonstração na SPA.
- Alterar regras de cadastro, expediente, bloqueio ou agendamento existentes.
- Alterar `V1__init.sql`, `V2__cadastros_base.sql`, `V3__expediente_bloqueios.sql` ou `V4__agendamentos.sql`.
- Apagar, alterar ou migrar dados reais; executar seed em banco com dados reais.
- Gerar dados em produção com `DEMO_SEED` ausente ou `false`.
- Reset manual via endpoint, CLI ou botão; feriados, exceções de expediente ou recorrência além de dia da semana.
- Envio de mensagens, pagamentos, autenticação ou agendamento público.

### Behaviour / requirements

1. **Ativação e desligamento:**
   - `backend/src/main/resources/application.yml` define `app.demo.seed-enabled: ${DEMO_SEED:false}`.
   - `DemoSeedRunner` implementa `ApplicationRunner` e só é criado com
     `@ConditionalOnProperty(name = "app.demo.seed-enabled", havingValue = "true")`.
   - Com a propriedade ausente ou `false`, o runner não existe, o serviço não é chamado e nenhum registro demo
     é criado.
   - `application-test.yml` fixa `app.demo.seed-enabled: false`; testes ligam a propriedade explicitamente.

2. **Registro e proteção de dados reais:**
   - `V5__demo_seed.sql` cria `demo_seed_registro` com `id`, `tipo`, `chave`, `registro_id` e
     `atualizado_em`, com unicidade em `(tipo, chave)` e `(tipo, registro_id)`.
   - Todo registro criado pelo seed é associado a uma linha de `demo_seed_registro` com `tipo` igual a
     `PROFISSIONAL`, `SERVICO`, `CLIENTE`, `HORARIO`, `BLOQUEIO` ou `AGENDAMENTO`.
   - Antes de qualquer escrita, o seed compara os ids existentes em profissionais, serviços, clientes, horários,
     bloqueios e agendamentos com os ids registrados para o respectivo tipo. Se encontrar qualquer id não
     registrado, lança `IllegalStateException`, faz rollback e não altera nada.
   - A ausência de linhas na tabela de registro em banco vazio permite o seed; um banco com qualquer registro
     real não é tocado.

3. **Catálogo fictício e base:**
   - O catálogo fica em `DemoSeedCatalogo` e usa nomes claramente fictícios prefixados com `Demo`, telefones
     fictícios no padrão `(11) 90000-0xxx` e e-mails em domínio `.invalid`.
   - São criados 3 profissionais (`Demo Ana Silva` — Cabeleireira, `Demo Bruno Costa` — Barbeiro,
     `Demo Carla Mendes` — Esteticista) por `ProfissionalService.criar`.
   - São criados 6 serviços por `ServicoService.criar`, com duração e preço variados: corte (45 min, 70.00),
     escova (40 min, 55.00), coloração (120 min, 220.00), barba (30 min, 45.00), manicure (50 min, 65.00) e
     limpeza de pele (60 min, 140.00).
   - São criados 8 clientes por `ClienteService.criar`, com nome `Demo Cliente ...`, telefone válido para
     WhatsApp e e-mail fictício.
   - Para cada profissional são criados 12 turnos por `HorarioTrabalhoService.criar`: segunda a sábado
     (`diaSemana` 1 a 6), nos turnos `08:00`–`12:00` e `13:00`–`18:00`, totalizando 36 horários.
   - Registros-base existentes no registro são reaproveitados por `(tipo, chave)`; só são criados os ausentes.

4. **Bloqueio e agendamentos fictícios:**
   - É criado 1 bloqueio futuro por `BloqueioService.criar` no sábado da próxima semana, das `08:00` às
     `12:00`, para um profissional cujo slot da manhã seria usado naquele dia, com motivo
     `Demo: curso de atualização`.
   - Os agendamentos são criados por `AgendamentoService.criar`, portanto respeitam início futuro, expediente,
     bloqueio e ausência de sobreposição.
   - O seed percorre as datas de hoje até o sábado da próxima semana, pula domingos e tenta os horários `09:00`
     e `14:00`; cada horário só é criado se for estritamente posterior ao instante atual e não se sobrepuser ao
     bloqueio demo.
   - Profissionais, serviços e clientes são escolhidos por rotação determinística a partir do catálogo, gerando
     agendamentos na semana atual quando ainda houver dia útil futuro e sempre na próxima semana.
   - Os horários não usados permanecem livres, pois o seed ocupa no máximo dois horários por dia.
   - O primeiro agendamento criado é cancelado por `AgendamentoService.cancelar`, permanecendo visível na grade
     com status `CANCELADO`.

5. **Idempotência e atualização relativa ao dia atual:**
   - Cada execução com a propriedade ligada:
     - remove fisicamente apenas bloqueios e agendamentos cujo id esteja registrado nos tipos `BLOQUEIO` e
       `AGENDAMENTO`;
     - remove esses registros de `demo_seed_registro`;
     - reaproveita a base demo existente;
     - recria bloqueio e agendamentos relativos ao dia atual e às datas atuais;
     - atualiza os ids correspondentes em `demo_seed_registro`.
   - Execuções repetidas mantêm as quantidades de profissionais, serviços, clientes, horários, bloqueios,
     agendamentos e linhas de registro; não duplicam registros.
   - Se o seed for executado em um domingo ou depois do último horário útil de sábado, a semana atual pode não
     receber agendamentos futuros; a próxima semana é sempre preenchida e nenhum agendamento passado é criado.

6. **Relógio e preservação de regras:**
   - `ClockConfig` expõe um bean `Clock` no fuso `America/Sao_Paulo`.
   - `AgendamentoService`, `BloqueioService` e `DemoSeedService` recebem o `Clock`; as regras existentes passam
     a usar `LocalDateTime.now(clock)`/`LocalDate.now(clock)`, mantendo o mesmo comportamento padrão.
   - Nenhuma validação de negócio é contornada: cadastros, expediente, bloqueio e agendamentos são criados
     pelos serviços existentes.

### Contracts

Não há mudança de contrato de API. Contratos internos e de configuração:

- Variável de ambiente `DEMO_SEED` com padrão `false`, resolvida para `app.demo.seed-enabled`.
- Tabela `demo_seed_registro`:

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | `BIGINT GENERATED BY DEFAULT AS IDENTITY` | chave primária |
| `tipo` | `VARCHAR(30) NOT NULL` | `PROFISSIONAL`, `SERVICO`, `CLIENTE`, `HORARIO`, `BLOQUEIO`, `AGENDAMENTO` |
| `chave` | `VARCHAR(80) NOT NULL` | identificador estável do item no catálogo |
| `registro_id` | `BIGINT NOT NULL` | id do registro criado no domínio |
| `atualizado_em` | `TIMESTAMP WITH TIME ZONE NOT NULL` | `CURRENT_TIMESTAMP` |

- `UNIQUE (tipo, chave)` e `UNIQUE (tipo, registro_id)`.

### Edge cases & failure behaviour

- `DEMO_SEED` ausente, vazio ou `false` → nenhum seed, nenhum registro criado.
- Banco vazio com `DEMO_SEED=true` → cria a base e a agenda demo relativa ao relógio.
- Banco com qualquer registro não mapeado em `demo_seed_registro` → `IllegalStateException` com mensagem
  indicando dados não demonstrativos; transação revertida; dados reais intactos.
- Execução repetida no mesmo dia ou em outro dia → sem duplicação; agendamentos e bloqueio demo são renovados
  para a nova data; registros reais não são tocados.
- Agendamento candidato com início igual ou anterior ao instante atual → ignorado.
- Agendamento candidato sobreposto ao bloqueio demo → ignorado; os demais horários continuam.
- Execução em domingo ou após o fim do expediente de sábado → semana atual pode ficar sem agendamentos; próxima
  semana é preenchida; nenhum agendamento passado é forçado.
- Falha durante a criação (validação, banco) → `@Transactional` faz rollback de toda a execução.
- Seed desligado em banco com dados reais → nenhuma verificação de dados reais é executada e nada é alterado.

### Acceptance criteria

- AC-1: com `app.demo.seed-enabled=false`, o contexto não contém `DemoSeedRunner` e
  `profissionais`, `servicos`, `clientes`, `horarios_trabalho`, `bloqueios`, `agendamentos` e
  `demo_seed_registro` permanecem vazios; `DemoSeedDesligadoTest.desligadoNaoCriaDadosDemo` passa.
- AC-2: com `app.demo.seed-enabled=true` e relógio fixo em uma quarta-feira ao meio-dia, o seed cria 3
  profissionais, 6 serviços, 8 clientes, 36 horários, 1 bloqueio e agendamentos com pelo menos um `AGENDADO`
  na semana atual, pelo menos um na próxima semana e exatamente um `CANCELADO`, todos com nomes demo;
  `DemoSeedLigadoTest.ligadoCriaDadosDemoComSemanaAtualEProxima` passa.
- AC-3: nenhum agendamento demo se sobrepõe a outro do mesmo profissional nem ao bloqueio demo;
  `DemoSeedLigadoTest.agendamentosDemoNaoConflitamEntreSiNemComBloqueio` passa.
- AC-4: chamar `DemoSeedService.executar()` novamente mantém as contagens de profissionais, serviços,
  clientes, horários, bloqueios, agendamentos e registros de controle; `DemoSeedLigadoTest.segundaExecucaoNaoDuplicaRegistros`
  passa.
- AC-5: com um profissional real presente, `DemoSeedService.executar()` lança `IllegalStateException` sem criar
  dados demo e mantém o profissional real; `DemoSeedLigadoTest.recusaSeedQuandoExistemDadosReais` passa.
- AC-6: a suíte existente do backend continua verde, `mvn.cmd -f backend/pom.xml test`,
  `npm.cmd test --prefix frontend` e `npm.cmd run build --prefix frontend` passam; `.env.example`, `README.md`,
  `GLOSSARY.md` e `docs/backlog/BACKLOG.md` documentam `DEMO_SEED` e o seed.

### Verification commands

```bash
# 1. Testes do backend, incluindo os testes do seed demo
mvn.cmd -f backend/pom.xml test

# 2. Testes do frontend (regressão)
npm.cmd test --prefix frontend

# 3. Build de produção do frontend (regressão)
npm.cmd run build --prefix frontend
```

### Files to touch

- `docs/specs/07-dados-demonstracao.md` — esta especificação.
- `docs/backlog/BACKLOG.md` — linha da fatia de dados de demonstração com status `review`.
- `.env.example` — variável `DEMO_SEED=false` documentada.
- `README.md` — variável e seção de uso do modo demonstração.
- `GLOSSARY.md` — termo de dados de demonstração.
- `backend/src/main/resources/application.yml` — propriedade `app.demo.seed-enabled`.
- `backend/src/test/resources/application-test.yml` — propriedade desligada no perfil de teste.
- `backend/src/main/resources/db/migration/V5__demo_seed.sql` — tabela de registro do seed.
- `backend/src/main/java/com/salaoclinica/agendamento/config/ClockConfig.java` — bean `Clock` do fuso de negócio.
- `backend/src/main/java/com/salaoclinica/agendamento/agendamento/AgendamentoService.java` — usa `Clock` injetado.
- `backend/src/main/java/com/salaoclinica/agendamento/bloqueio/BloqueioService.java` — usa `Clock` injetado.
- `backend/src/main/java/com/salaoclinica/agendamento/demo/DemoSeedCatalogo.java` — catálogo de profissionais,
  serviços, clientes e turnos demo.
- `backend/src/main/java/com/salaoclinica/agendamento/demo/DemoSeedRegistroRepository.java` — acesso à tabela de
  registro do seed.
- `backend/src/main/java/com/salaoclinica/agendamento/demo/DemoSeedService.java` — orquestração idempotente do seed.
- `backend/src/main/java/com/salaoclinica/agendamento/demo/DemoSeedAgendaService.java` — criação de bloqueio e
  agendamentos demo relativos ao dia atual.
- `backend/src/main/java/com/salaoclinica/agendamento/demo/DemoSeedRunner.java` — execução condicional na
  inicialização.
- `backend/src/test/java/com/salaoclinica/agendamento/demo/DemoSeedDesligadoTest.java` — teste do seed desligado.
- `backend/src/test/java/com/salaoclinica/agendamento/demo/DemoSeedLigadoTest.java` — testes do seed ligado,
  conflitos, idempotência e proteção de dados reais.
