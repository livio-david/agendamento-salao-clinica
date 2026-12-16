# Spec: SLICE-04 — Agenda Semanal e Lembrete de WhatsApp

**Status:** review  
**Depends on:** [ADR-0001](../decisions/adr/0001-technology-stack.md), [ADR-0002](../decisions/adr/0002-exclusao-logica-cadastros.md), [03-agendamentos.md](./03-agendamentos.md)

### Objective

Oferecer ao dono do estabelecimento uma visão semanal da agenda, com agendamentos organizados por dia e
profissional, resumo de volume e receita prevista, navegação para a agenda diária e geração de link de lembrete
para WhatsApp a partir de cada agendamento ativo. A entrega inclui o endpoint de consulta por período, os
componentes de semana e o botão de WhatsApp também na agenda diária.

### Scope

In scope:
- Endpoint `GET /api/agendamentos/periodo?inicio=AAAA-MM-DD&fim=AAAA-MM-DD&profissionalId={id}` com filtro de
  profissional opcional.
- Resposta do agendamento com telefone do cliente para permitir a geração do lembrete na agenda diária e semanal.
- Tela `Semana` na navegação, com grade de segunda a domingo, navegação entre semanas, filtro por profissional
  (incluindo `Todos`), resumo de agendamentos ativos e receita prevista.
- Abertura da tela `Agenda` ao clicar em um dia da semana, levando a data clicada e o profissional filtrado quando
  houver um selecionado.
- Botão `WhatsApp` para agendamentos `AGENDADO` nas telas `Semana` e `Agenda`, abrindo nova aba com link `wa.me`
  e mensagem pronta codificada.
- Normalização do telefone do cliente e indicação visível de telefone inválido para WhatsApp.
- Testes automatizados do endpoint de período e da lógica de mensagem, link e normalização de telefone.

Out of scope (não fazer nesta fatia):
- Envio automático de mensagens ou integração com API paga do WhatsApp.
- Confirmação de leitura, histórico de envios ou modelos editáveis de mensagem.
- Login, autenticação, pagamento ou agendamento público pelo cliente.
- Visualização de slots livres/ocupados ou bloqueios na grade semanal.
- Criação, edição ou cancelamento diretamente na tela `Semana`.
- Alteração de migrations existentes ou criação de nova migration.

### Behaviour / requirements

1. **Endpoint de período:**
   - `GET /api/agendamentos/periodo` recebe `inicio` e `fim` no formato `AAAA-MM-DD` e `profissionalId`
     opcional.
   - Retorna todos os agendamentos cujo `inicio` cai entre o início do dia `inicio` (inclusive) e o início do dia
     seguinte a `fim` (exclusive), ordenados por `inicio` ascendente e depois por `id` ascendente.
   - Inclui agendamentos `CANCELADO` com o status no campo `status`.
   - Quando `profissionalId` é informado, filtra apenas os agendamentos desse profissional; quando ausente,
     retorna os de todos os profissionais.
   - A resposta expõe `id`, `profissionalId`, `profissionalNome`, `servicoId`, `servicoNome`, `clienteId`,
     `clienteNome`, `clienteTelefone`, `inicio`, `fim`, `status`, `duracaoMinutos` e `preco`.
   - O intervalo considera datas inclusivas: `inicio` e `fim` iguais representam um único dia; o máximo permitido
     é de 31 dias inclusivos.
   - `inicio` ou `fim` ausentes, vazios ou fora de `AAAA-MM-DD` respondem `400` com `Dados inválidos.` e
     `erros.inicio` ou `erros.fim`.
   - `inicio` posterior a `fim` responde `400` com `erros.fim` e
     `A data de fim deve ser igual ou posterior à data de início.`.
   - Período com mais de 31 dias inclusivos responde `400` com `erros.fim` e
     `O período máximo é de 31 dias.`.
   - `profissionalId` não numérico responde `400` com `erros.profissionalId` e
     `Informe um profissional válido.`.
   - `profissionalId` inexistente ou inativo responde `404` com `Profissional não encontrado.`.
   - O telefone do cliente é incluído também nas respostas existentes de agendamento para permitir o lembrete na
     tela `Agenda`.

2. **Tela `Semana`:**
   - A navegação principal expõe o item `Semana`.
   - A tela exibe a semana atual de segunda a domingo, com uma coluna por dia e a data visível em cada coluna.
   - Cada coluna lista os agendamentos do dia ordenados por horário, mostrando hora de início, cliente, serviço e
     profissional.
   - Agendamentos `CANCELADO` continuam visíveis, com texto riscado e aparência apagada.
   - Controles permitem ir para a semana anterior, voltar para a semana atual (`Hoje`) e ir para a próxima semana.
   - Filtro de profissional oferece `Todos` e os profissionais ativos; a seleção recarrega os agendamentos do
     período.
   - O resumo no topo exibe o total de agendamentos ativos (`status = AGENDADO`) e a receita prevista como a soma
     de `preco` dos agendamentos `AGENDADO` do período exibido.
   - Clicar no cabeçalho de um dia abre a tela `Agenda` com a data daquele dia; quando o filtro da semana é um
     profissional específico, a `Agenda` abre com esse profissional selecionado.
   - Erros de API exibem a mensagem padrão do frontend sem quebrar a tela; backend indisponível exibe
     `Não foi possível conectar à API.`.

3. **Lembrete de WhatsApp:**
   - Todo agendamento `AGENDADO` nas telas `Semana` e `Agenda` exibe um botão `WhatsApp`; agendamentos
     `CANCELADO` não exibem o botão.
   - O botão abre uma nova aba com `https://wa.me/{telefoneNormalizado}?text={mensagemCodificada}`.
   - A mensagem usa exatamente o modelo:
     `Olá, {cliente}! Passando para lembrar do seu horário de {servico} com {profissional} no dia {dd/MM} às {HH:mm}. Qualquer imprevisto, me avise por aqui. Até lá!`
   - `{dd/MM}` e `{HH:mm}` são extraídos de `inicio` no formato `AAAA-MM-DDTHH:mm`.
   - Normalização do telefone: remove todos os caracteres não numéricos; com 10 ou 11 dígitos, prefixa `55`; com
     12 ou 13 dígitos e já iniciando em `55`, usa como está; nos demais casos, considera inválido.
   - Para telefone inválido, o botão fica desabilitado e um aviso visível informa
     `Telefone inválido para WhatsApp`.

### Contracts

| Método | Caminho | Sucesso | Corpo de sucesso |
|---|---|---|---|
| GET | `/api/agendamentos/periodo?inicio=2099-12-21&fim=2099-12-27` | 200 | `AgendamentoResponse[]` |
| GET | `/api/agendamentos/periodo?inicio=2099-12-21&fim=2099-12-27&profissionalId=1` | 200 | `AgendamentoResponse[]` |

`AgendamentoResponse`:

```json
{
  "id": 1,
  "profissionalId": 1,
  "profissionalNome": "Ana Souza",
  "servicoId": 1,
  "servicoNome": "Corte feminino",
  "clienteId": 1,
  "clienteNome": "Maria Lima",
  "clienteTelefone": "(11) 98888-1111",
  "inicio": "2099-12-21T09:00",
  "fim": "2099-12-21T10:00",
  "status": "AGENDADO",
  "duracaoMinutos": 60,
  "preco": 120.00
}
```

Mensagens de validação do período:
- `inicio` ausente ou vazio: `Informe a data de início.`
- `fim` ausente ou vazio: `Informe a data de fim.`
- `inicio` ou `fim` fora de `AAAA-MM-DD`: `Informe a data no formato AAAA-MM-DD.`
- `inicio` posterior a `fim`: `A data de fim deve ser igual ou posterior à data de início.`
- mais de 31 dias inclusivos: `O período máximo é de 31 dias.`
- `profissionalId` não numérico: `Informe um profissional válido.`
- profissional inexistente ou inativo: `Profissional não encontrado.`

### Edge cases & failure behaviour

- `inicio` e `fim` iguais → consulta apenas aquele dia.
- Período de 31 dias inclusivos → aceito; 32 dias inclusivos → `400` com `erros.fim`.
- `inicio` posterior a `fim` → `400` com `erros.fim`; nenhum agendamento é consultado.
- `inicio`, `fim` ou `profissionalId` ausentes, vazios ou em formato inválido → `400` com erros por campo.
- `profissionalId` inexistente ou inativo → `404` com `Profissional não encontrado.`.
- Agendamentos fora do intervalo ou com início em outro dia do período não aparecem.
- Agendamentos `CANCELADO` aparecem na listagem e no card, mas não entram no total ativo nem na receita prevista.
- Semana sem agendamentos → colunas permanecem visíveis e cada dia vazio exibe indicação de nenhum agendamento;
  resumo mostra zero e `R$ 0,00`.
- Cliente com telefone inválido ou ausente → botão `WhatsApp` desabilitado com aviso visível, sem gerar link.
- Backend indisponível na tela `Semana` → faixa de erro `Não foi possível conectar à API.`.
- Serviço, cliente ou profissional inativado após o agendamento → o registro continua na semana com os nomes e o
  telefone atuais consultados por id.
- Clique em dia com filtro `Todos` → abre `Agenda` na data clicada com o comportamento padrão de seleção de
  profissional.

### Acceptance criteria

- AC-1: `GET /api/agendamentos/periodo` retorna apenas agendamentos com `inicio` no intervalo inclusivo pedido,
  incluindo os campos `clienteTelefone`, nomes, snapshot e status.
- AC-2: `GET /api/agendamentos/periodo` retorna os agendamentos ordenados por `inicio` ascendente.
- AC-3: `GET /api/agendamentos/periodo` com `profissionalId` retorna apenas os agendamentos do profissional
  informado; sem o parâmetro retorna todos.
- AC-4: `GET /api/agendamentos/periodo` inclui agendamentos `CANCELADO` com `status = CANCELADO`.
- AC-5: `GET /api/agendamentos/periodo` com `inicio` posterior a `fim` retorna `400` com
  `erros.fim = A data de fim deve ser igual ou posterior à data de início.`.
- AC-6: `GET /api/agendamentos/periodo` com mais de 31 dias inclusivos retorna `400` com
  `erros.fim = O período máximo é de 31 dias.`; 31 dias inclusivos retornam `200`.
- AC-7: `GET /api/agendamentos/periodo` com profissional inexistente retorna `404` com
  `Profissional não encontrado.`.
- AC-8: `GET /api/agendamentos/periodo` com parâmetros ausentes ou inválidos retorna `400` com erros por campo e
  mensagens em português.
- AC-9: A navegação exibe `Semana`; a tela mostra a grade de segunda a domingo com data por dia, cards com hora,
  cliente, serviço e profissional, cancelados riscados e resumo de ativos e receita prevista dos `AGENDADO`.
- AC-10: `normalizarTelefoneWhatsApp` retorna `55` + dígitos para 10/11 dígitos, mantém 12/13 dígitos iniciados em
  `55` e retorna inválido para os demais formatos.
- AC-11: `montarMensagemWhatsApp` produz exatamente o modelo solicitado com data `dd/MM` e hora `HH:mm`.
- AC-12: `montarLinkWhatsApp` retorna `https://wa.me/{numero}?text={mensagemCodificada}` para telefone válido e
  `null` para telefone inválido.
- AC-13: Agendamentos `AGENDADO` em `Semana` e `Agenda` exibem botão `WhatsApp` que abre nova aba com o link
  gerado; telefone inválido desabilita o botão e mostra `Telefone inválido para WhatsApp`.
- AC-14: Clicar em um dia da `Semana` abre a `Agenda` com a data clicada e o profissional filtrado quando houver um
  selecionado.
- AC-15: `mvn.cmd test -f backend/pom.xml`, `npm.cmd test --prefix frontend` e
  `npm.cmd run build --prefix frontend` passam sem erros.

### Verification commands

```bash
# 1. Testes automatizados do backend
mvn.cmd test -f backend/pom.xml

# 2. Testes da lógica de WhatsApp no frontend
npm.cmd test --prefix frontend

# 3. Build de produção do frontend
npm.cmd run build --prefix frontend
```

### Files to touch

- `docs/specs/04-agenda-semana-whatsapp.md` — esta especificação.
- `backend/src/main/java/com/salaoclinica/agendamento/agendamento/AgendamentoResponse.java` — incluir `clienteTelefone`.
- `backend/src/main/java/com/salaoclinica/agendamento/agendamento/AgendamentoRepository.java` — consultas por período com e sem profissional.
- `backend/src/main/java/com/salaoclinica/agendamento/agendamento/PeriodoAgendamento.java` — validação e interpretação do período e do filtro de profissional.
- `backend/src/main/java/com/salaoclinica/agendamento/agendamento/AgendamentoService.java` — consulta do período e montagem da resposta com telefone.
- `backend/src/main/java/com/salaoclinica/agendamento/agendamento/AgendamentoController.java` — endpoint `GET /periodo`.
- `backend/src/test/java/com/salaoclinica/agendamento/agendamento/AgendamentosPeriodoApiTest.java` — testes do endpoint de período.
- `backend/src/test/java/com/salaoclinica/agendamento/agendamento/AgendamentosApiTest.java` — verificação de `clienteTelefone` na resposta existente.
- `frontend/src/api/agendamentos.ts` — tipo com telefone e chamada de período.
- `frontend/src/shared/whatsapp.ts` — normalização, mensagem e link de WhatsApp.
- `frontend/src/shared/dataHora.ts` — helpers de semana, dia e formatação de data.
- `frontend/src/components/WhatsAppButton.tsx` — botão e aviso de telefone inválido.
- `frontend/src/components/AgendaTable.tsx` — ação de WhatsApp na agenda diária.
- `frontend/src/components/SemanaGrade.tsx` — grade semanal de dias e cards.
- `frontend/src/pages/SemanaPage.tsx` — tela semanal, filtros, navegação e resumo.
- `frontend/src/pages/AgendaPage.tsx` — contexto inicial de data/profissional.
- `frontend/src/App.tsx` — item `Semana` e abertura da `Agenda` a partir da semana.
- `frontend/src/main.tsx` — importação dos estilos da agenda semanal.
- `frontend/src/styles/cadastros.css` — ajuste de ações e links com aparência de botão.
- `frontend/src/styles/semana.css` — estilos da grade semanal, resumo, cancelados e WhatsApp.
- `frontend/tests/whatsapp.test.ts` — testes da lógica de telefone, mensagem e link.
- `frontend/package.json` — script de testes com o runner nativo do Node.
- `docs/backlog/BACKLOG.md` — status e link da story SLICE-04.
- `GLOSSARY.md` — termos de agenda semanal e lembrete de WhatsApp.
