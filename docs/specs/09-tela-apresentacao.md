# Spec: SLICE-11 — Tela Pública de Apresentação

**Status:** review  
**Depends on:** [ADR-0001](../decisions/adr/0001-technology-stack.md), [05-login-dono.md](./05-login-dono.md), [06-design-system.md](./06-design-system.md), [08-marca-agenda-viva.md](./08-marca-agenda-viva.md)

### Objective

Oferecer a rota pública `/apresentacao` do **Agenda Viva**, acessível sem login, que apresenta o produto a
donos de salões, barbearias e clínicas com chamada, dores, como funciona, recursos, planos, perguntas
frequentes, chamada final e rodapé, usando a identidade visual existente. Os CTAs são honestos e usam
`VITE_WHATSAPP_NUMERO`: com número configurado, o principal é `Falar no WhatsApp` e o secundário é `Entrar`;
sem número, nenhum botão de WhatsApp aparece e o principal é `Entrar`, que leva à tela de login existente.
Nenhum botão promete demonstração. Nenhuma regra de negócio, API, contrato de backend ou migration é alterada.

### Scope

In scope:
- Rota pública `/apresentacao` no frontend, acessível sem autenticação, mantendo as demais telas protegidas.
- Topo fixo com logo Agenda Viva, links `Como funciona`, `Recursos`, `Planos` e `Perguntas` na mesma ordem das
  seções, e CTA principal `Falar no WhatsApp` quando `VITE_WHATSAPP_NUMERO` está configurado ou `Entrar` caso
  contrário.
- Chamada principal com o título `Sua agenda cheia, sem caderno e sem confusão no WhatsApp`, subtítulo sobre
  organizar horários, evitar conflito e preparar lembrete sem repetir `sem caderno`, e CTAs honestos:
  `Falar no WhatsApp` como principal e `Entrar` como secundário quando há número configurado; sem número,
  apenas `Entrar` como principal.
- Prévia visual própria em HTML, CSS e SVG inline: semana colorida por profissional e agendamento cancelado
  riscado, sem banco de imagens, imagem externa ou captura de outro sistema.
- Seções com ritmo visual variado: três dores sem caixa e só com borda superior, como funciona em três passos
  numerados, seis recursos como lista em duas colunas com marcador lima, três planos em cartão, cinco perguntas
  frequentes e chamada final.
- Rodapé com links para as seções e para `Entrar`.
- CTA `Falar no WhatsApp` com link derivado de `VITE_WHATSAPP_NUMERO`; sem número válido, nenhum botão de
  WhatsApp aparece, o CTA principal é `Entrar` e nenhum número fictício é exibido.
- Responsividade real: no celular, chamada e prévia empilham, planos ficam em coluna única, botões têm pelo
  menos 44px e o topo não quebra; links internos do topo ficam ocultos em largura de celular.
- Acessibilidade: contraste WCAG AA, foco visível, alvos de 44px, `prefers-reduced-motion`, texto alternativo
  na prévia informativa e SVG decorativos ocultos de tecnologias assistivas.
- Documentação da rota, da variável de ambiente, do backlog e do glossário; teste unitário do link de
  WhatsApp comercial; testes do frontend e build passando.

Out of scope (não fazer nesta fatia):
- Alterar regra de negócio, endpoint, contrato de API, validação de backend ou migration.
- Alterar o texto `Essa semana` na tela `Semana`.
- Criar agendamento público, cadastro público, pagamento, checkout, autenticação nova ou área de cliente.
- Publicar página pública de agendamento por profissional, relatórios ou recursos de plano não existentes
  no sistema além do texto comercial dos planos.
- Implementar backend para planos, assinaturas ou envio automático de WhatsApp.
- Copiar texto, layout ou marca de concorrente; usar banco de imagens, ilustração genérica de IA, fonte
  externa, gradiente, vidro fosco ou promessa de resultado financeiro.
- Adicionar roteador externo, tema escuro, seletor de tema ou novos filtros.
- Fazer commit.

### Behaviour / requirements

1. **Rota pública e navegação:**
   - `GET /apresentacao` renderiza `ApresentacaoPage` sem exigir sessão e sem depender de chamada à API para
     aparecer, mesmo com backend indisponível.
   - Qualquer outra rota continua com o comportamento atual: `LoginPage` quando anônimo e shell autenticado
     quando há sessão; `/apresentacao` não expõe nenhuma tela interna.
   - O topo é fixo ao rolar e contém a marca `Brand` completa, os links `#como-funciona`, `#recursos`,
     `#planos` e `#perguntas` na mesma ordem das seções da página, e o CTA principal honesto:
     `Falar no WhatsApp` quando `VITE_WHATSAPP_NUMERO` está configurado, ou `Entrar` caso contrário.
   - Os CTAs usam o caminho real: `Falar no WhatsApp` abre o WhatsApp em nova aba e `Entrar` leva à rota `/`
     (tela de login existente quando anônimo). Nenhum botão promete demonstração e cai no login.
   - A navegação interna por âncoras rola até a seção correspondente, com margem para o topo fixo.

2. **Identidade visual:**
   - A paleta usa os tokens de `frontend/src/styles/tema.css`: fundo `#F7FBEF`, texto `#20241C`, grafite
     `#262A24`, destaque lima `#84CC16` com texto `#1A2E05`, botão principal `#4D7C0F`.
   - Títulos são serifados pela pilha do sistema; planos, perguntas e chamada final usam cartão branco com
     borda fina, canto de até 8px e sombra mínima; títulos de seção seguem o padrão visual existente.
   - Há no máximo um selo `eyebrow` na página de apresentação, no texto de abertura do herói; nenhuma tela
     interna exibe `eyebrow`, incluindo o rótulo repetido `Cadastros base`.
   - O ritmo das seções não repete cartões brancos: dores ficam sem caixa com borda superior, recursos são
     lista em duas colunas com marcador lima, passos preservam o número e planos mantêm cartão.
   - Não há gradientes, vidro fosco, imagens externas, fontes externas, ilustração genérica de IA nem
     promessa de resultado financeiro.
   - A marca no topo, na prévia e no rodapé reutiliza `Brand` e o símbolo SVG próprio.

3. **Conteúdo obrigatório:**
   - Chamada principal: `Sua agenda cheia, sem caderno e sem confusão no WhatsApp`.
   - Subtítulo: organiza horários por profissional, evita conflito e prepara o lembrete de WhatsApp, sem
     repetir `sem caderno` do título.
   - Três dores: `Cliente que marca e não aparece`, `Dois clientes no mesmo horário` e
     `Tempo perdido confirmando no WhatsApp`.
   - Como funciona em três passos: `Cadastre profissionais e serviços`, `Monte a agenda da semana` e
     `Envie o lembrete com um clique`.
   - Recursos com os nomes reais: `Agenda sem conflito`, `Expediente e bloqueios`, `Visão da semana`,
     `Lembrete de WhatsApp`, `Painel do dia` e `Acesso protegido`.
   - Chamada final com `Falar no WhatsApp` como CTA principal e `Entrar` como secundário quando há número
     configurado; sem número, apenas `Entrar` como principal.
   - Rodapé com logo `Agenda Viva`, tagline `Seu salão com a agenda sempre viva`, ano atual, links para as
     seções e link `Entrar`.

4. **Prévia visual própria:**
   - A prévia é uma figura HTML/CSS com SVG inline próprio, sem imagem externa, com uma única indicação visível
     de prévia ilustrativa no `figcaption`; não há rótulo `Prévia ilustrativa` nem selo `Visão semanal`
     duplicados.
   - Exibe uma grade de dias com agendamentos com faixa na cor do profissional obtida de
     `corDoProfissional(profissionalId)` e um agendamento `Cancelado` riscado/apagado; não há botão visual de
     `Lembrete` nem outro elemento que pareça controle sem clicar.
   - Os cartões de agendamento e o selo `Cancelado` usam fonte mínima de `0,78rem`.
   - A figura tem texto alternativo descritivo em `aria-label` e `figcaption` visível.

5. **Planos:**
   - `Essencial`: `R$ 39,90/mês`, para 1 profissional, com agenda semanal, painel do dia, lembrete de
     WhatsApp e acesso protegido.
   - `Profissional`: `R$ 79,90/mês`, até 3 profissionais, tudo do Essencial mais
     `Página pública de agendamento (em breve)` e `Relatórios (em breve)` como itens separados; destacado com
     o selo `Recomendado`.
   - `Studio`: `R$ 129,90/mês`, profissionais ilimitados, tudo do Profissional mais suporte prioritário.
   - Cada plano lista explicitamente o que inclui e o valor mensal; nenhum plano promete ganho financeiro.

6. **Perguntas frequentes:**
   - Respondem em linguagem de dono de salão: `Preciso instalar algum programa?`, `Funciona no celular?`,
     `Meus dados ficam seguros?`, `Posso cancelar quando quiser?` e `Como funciona o teste?`.
   - A resposta sobre segurança não usa termos técnicos como `HttpOnly` nem `CSRF`.
   - As respostas sobre cancelamento e teste explicam o caminho real pelo WhatsApp, coerente com o CTA
     `Falar no WhatsApp`.
   - Cada pergunta abre e fecha sem JavaScript adicional, usando `details`/`summary` acessíveis.

7. **WhatsApp da apresentação:**
   - `montarLinkWhatsAppComercial(numero)` em `frontend/src/shared/whatsapp.ts` reutiliza a normalização de
     telefone existente e retorna `https://wa.me/{telefone}?text={mensagem}` ou `null` para número ausente ou
     inválido.
   - O CTA `Falar no WhatsApp` usa `VITE_WHATSAPP_NUMERO`; com link válido, abre em nova aba com
     `rel="noopener noreferrer"`; sem link válido, o CTA não é renderizado e `Entrar` é o CTA principal.
   - Nenhum número de telefone é exibido na página e nenhum número real é versionado em `.env.example`,
     README ou código.

8. **Responsividade e acessibilidade:**
   - Em largura de celular, chamada e prévia ficam empilhadas, planos ficam em coluna única e os botões
     ocupam a largura disponível sem quebrar o topo.
   - Os links internos do topo ficam ocultos em largura de celular, preservando logo e CTA principal.
   - Controles interativos têm foco de teclado visível, alvos de toque de pelo menos 44px e contraste WCAG AA
     nos estados normais e de foco.
   - `prefers-reduced-motion: reduce` continua reduzindo transições e animações.
   - Não há rolagem horizontal involuntária em 320px de largura.

9. **Preservação funcional e documentação:**
   - Nenhum arquivo de backend, migration, endpoint, contrato de API ou regra de negócio é alterado.
   - O texto `Essa semana` permanece inalterado.
   - Telas internas não exibem selo `eyebrow`; a classe permanece apenas no texto de abertura da apresentação e
     o CSS morto de `eyebrow-dark` e do seletor `.hero .eyebrow` é removido.
   - `.env.example`, `README.md`, `docs/backlog/BACKLOG.md`, `GLOSSARY.md` e a lista de specs do README
     documentam a rota pública e `VITE_WHATSAPP_NUMERO`, sem número real.

### Contracts

Não há mudança de contrato de API. Contratos internos de apresentação:

- Rota pública: `/apresentacao`, renderizada por `frontend/src/pages/ApresentacaoPage.tsx`.
- `frontend/src/shared/whatsapp.ts` — `montarLinkWhatsAppComercial(numero: string | null | undefined): string | null`.
- Variável de ambiente do frontend: `VITE_WHATSAPP_NUMERO` (opcional), documentada em `.env.example` e no
  `README.md`.
- `frontend/src/components/Brand.tsx` — marca e tagline reutilizadas no topo e no rodapé.
- `frontend/src/shared/cores.ts` — `corDoProfissional(id)` usada na prévia visual.
- Seções com âncoras: `#inicio`, `#como-funciona`, `#recursos`, `#planos`, `#perguntas`, nessa ordem.

### Edge cases & failure behaviour

- `VITE_WHATSAPP_NUMERO` ausente, vazio, só com caracteres não numéricos ou telefone inválido → nenhum botão
  de WhatsApp é exibido, o CTA principal é `Entrar`; `montarLinkWhatsAppComercial` retorna `null`.
- `VITE_WHATSAPP_NUMERO` válido → `Falar no WhatsApp` é o CTA principal e `Entrar` é o secundário.
- `VITE_WHATSAPP_NUMERO` local de 10 ou 11 dígitos → recebe prefixo `55`; com 12 ou 13 dígitos iniciados em
  `55` → mantido como está.
- Backend indisponível ao abrir `/apresentacao` → página pública continua renderizando normalmente.
- Usuário anônimo abre `/apresentacao` e clica em `Entrar` → tela de login existente.
- Usuário autenticado abre `/apresentacao` e clica em `Entrar` → rota `/` com o shell autenticado, preservando
  a sessão.
- Recarregar a página em `/apresentacao` diretamente → mesma página pública, sem tela de login.
- Tela estreita (320px) → topo com logo e botão sem sobreposição; chamada e prévia empilhadas; planos em
  coluna única; nenhuma rolagem horizontal.
- `prefers-reduced-motion` ativo → transições praticamente instantâneas.
- Prévia visual lida por tecnologia assistiva → descrição textual única da figura, sem anunciar controle
  inexistente; a indicação de prévia ilustrativa aparece uma única vez no `figcaption`.

### Acceptance criteria

- AC-1: abrir `/apresentacao` sem sessão renderiza `ApresentacaoPage` sem tela de login e sem depender da API;
  as demais rotas mantêm `LoginPage` para anônimos e o shell protegido para autenticados; com
  `VITE_WHATSAPP_NUMERO` configurado, o CTA principal é `Falar no WhatsApp` e o secundário é `Entrar`; sem
  número, nenhum botão de WhatsApp aparece, o principal é `Entrar` e navega para `/`; nenhum botão promete
  demonstração.
- AC-2: `ApresentacaoPage` exibe topo fixo com `Brand`, links `Como funciona`, `Recursos`, `Planos`,
  `Perguntas` nessa ordem e CTA principal (`Falar no WhatsApp` se há número configurado, senão `Entrar`); o
  título `Sua agenda cheia, sem caderno e sem confusão no WhatsApp` e o subtítulo sobre organização de
  horários, conflito e lembrete estão presentes sem repetir `sem caderno`; há no máximo um `eyebrow` na
  página, no herói, e nenhuma tela interna exibe `eyebrow`.
- AC-3: a página contém as três dores sem caixa com borda superior, os três passos numerados de como funciona,
  os seis recursos nomeados (`Agenda sem conflito`, `Expediente e bloqueios`, `Visão da semana`,
  `Lembrete de WhatsApp`, `Painel do dia` e `Acesso protegido`) em lista de duas colunas com marcador lima e
  os três planos em cartão.
- AC-4: `PreviaAgenda` renderiza figura HTML/CSS/SVG própria com dias coloridos por `corDoProfissional`, um
  agendamento `Cancelado` riscado, sem botão `Lembrete`, com fonte mínima de `0,78rem` nos cartões e no selo
  `Cancelado`, uma única indicação de prévia ilustrativa no `figcaption` e `aria-label` descritivo.
- AC-5: a seção de planos exibe `Essencial` (`R$ 39,90/mês`, 1 profissional), `Profissional`
  (`R$ 79,90/mês`, até 3 profissionais, `Página pública de agendamento (em breve)` e `Relatórios (em breve)`
  como itens separados, e selo `Recomendado`) e `Studio` (`R$ 129,90/mês`, profissionais ilimitados e
  suporte prioritário), com o que cada plano inclui.
- AC-6: a seção de perguntas responde às cinco perguntas obrigatórias em linguagem de dono de salão usando
  `details`/`summary`; a resposta de segurança não contém `HttpOnly` nem `CSRF`; cancelamento e teste explicam
  o caminho real pelo WhatsApp.
- AC-7: `montarLinkWhatsAppComercial` retorna link `wa.me` com telefone normalizado para número válido e
  `null` para número ausente ou inválido; `frontend/tests/whatsapp.test.ts` passa; o CTA `Falar no WhatsApp`
  só aparece com `VITE_WHATSAPP_NUMERO` gerando link válido; sem link, nenhum botão de WhatsApp aparece.
- AC-8: o rodapé exibe `Brand`, tagline `Seu salão com a agenda sempre viva`, o ano atual e links para as
  seções e para `Entrar`; a página inclui chamada final com `Falar no WhatsApp` e `Entrar` quando há número
  configurado, ou apenas `Entrar` sem número.
- AC-9: em `<= 860px`, chamada e prévia empilham, planos ficam em coluna única, links internos do topo ficam
  ocultos, botões têm pelo menos 44px e não há rolagem horizontal em 320px; foco visível, contraste AA e
  `prefers-reduced-motion` são preservados; não há gradiente, vidro fosco, imagem ou fonte externa.
- AC-10: `git status --short -- backend` não retorna arquivos; `Essa semana` permanece em `SemanaPage.tsx`;
  `.env.example`, `README.md`, `docs/backlog/BACKLOG.md` e `GLOSSARY.md` documentam `/apresentacao` e
  `VITE_WHATSAPP_NUMERO` sem número fictício ou real.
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

- `docs/specs/09-tela-apresentacao.md` — esta especificação.
- `docs/specs/06-design-system.md` e `docs/specs/08-marca-agenda-viva.md` — referência à tela pública.
- `docs/backlog/BACKLOG.md` — linha `SLICE-11` com status `review`.
- `README.md` — rota pública, variável `VITE_WHATSAPP_NUMERO` e link da spec 09.
- `.env.example` — variável `VITE_WHATSAPP_NUMERO` sem número real.
- `GLOSSARY.md` — termos da página de apresentação e do WhatsApp da apresentação.
- `frontend/src/App.tsx` — roteamento da rota pública `/apresentacao` e navegação para `/`.
- `frontend/src/pages/ApresentacaoPage.tsx` — página pública com topo, menu na ordem das seções, seções com
  ritmo visual variado, CTAs honestos, chamada final e rodapé com links.
- `frontend/src/pages/apresentacao/PreviaAgenda.tsx` — prévia visual HTML/CSS/SVG própria, com uma única
  indicação de prévia ilustrativa e sem botão `Lembrete`.
- `frontend/src/pages/apresentacao/SecaoPlanos.tsx` — seção de planos, itens `(em breve)` separados e selo
  `Recomendado`.
- `frontend/src/pages/apresentacao/SecaoPerguntas.tsx` — perguntas frequentes em linguagem de dono de salão
  com `details`/`summary`.
- `frontend/src/pages/ClientesPage.tsx`, `frontend/src/pages/ProfissionaisPage.tsx`,
  `frontend/src/pages/ServicosPage.tsx`, `frontend/src/pages/InicioPage.tsx`, `frontend/src/pages/SemanaPage.tsx`,
  `frontend/src/pages/ProfissionalExpedientePage.tsx` e `frontend/src/pages/AgendaPage.tsx` — remoção dos selos
  `eyebrow` das telas internas.
- `frontend/src/shared/whatsapp.ts` — `montarLinkWhatsAppComercial`.
- `frontend/src/vite-env.d.ts` — tipagem de `VITE_WHATSAPP_NUMERO`.
- `frontend/src/styles/apresentacao.css` — layout, topo, chamada, seções com ritmo variado, chamada final e
  rodapé com links.
- `frontend/src/styles/apresentacao-previa.css` — estilos da prévia visual da semana com fonte legível.
- `frontend/src/styles/apresentacao-secoes.css` — estilos de planos e perguntas frequentes.
- `frontend/src/styles/cadastros.css` — remoção do CSS morto de `eyebrow` das telas internas.
- `frontend/src/main.tsx` — importação dos três estilos da apresentação.
- `frontend/tests/whatsapp.test.ts` — teste do link de WhatsApp comercial.
