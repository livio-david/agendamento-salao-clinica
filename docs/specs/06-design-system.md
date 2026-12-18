# Spec: SLICE-08 — Design System e Identidade Visual

**Status:** review  
**Depends on:** [ADR-0001](../decisions/adr/0001-technology-stack.md), [04-agenda-semana-whatsapp.md](./04-agenda-semana-whatsapp.md), [05-login-dono.md](./05-login-dono.md)

### Objective

Dar ao sistema uma identidade visual única para salões, barbearias e clínicas com paleta lima e
grafite: fundo claro em tom de lima suave, navegação em grafite, destaque vivo em lima e ação principal
em verde escuro. A entrega concentra os tokens e componentes visuais em um só lugar, com tipografia
serifada nos títulos de tela e na marca, logo SVG próprio da marca **Agenda Viva** e aparência de planner
na `Agenda` e na `Semana`, aplicando o padrão a todas as telas existentes sem alterar regras de negócio,
API ou banco. A marca, a tagline e as variantes do logo são detalhadas na
[spec 08](08-marca-agenda-viva.md); a página pública de apresentação é detalhada na
[spec 09](09-tela-apresentacao.md).

### Scope

In scope:
- Tokens de tema em `frontend/src/styles/tema.css`: paleta definitiva, tipografia do sistema, espaçamento,
  raios de canto, sombras, foco, largura de layout e movimento.
- Shell responsivo: barra lateral grafite no desktop com a marca Agenda Viva, navegação, e-mail do dono e
  botão `Sair`; no celular, cabeçalho compacto com a marca e navegação inferior grafite com os seis itens
  visíveis ao mesmo tempo, alvos de toque de pelo menos 44px e rótulos que podem quebrar em duas linhas.
- Componentes visuais reutilizáveis: botões principal, secundário, perigo e desabilitado; campos com rótulo,
  erro e foco visível; cards, tabelas/listas, etiquetas `AGENDADO`/`CANCELADO` e estados vazios escritos.
- Aplicação da identidade nas telas `Início`, `Profissionais`, `Expediente`, `Serviços`, `Clientes`,
  `Agenda`, `Semana` e `Login`.
- Cor de profissional derivada de uma paleta fixa de cores vivas pelo `id`, em função pura testável, usada
  nos cards da `Semana` e nas linhas da `Agenda`.
- Iniciais do cliente em círculo com a cor do profissional na `Agenda` e na `Semana`.
- Linha do horário atual na `Agenda` quando o dia exibido é hoje, na cor lima.
- Destaque do dia atual e preservação visual de agendamentos `CANCELADO` (riscados e apagados, sem sumir).
- Grade semanal empilhada por dia no celular, sem cards cortados ou ilegíveis.
- Teste automatizado da função pura de cor por profissional; execução dos testes de frontend e do build.

Out of scope (não fazer nesta fatia):
- Alterar regra de negócio, endpoint, contrato de API ou migration.
- Alterar textos de botões já decididos, em especial `Essa semana` na tela `Semana`.
- Dados de demonstração, seed, tema escuro, múltiplos temas, tema dinâmico ou seletor de tema.
- Ilustrações, ícones externos, fontes externas, microanimações e polimento fino fora dos componentes citados.
- Gradientes, vidro fosco, cards flutuantes com sombra suave ou centralização geral do conteúdo.
- Novos filtros, novas telas, paginação ou mudança de comportamento de formulários e listagens.

### Behaviour / requirements

1. **Paleta definitiva e tokens de tema:**
   - `frontend/src/styles/tema.css` é o único arquivo que define os valores do tema, importado antes dos
     demais estilos no `main.tsx`.
   - Fundo `#F7FBEF`; texto principal `#20241C`; texto suave legível sobre o fundo e sobre cards brancos.
   - Barra lateral e navegação inferior em grafite `#262A24`, com texto claro e estados de hover próprios.
   - Destaque vivo em lima `#84CC16`, sempre com texto escuro `#1A2E05` quando usado como fundo: item ativo
     da navegação, marca, marcação de detalhe e anel de foco.
   - Botão principal em verde escuro `#4D7C0F` com texto branco; hover em tom mais escuro (`#3F6212`).
   - Cards brancos com borda fina em tom de verde acinzentado, raio de canto máximo de 8px e sombra mínima
     ou ausente.
   - Perigo e cancelar em vermelho discreto com fundo suave e texto legível; `AGENDADO` em verde semântico;
     `CANCELADO` com conteúdo riscado e apagado.
   - Nenhuma fonte externa é baixada. Títulos de tela e marca usam a pilha serifada do sistema
     `Georgia, 'Times New Roman', serif`; texto comum usa pilha limpa sem serifa do sistema.
   - Os demais CSS consomem os tokens com `var(--...)` em vez de repetir valores de cor, raio ou sombra.

2. **Shell e navegação:**
   - No desktop, o app autenticado usa layout com barra lateral esquerda grafite contendo a marca, os itens
     `Início`, `Agenda`, `Semana`, `Profissionais`, `Serviços` e `Clientes`, o e-mail do dono e o botão
     `Sair`.
   - O item ativo da navegação usa fundo lima com texto escuro `#1A2E05`.
   - Em largura de celular (`<= 860px`), a barra lateral vira navegação inferior grafite fixa, com os seis
     itens (`Início`, `Agenda`, `Semana`, `Profissionais`, `Serviços`, `Clientes`) visíveis ao mesmo tempo,
     sem rolagem horizontal escondida e sem item cortado. Cada alvo tem pelo menos 44px de altura e largura,
     os rótulos têm pelo menos 0,72rem e podem quebrar em duas linhas em vez de usar `nowrap`; o item ativo
     fica claramente marcado em lima. O topo exibe marca, e-mail e `Sair`.
   - O conteúdo principal mantém margem inferior para não ficar sob a navegação inferior.

3. **Botões, campos e etiquetas:**
   - Botão principal usa `#4D7C0F` com texto branco e hover mais escuro; botão secundário tem superfície
     branca com borda; botão de perigo usa vermelho semântico discreto; botão desabilitado tem fundo, texto
     e borda próprios, com aparência claramente inativa e cursor não acionável.
   - Campos de formulário têm rótulo associado, borda, estado de erro visível por campo e foco de teclado
     claramente visível em lima com contraste de apoio.
   - Etiquetas de status são pequenas e discretas: `AGENDADO` em verde semântico suave e `CANCELADO` em
     vermelho semântico suave, com texto legível.

4. **Estados vazios:**
   - Tabelas e listas vazias exibem mensagem contextual em vez de espaço em branco, mantendo o layout.
   - `Agenda` e cada dia da `Semana` exibem mensagem com o dia da semana, por exemplo
     `Nenhum agendamento nesta quinta.`.
   - Listas de profissionais, serviços, clientes, horários e bloqueios orientam o próximo passo.

5. **Agenda e Semana com aparência de planner:**
   - Linhas finas separam horários e registros; o horário é grande, destacado e alinhado à esquerda.
   - As iniciais do cliente aparecem em um círculo com a cor do profissional na `Agenda` e na `Semana`.
   - `corDoProfissional(id)` é uma função pura em `frontend/src/shared/cores.ts` que escolhe uma cor de uma
     paleta fixa de cores vivas pelo `id` (módulo do tamanho da paleta), sem campo novo no banco, sem
     migration e sem depender de estado externo.
   - O mesmo `id` produz sempre a mesma cor; ids consecutivos dentro do tamanho da paleta produzem cores
     diferentes da paleta.
   - Na `Semana`, cada card de agendamento recebe a cor do seu profissional como faixa lateral e no círculo
     de iniciais; na `Agenda`, cada linha da tabela recebe a mesma cor como faixa lateral e no círculo de
     iniciais.
   - A `Agenda` do dia atual exibe uma linha do "agora" em lima, posicionada entre os horários conforme a
     hora local; em outro dia, a linha não aparece.
   - O dia atual na grade semanal é destacado por borda/marca visual com rótulo `Hoje`.
   - Agendamentos `CANCELADO` continuam visíveis, com conteúdo riscado e apagado e etiqueta de status.
   - Na `Agenda`, em largura de celular (`<= 860px`), cada agendamento é exibido em cartão no mesmo padrão
     visual do painel do dia do `Início`: horário em destaque, cliente com iniciais, serviço, profissional
     com sua cor e etiqueta de status. `WhatsApp` e `Cancelar` ficam sempre visíveis e tocáveis (44px), nunca
     fora da tela; nomes longos de cliente ou serviço quebram linha sem estourar o cartão; cancelados
     continuam riscados e apagados. No desktop, a tabela existente permanece como está.
   - Em largura de celular (`<= 860px`), a lista `Agendamentos do dia` aparece antes do formulário
     `Novo agendamento`; no desktop o formulário e a lista continuam lado a lado.
   - Os atalhos do `Início` abrem a `Agenda` já posicionada no destino: `Agenda` e o item `Agenda` da
     navegação levam à lista de horários (âncora ou foco na seção), enquanto `Novo agendamento` leva ao
     formulário com foco no primeiro campo. `Semana` permanece como está.
   - Horários dos cards são legíveis e destacados. Em largura de celular (`<= 860px`), a grade semanal
     empilha os dias em uma coluna, sem cards cortados ou rolagem horizontal escondida, mantendo o dia atual
     destacado com `Hoje`. Em larguras intermediárias (`<= 1240px`) a grade pode usar duas colunas; em
     notebook de 1366px os sete dias (segunda a domingo) cabem inteiros na mesma linha, sem rolagem
     horizontal sem indicação.

6. **Detalhe de marca único:**
   - Cada título de tela exibe uma linha fina lima sob o título.
   - Não há gradientes, vidro fosco, cards flutuantes com sombra suave nem centralização generalizada.

7. **Login e acessibilidade:**
   - A tela de login mantém a identidade da Agenda Viva: logo SVG próprio e tagline
     "Seu salão com a agenda sempre viva", painel lateral grafite no desktop, card branco de canto máximo 8px
     com botão principal verde escuro e, no celular, logo centrada acima do formulário.
   - Todos os controles interativos têm foco de teclado visível; a navegação grafite usa foco em lima com
     contraste suficiente.
   - Contrastes de texto e componentes seguem WCAG AA nos estados normais e de foco.
   - Alvos de toque têm pelo menos 44px e o responsivo existente é preservado.
   - `prefers-reduced-motion: reduce` reduz transições e animações a duração praticamente nula.

8. **Preservação funcional:**
   - Nenhum endpoint, contrato de API, migration, validação de backend, regra de negócio ou texto de botão
     já decidido é alterado; o texto `Essa semana` permanece inalterado.

### Contracts

Não há mudança de contrato de API. Contrato visual e de apresentação:

- Tokens CSS em `frontend/src/styles/tema.css`: cores, `--fonte-base`, `--fonte-titulo`, `--espaco-*`,
  `--raio-*`, `--sombra-*`, `--transicao-*`.
- Paleta definitiva: fundo `#F7FBEF`, painel `#262A24`, destaque `#84CC16`, texto sobre destaque `#1A2E05`,
  primária `#4D7C0F`, primária hover `#3F6212`, texto `#20241C`, superfície `#FFFFFF`, borda verde acinzentada.
- Função pura `corDoProfissional(id: number): string` em `frontend/src/shared/cores.ts`, retornando uma cor
  da paleta fixa exportada `PALETA_PROFISSIONAIS`, formada por cores vivas que combinam com lima e grafite.
- Função pura `iniciaisDoCliente(nome: string): string` em `frontend/src/shared/iniciais.ts` para o círculo
  de iniciais.
- Função `horaLocalAgora(): string` em `frontend/src/shared/dataHora.ts` para a linha do "agora".

### Edge cases & failure behaviour

- `id` de profissional maior que o tamanho da paleta → cor reciclada pelo módulo, estável para o mesmo id.
- `id` negativo ou zero → normalizado para índice válido da paleta sem lançar exceção.
- Nome de cliente vazio ou com uma palavra → `iniciaisDoCliente` retorna um fallback legível sem lançar
  exceção.
- Dia exibido na `Agenda` diferente de hoje → nenhuma linha do "agora" é renderizada.
- Sem agendamentos no dia da `Agenda` → mensagem `Nenhum agendamento nesta {dia}.` na área da lista.
- Sem agendamentos em um dia da `Semana` → mensagem `Nenhum agendamento nesta {dia}.` dentro da coluna do
  dia, mantendo a coluna e o cabeçalho clicável.
- Semana sem nenhum agendamento → todas as colunas permanecem visíveis com suas mensagens e resumo zero.
- Agendamento `CANCELADO` na `Semana` e na `Agenda` → registro permanece com faixa de cor, conteúdo
  riscado/apagado e etiqueta.
- Backend indisponível → faixas de erro existentes continuam visíveis e estilizadas, sem quebrar o layout.
- Tela estreita (celular) → navegação inferior com os seis itens visíveis simultaneamente, sem rolagem
  horizontal escondida, alvos de toque de 44px e rótulos quebrando em até duas linhas; `Agenda` em cartões
  com `WhatsApp` e `Cancelar` visíveis e tocáveis; grade semanal em coluna única.
- Nome de cliente, serviço ou profissional muito comprido na `Agenda` em cartão ou na `Semana` → quebra
  linha dentro do cartão sem estourar a largura nem gerar rolagem horizontal.
- Notebook de 1366px na `Semana` → os sete dias cabem na largura disponível sem rolagem horizontal.
- Atalho `Agenda` do `Início` ou item `Agenda` da navegação em tela estreita → lista de horários visível
  imediatamente, sem rolar; atalho `Novo agendamento` → formulário visível com foco no primeiro campo.
- Preferência por movimento reduzido → transições praticamente instantâneas.

### Acceptance criteria

- AC-1: `corDoProfissional` em `frontend/src/shared/cores.ts` retorna sempre a mesma cor para o mesmo id,
  retorna cores distintas da `PALETA_PROFISSIONAIS` para ids consecutivos dentro do tamanho da paleta e
  normaliza ids fora da faixa; `frontend/tests/cores.test.ts` passa.
- AC-2: `frontend/src/styles/tema.css` concentra as variáveis de cor, fonte, espaçamento, raio e sombra com
  os valores da paleta definitiva (`#F7FBEF`, `#262A24`, `#84CC16`/`#1A2E05`, `#4D7C0F`, `#20241C`), é
  importado antes dos outros CSS no `main.tsx` e não há `@import`/`url()` de fonte externa.
- AC-3: em viewport desktop (`>= 861px`), o app autenticado exibe barra lateral grafite com marca serifada,
  os seis itens de navegação, e-mail e botão `Sair`, com o item ativo em lima e texto escuro; em viewport
  de celular (`<= 860px`), a navegação fica na parte inferior grafite com os seis itens visíveis ao mesmo
  tempo, sem rolagem horizontal nem item cortado, rótulos de pelo menos 0,72rem podendo quebrar em duas
  linhas, alvos de pelo menos 44px e item ativo em lima; o topo exibe marca, e-mail e `Sair`.
- AC-4: botões principal (verde escuro com texto branco), secundário, perigo discreto e desabilitado; campos
  com rótulo/erro/foco lime; cards brancos com borda fina, canto máximo 8px e sombra mínima; tabelas e
  etiquetas `AGENDADO`/`CANCELADO` pequenas usam os tokens e aparecem em todas as telas existentes.
- AC-5: a tela `Login` renderiza a marca Agenda Viva com logo SVG próprio e tagline, painel lateral grafite
  no desktop, logo centrada no celular e card branco com título de linha lima, campos e botão principal sob
  a identidade visual.
- AC-6: listas vazias de profissionais, serviços, clientes, horários e bloqueios exibem mensagens
  contextuais; `AgendaTable` sem registros e dias vazios da `SemanaGrade` exibem
  `Nenhum agendamento nesta {dia}.`.
- AC-7: `SemanaGrade` aplica a cor de `corDoProfissional(agendamento.profissionalId)` aos cards e ao círculo
  de iniciais, destaca o dia atual com o rótulo `Hoje`, mantém `CANCELADO` riscado/apagado e visível, exibe
  de segunda a domingo sem rolagem horizontal em 1366px e empilha os dias em uma coluna em largura de
  celular (`<= 860px`), sem rolagem horizontal escondida; nomes longos quebram linha sem estourar o cartão.
- AC-8: `AgendaTable` aplica a cor de `corDoProfissional(agendamento.profissionalId)` às linhas e ao círculo
  de iniciais, mostra o horário grande alinhado à esquerda, exibe a linha do "agora" em lima somente quando
  `data` é o dia local atual e mantém `Essa semana` inalterado em `SemanaPage`; em largura de celular
  (`<= 860px`) substitui a tabela por cartões no padrão do painel do dia do `Início` (horário em destaque,
  cliente com iniciais, serviço, profissional com sua cor e etiqueta de status), com `WhatsApp` e
  `Cancelar` sempre visíveis e tocáveis (44px), nomes longos quebrando linha sem estourar o cartão e
  cancelados riscados; no desktop a tabela permanece como está.
- AC-9: todos os títulos de tela (`h1`) e a marca usam a pilha serifada do sistema e exibem a linha fina
  lima sob o título; não há gradientes, vidro fosco nem fonte externa.
- AC-10: estilos de foco visível existem para controles interativos; `prefers-reduced-motion` está tratado;
  o contraste dos tokens de texto, botão principal, destaque lima, status e barra lateral atende WCAG AA.
- AC-11: nenhum arquivo de backend, migration ou contrato de API foi alterado; `README.md`, backlog e
  `GLOSSARY.md` apontam para o novo padrão quando aplicável.
- AC-12: `npm.cmd test --prefix frontend` e `npm.cmd run build --prefix frontend` passam sem erros.
- AC-13: em largura de celular (`<= 860px`), a `AgendaPage` renderiza a lista `Agendamentos do dia` antes
  do formulário `Novo agendamento`; o atalho `Agenda` do `Início` e o item `Agenda` da navegação posicionam
  a tela na lista (âncora ou foco), enquanto `Novo agendamento` posiciona no formulário com foco no primeiro
  campo; no desktop o layout lado a lado permanece, `Semana` continua igual e `Essa semana` não muda.

### Verification commands

```bash
# 1. Testes automatizados do frontend
npm.cmd test --prefix frontend

# 2. Build de produção do frontend
npm.cmd run build --prefix frontend

# 3. Nenhum arquivo de backend alterado
git status --short -- backend
```

### Files to touch

- `docs/specs/06-design-system.md` — esta especificação.
- `frontend/src/styles/tema.css` — tokens do tema e regra base de título com linha lima.
- `frontend/src/styles/layout.css` — shell, marca serifada, barra lateral, topo móvel, navegação inferior.
- `frontend/src/styles/controles.css` — campos, botões, alertas e foco.
- `frontend/src/index.css` — tela inicial e painel do hero.
- `frontend/src/styles/cadastros.css` — cards, grids, tabelas, status, agenda planner e estados vazios.
- `frontend/src/styles/semana.css` — grade semanal, cards por profissional, dia atual e cancelados.
- `frontend/src/styles/autenticacao.css` — login sob a identidade visual.
- `frontend/src/main.tsx` — importação do arquivo de tokens antes dos demais estilos.
- `frontend/src/App.tsx` — shell com barra lateral desktop, topo móvel e navegação inferior.
- `frontend/src/components/Brand.tsx` — logo SVG reutilizável da Agenda Viva, com nome, símbolo e variantes
  de tema para shell e login; evolução detalhada na [spec 08](08-marca-agenda-viva.md).
- `frontend/src/components/StatusBadge.tsx` — etiqueta visual de status do agendamento.
- `frontend/src/pages/LoginPage.tsx` — uso da marca e dos componentes visuais.
- `frontend/src/components/AgendaTable.tsx` — cor do profissional, iniciais, linha do "agora" e estado vazio.
- `frontend/src/components/SemanaGrade.tsx` — cor do profissional, iniciais, dia atual, cancelados e estados vazios.
- `frontend/src/pages/SemanaPage.tsx` — copy de carregamento e integração do estado vazio.
- `frontend/src/pages/AgendaPage.tsx` — passa a data para a tabela e usa o estado visual de carregamento.
- `frontend/src/pages/ProfissionaisPage.tsx`, `ServicosPage.tsx`, `ClientesPage.tsx`,
  `ProfissionalExpedientePage.tsx` — estados vazios contextuais e classes de botão secundário.
- `frontend/src/components/CadastroForm.tsx`, `CadastroTable.tsx`, `WhatsAppButton.tsx` — classes de
  botão/estado vazio sob o novo padrão.
- `frontend/src/shared/cores.ts` — paleta fixa viva e função pura `corDoProfissional`.
- `frontend/src/shared/iniciais.ts` — função pura de iniciais do cliente.
- `frontend/src/shared/dataHora.ts` — mensagem de dia sem agendamentos e hora local atual.
- `frontend/tests/cores.test.ts` — testes da função pura de cor.
- `frontend/package.json` — script de testes incluindo o arquivo de cores.
- `README.md` — link para a spec de design system.
- `docs/backlog/BACKLOG.md` — linha do design system com status review.
- `GLOSSARY.md` — termo de cor do profissional/identidade visual, se necessário.
