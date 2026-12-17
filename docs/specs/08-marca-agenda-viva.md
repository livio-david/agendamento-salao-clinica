# Spec: SLICE-10 — Marca Agenda Viva e Profissionalização Visual

**Status:** review  
**Depends on:** [ADR-0001](../decisions/adr/0001-technology-stack.md), [06-design-system.md](./06-design-system.md), [05-login-dono.md](./05-login-dono.md), [04-agenda-semana-whatsapp.md](./04-agenda-semana-whatsapp.md), [03-agendamentos.md](./03-agendamentos.md), [01-cadastros-base.md](./01-cadastros-base.md), [02-expediente-bloqueios.md](./02-expediente-bloqueios.md)

### Objective

Dar identidade própria ao produto com o nome **Agenda Viva** e a tagline **"Seu salão com a agenda sempre
viva"**, aplicando a marca em SVG próprio, login com presença de marca, cards ilustrados para os cadastros,
estados vazios com ilustração no traço da marca e a tela `Início` como painel do dia. A entrega aproveita
apenas dados e endpoints já existentes, sem alterar regra de negócio, API nem banco. A página pública de
apresentação do produto é detalhada na [spec 09](09-tela-apresentacao.md).

### Scope

In scope:
- Marca Agenda Viva com tagline fixa, logo SVG próprio com dois círculos sobrepostos (grafite `#262A24` e
  lima `#84CC16` translúcido) e ponteiros de relógio no encontro dos círculos.
- Componente reutilizável de logo com variantes: completa com nome, somente símbolo, versão clara para fundo
  grafite e versão escura para fundo claro.
- Favicon SVG do símbolo sobre fundo grafite arredondado, título da aba `Agenda Viva` e meta description em
  português.
- Aplicação do nome Agenda Viva na barra lateral, topo do celular, login, rodapé, README, backlog, glossário
  e documentação correlata, sem nome genérico remanescente.
- Login com painel lateral grafite e marca no desktop; no celular, logo centrada acima do formulário.
- Cards de profissional com avatar de iniciais na cor do profissional, nome, especialidade e resumo do
  expediente; cards de serviço e cliente no mesmo padrão, com informação principal grande e secundária
  discreta.
- Estados vazios com ilustração SVG própria no traço da marca e texto que convida à ação, usados nas listas
  de cadastros, no expediente, na `Agenda` e na `Semana`.
- Tela `Início` como painel do dia: saudação, agendamentos de hoje, próximo cliente, receita prevista do dia
  e atalhos para `Agenda`, `Semana` e `Novo agendamento`.
- Microdetalhes visuais consistentes com a [spec 06](./06-design-system.md): linha lima fina sob títulos,
  etiquetas de status discretas, foco visível, contraste WCAG AA, alvos de 44px, `prefers-reduced-motion`,
  sem gradientes, vidro fosco ou cards flutuantes com sombra suave.
- Funções puras testáveis para saudação e resumo do painel do dia e para o resumo textual do expediente.
- Testes do frontend e build de produção passando; backend, endpoints, contratos de API e migrations
  inalterados.

Out of scope (não fazer nesta fatia):
- Alterar regra de negócio, endpoint, contrato de API ou migration.
- Alterar o texto `Essa semana` na tela `Semana`.
- Página pública de agendamento, deploy, pagamento ou autenticação nova.
- Foto real de profissional, banco de imagens, imagem externa ou fonte externa.
- Theme switcher, tema escuro ou paleta alternativa.
- Novos filtros, paginação, busca ou mudança no comportamento dos formulários.

### Behaviour / requirements

1. **Marca e logo:**
   - O nome do produto é `Agenda Viva` e a tagline é `Seu salão com a agenda sempre viva`.
   - O logo é um SVG inline próprio, sem imagem externa: dois círculos sobrepostos, um grafite `#262A24` e
     um lima `#84CC16` translúcido, com ponteiros de relógio no encontro dos círculos representando cliente e
     profissional se encontrando no horário.
   - O componente reutilizável `Brand` aceita `variante="completa"|"simbolo"` e `tema="clara"|"escura"`.
     A variante completa exibe o nome; a somente símbolo não exibe texto; o tema claro é usado sobre fundo
     grafite e o tema escuro sobre fundo claro. A tagline é exibida apenas quando solicitada.
   - A barra lateral e o painel do login usam a versão clara; o topo do celular, o login mobile e o restante
     do app usam a versão escura.
   - Nenhum componente, documento ou título de aba mantém o nome genérico anterior.

2. **Favicon e metadados:**
   - `frontend/public/favicon.svg` contém o símbolo sobre fundo grafite arredondado, sem imagem externa.
   - `frontend/index.html` define `lang="pt-BR"`, título `Agenda Viva`, link para o favicon e meta
     description em português que descreve o produto para salões, barbearias e clínicas.

3. **Login:**
   - Em desktop (`>= 861px`), a tela de login exibe dois painéis: painel lateral grafite com logo grande e
     tagline e área clara com o card do formulário.
   - Em largura de celular (`<= 860px`), o painel lateral é ocultado e a logo completa fica centrada acima
     do formulário dentro do card.
   - O formulário mantém os mesmos campos, validações, textos e comportamento de autenticação.

4. **Cards de cadastros:**
   - Profissionais são exibidos em cards com avatar de iniciais colorido por `corDoProfissional(id)`, nome,
     especialidade, telefone e resumo do expediente obtido por `GET /api/profissionais/{id}/horarios-trabalho`.
   - Serviços e clientes usam o mesmo padrão visual: avatar de iniciais em lima suave, nome como informação
     principal grande e dados secundários discretos (duração e preço; telefone, e-mail e observações).
   - Cada card mantém as ações existentes: profissionais têm `Expediente`, `Editar` e `Excluir`; serviços e
     clientes têm `Editar` e `Excluir`.
   - Listas vazias de profissionais, serviços e clientes exibem estado vazio ilustrado e texto que orienta a
     cadastrar o primeiro item no formulário.

5. **Estados vazios ilustrados:**
   - O componente reutilizável `EstadoVazio` exibe ilustração SVG própria no traço da marca, mensagem
     contextual e, quando aplicável, ação ou dica que convida ao próximo passo.
   - Listas de profissionais, serviços, clientes, horários e bloqueios usam `EstadoVazio` quando vazias.
   - `AgendaTable` sem registros mantém a mensagem `Nenhum agendamento nesta {dia}.` e exibe ilustração e
     convite para ajustar o dia ou criar um agendamento.
   - `SemanaGrade` mantém as mensagens `Nenhum agendamento nesta {dia}.` em cada dia vazio; quando a semana
     inteira está vazia, exibe `EstadoVazio` acima da grade sem esconder as colunas e o resumo zero.

6. **Tela Início como painel do dia:**
   - `InicioPage` consulta `GET /api/agendamentos/periodo?inicio={hoje}&fim={hoje}`, usando apenas dados já
     expostos pela API.
   - Exibe saudação conforme a hora local (`Bom dia`, `Boa tarde` ou `Boa noite`), data de hoje em português
     e resumo com total de agendamentos ativos, próximo cliente e receita prevista do dia (soma de `preco`
     dos agendamentos `AGENDADO`).
   - Exibe a lista de agendamentos de hoje, incluindo cancelados com etiqueta de status; sem agendamentos,
     mostra estado vazio ilustrado com convite para criar um novo agendamento.
   - Oferece atalhos para `Agenda`, `Semana` e `Novo agendamento`. O atalho `Novo agendamento` abre a
     `Agenda` do dia atual e leva foco ao formulário de criação.
   - Falha ao carregar os agendamentos exibe a mensagem padrão de erro do frontend sem quebrar os atalhos.

7. **Microdetalhes e acessibilidade:**
   - Títulos de tela mantêm a linha lima fina sob o `h1`; etiquetas de status permanecem pequenas e
     discretas; foco de teclado visível em todos os controles; alvos interativos com pelo menos 44px.
   - A paleta permanece a da spec 06: fundo `#F7FBEF`, lateral `#262A24`, lima `#84CC16` com texto `#1A2E05`,
     botão `#4D7C0F`, texto `#20241C`.
   - Não há gradientes, vidro fosco, fontes externas nem cards flutuantes com sombra suave.
   - `prefers-reduced-motion: reduce` continua reduzindo transições e animações.

8. **Preservação funcional:**
   - Nenhum arquivo de backend, migration, endpoint, contrato de API ou regra de negócio é alterado.
   - O texto `Essa semana` permanece inalterado.
   - O comportamento de criação, edição, exclusão, expediente, agenda, semana, login e logout é preservado.

### Contracts

Não há mudança de contrato de API. Contratos internos de apresentação:

- `frontend/src/components/Brand.tsx` — `Brand` com `variante`, `tema`, `tamanho` e `exibirTagline`.
- `frontend/src/components/EstadoVazio.tsx` — estado vazio reutilizável com `variante`, `mensagem` e `acao`.
- `frontend/src/shared/painelDia.ts` — `saudacaoPorHora(hora)` e `resumirDia(agendamentos, agora)`.
- `frontend/src/shared/expediente.ts` — `resumirExpediente(horarios)` para o resumo textual do expediente.
- `frontend/src/components/CartaoCadastro.tsx` — estrutura visual reutilizável dos cards de cadastro.
- `frontend/public/favicon.svg` — favicon da marca.

### Edge cases & failure behaviour

- Expediente vazio de um profissional → card exibe `Expediente não definido`.
- Falha ao carregar o expediente de um profissional → card exibe `Expediente indisponível`, sem derrubar a
  listagem dos demais cards.
- Lista de agendamentos de hoje vazia → painel mostra estado vazio ilustrado e mantém os atalhos.
- Todos os agendamentos de hoje cancelados → total de ativos, receita prevista e próximo cliente ficam
  zerados/vazios; os cancelados continuam visíveis na lista com status.
- Nenhum agendamento ativo após o horário atual → `próximo cliente` fica vazio, sem erro.
- Semana sem agendamentos → colunas permanecem visíveis com mensagens por dia, resumo zero e estado vazio
  ilustrado acima da grade.
- Backend indisponível no `Início` → mensagem `Não foi possível conectar à API.` visível e atalhos mantidos.
- Largura de celular → login com logo centrada, navegação inferior preservada, cards em coluna única e grade
  semanal empilhada.

### Acceptance criteria

- AC-1: `frontend/src/components/Brand.tsx` renderiza SVG inline com dois círculos sobrepostos nas cores
  `#262A24` e `#84CC16` translúcido e ponteiros no encontro; aceita `variante="completa"|"simbolo"` e
  `tema="clara"|"escura"` sem referenciar imagem ou fonte externa.
- AC-2: `frontend/index.html` exibe título `Agenda Viva`, meta description em português e link para
  `/favicon.svg`; `frontend/public/favicon.svg` contém o símbolo sobre fundo grafite arredondado.
- AC-3: em desktop, `LoginPage` exibe painel lateral grafite com logo e tagline; em `<= 860px` o painel é
  ocultado e a logo completa aparece centrada acima do formulário, mantendo o login funcional.
- AC-4: `ProfissionaisPage` exibe cards com avatar de iniciais na cor de `corDoProfissional(id)`, nome,
  especialidade e resumo do expediente carregado por `criarApiHorariosTrabalho(id).listar()`, preservando
  `Expediente`, `Editar` e `Excluir`.
- AC-5: `ServicosPage` e `ClientesPage` exibem cards no mesmo padrão, com nome em destaque e informações
  secundárias discretas, preservando `Editar` e `Excluir`.
- AC-6: listas vazias de profissionais, serviços, clientes, horários e bloqueios, `AgendaTable` e a semana
  vazia usam `EstadoVazio` com ilustração SVG própria e texto que convida à ação; as mensagens
  `Nenhum agendamento nesta {dia}.` permanecem.
- AC-7: `InicioPage` consulta o período de hoje, mostra saudação de `saudacaoPorHora`, agendamentos de hoje,
  próximo cliente, receita prevista dos `AGENDADO` e atalhos para `Agenda`, `Semana` e `Novo agendamento`;
  `frontend/tests/painelDia.test.ts` passa cobrindo saudação, métricas ignorando cancelados e próximo cliente.
- AC-8: `resumirExpediente` em `frontend/src/shared/expediente.ts` resume turnos por dias consecutivos e
  retorna `Expediente não definido` para lista vazia; `frontend/tests/expediente.test.ts` passa.
- AC-9: a paleta, a linha lima sob títulos, o foco visível, os alvos de 44px, o contraste AA e
  `prefers-reduced-motion` permanecem; não há gradiente, vidro fosco nem fonte/imagem externa.
- AC-10: `git status --short -- backend` não retorna arquivos; `Essa semana` permanece em `SemanaPage.tsx`;
  `README.md`, `docs/backlog/BACKLOG.md`, `GLOSSARY.md`, `docs/specs/06-design-system.md` e `AGENTS.md`
  usam o nome Agenda Viva e não resta nome genérico.
- AC-11: `npm.cmd test --prefix frontend` e `npm.cmd run build --prefix frontend` passam sem erros.

### Verification commands

```bash
# 1. Testes automatizados do frontend
npm.cmd test --prefix frontend

# 2. Build de produção do frontend
npm.cmd run build --prefix frontend

# 3. Backend, migrations e API intocados
git status --short -- backend
```

### Files to touch

- `docs/specs/08-marca-agenda-viva.md` — esta especificação.
- `docs/specs/06-design-system.md` — marca Agenda Viva e referência à nova fatia.
- `docs/specs/00-scaffold.md` — nome do produto atualizado para Agenda Viva.
- `docs/backlog/BACKLOG.md` — linha `SLICE-10` com status `review`.
- `AGENTS.md` — descrição do produto com o nome Agenda Viva.
- `README.md` — título, descrição, tagline e link da spec 08.
- `GLOSSARY.md` — termos de marca e identidade visual atualizados.
- `frontend/index.html` — título, meta description e favicon.
- `frontend/public/favicon.svg` — favicon próprio da marca.
- `frontend/package.json` e `frontend/package-lock.json` — nome do pacote e testes adicionais.
- `frontend/src/components/Brand.tsx` — logo SVG reutilizável com variantes.
- `frontend/src/components/EstadoVazio.tsx` — ilustração e estado vazio reutilizáveis.
- `frontend/src/components/CartaoCadastro.tsx` — card reutilizável de cadastro.
- `frontend/src/components/CadastroTable.tsx` — estado vazio ilustrado configurável.
- `frontend/src/components/AgendaTable.tsx` — estado vazio ilustrado e convite à ação.
- `frontend/src/components/FormField.tsx` — suporte a foco inicial no campo de serviço.
- `frontend/src/pages/LoginPage.tsx` — login com painel de marca e logo mobile.
- `frontend/src/pages/InicioPage.tsx` — painel do dia com dados da API e atalhos.
- `frontend/src/pages/AgendaPage.tsx` — foco no formulário ao abrir por `Novo agendamento`.
- `frontend/src/pages/ProfissionaisPage.tsx` — cards com expediente e ações.
- `frontend/src/pages/ServicosPage.tsx` — cards de serviço.
- `frontend/src/pages/ClientesPage.tsx` — cards de cliente.
- `frontend/src/pages/ProfissionalExpedientePage.tsx` — variantes de estado vazio.
- `frontend/src/pages/SemanaPage.tsx` — estado vazio semanal acima da grade.
- `frontend/src/App.tsx` — marca no shell/rodapé e navegação do painel do dia.
- `frontend/src/shared/painelDia.ts` — saudação e resumo do dia.
- `frontend/src/shared/expediente.ts` — resumo textual de expediente.
- `frontend/src/shared/iniciais.ts` — iniciais reutilizáveis para pessoas e serviços.
- `frontend/src/main.tsx` — importa os estilos de componentes reutilizáveis.
- `frontend/src/styles/layout.css` — marca no shell e topo móvel.
- `frontend/src/styles/controles.css` — alvos de 44px.
- `frontend/src/index.css` — painel do dia.
- `frontend/src/styles/cadastros.css` — linha lima sob títulos das listas.
- `frontend/src/styles/componentes.css` — cards de cadastro e estados vazios ilustrados.
- `frontend/src/styles/autenticacao.css` — login com painel de marca.
- `frontend/tests/painelDia.test.ts` — testes das funções do painel do dia.
- `frontend/tests/expediente.test.ts` — testes do resumo de expediente.
