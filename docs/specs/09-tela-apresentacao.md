# Spec: SLICE-11 — Tela Pública de Apresentação

**Status:** review  
**Depends on:** [ADR-0001](../decisions/adr/0001-technology-stack.md), [05-login-dono.md](./05-login-dono.md), [06-design-system.md](./06-design-system.md), [08-marca-agenda-viva.md](./08-marca-agenda-viva.md)

### Objective

Oferecer a rota pública `/apresentacao` do **Agenda Viva**, acessível sem login, que apresenta o produto a
donos de salões, barbearias e clínicas com chamada, dores, como funciona, recursos, planos, perguntas
frequentes, chamada final e rodapé, usando a identidade visual existente. Os botões `Ver demonstração` e
`Entrar` levam à tela de login existente e o botão de WhatsApp usa `VITE_WHATSAPP_NUMERO`. Nenhuma regra de
negócio, API, contrato de backend ou migration é alterada.

### Scope

In scope:
- Rota pública `/apresentacao` no frontend, acessível sem autenticação, mantendo as demais telas protegidas.
- Topo fixo com logo Agenda Viva, links `Recursos`, `Como funciona`, `Planos` e `Perguntas`, e botão
  `Ver demonstração`.
- Chamada principal com o título `Sua agenda cheia, sem caderno e sem confusão no WhatsApp`, subtítulo sobre
  organizar horários, evitar conflito e preparar lembrete, e botões `Ver demonstração` e `Entrar`.
- Prévia visual própria em HTML, CSS e SVG inline: semana colorida por profissional, agendamento cancelado
  riscado e botão de lembrete, sem banco de imagens, imagem externa ou captura de outro sistema.
- Seções de três dores, como funciona em três passos, seis recursos com nomes reais, três planos, cinco
  perguntas frequentes e chamada final.
- Botão de WhatsApp com link derivado de `VITE_WHATSAPP_NUMERO`; sem número válido, aponta para `#planos` e
  não exibe número fictício.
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
   - O topo é fixo ao rolar e contém a marca `Brand` completa, os links `#recursos`, `#como-funciona`,
     `#planos` e `#perguntas`, e o botão `Ver demonstração`.
   - Os botões `Ver demonstração` e `Entrar` levam à rota `/` (tela de login existente quando anônimo).
   - A navegação interna por âncoras rola até a seção correspondente, com margem para o topo fixo.

2. **Identidade visual:**
   - A paleta usa os tokens de `frontend/src/styles/tema.css`: fundo `#F7FBEF`, texto `#20241C`, grafite
     `#262A24`, destaque lima `#84CC16` com texto `#1A2E05`, botão principal `#4D7C0F`.
   - Títulos são serifados pela pilha do sistema; cards são brancos com borda fina, canto de até 8px e sombra
     mínima; títulos de seção seguem o padrão visual existente.
   - Não há gradientes, vidro fosco, imagens externas, fontes externas, ilustração genérica de IA nem
     promessa de resultado financeiro.
   - A marca no topo, na prévia e no rodapé reutiliza `Brand` e o símbolo SVG próprio.

3. **Conteúdo obrigatório:**
   - Chamada principal: `Sua agenda cheia, sem caderno e sem confusão no WhatsApp`.
   - Subtítulo: organiza horários por profissional, evita conflito e prepara o lembrete de WhatsApp.
   - Três dores: `Cliente que marca e não aparece`, `Dois clientes no mesmo horário` e
     `Tempo perdido confirmando no WhatsApp`.
   - Como funciona em três passos: `Cadastre profissionais e serviços`, `Monte a agenda da semana` e
     `Envie o lembrete com um clique`.
   - Recursos com os nomes reais: `Agenda sem conflito`, `Expediente e bloqueios`, `Visão da semana`,
     `Lembrete de WhatsApp`, `Painel do dia` e `Acesso protegido`.
   - Chamada final com botões `Ver demonstração`, `Entrar` e WhatsApp.
   - Rodapé com logo `Agenda Viva`, tagline `Seu salão com a agenda sempre viva` e ano atual.

4. **Prévia visual própria:**
   - A prévia é uma figura HTML/CSS com SVG inline próprio, rotulada como ilustrativa, sem imagem externa.
   - Exibe uma grade de dias com agendamentos com faixa na cor do profissional obtida de
     `corDoProfissional(profissionalId)`, um agendamento `Cancelado` riscado/apagado e um botão visual de
     `Lembrete`.
   - O botão de lembrete da prévia é um elemento não interativo; a figura tem texto alternativo descritivo
     em `aria-label` e `figcaption` visível.

5. **Planos:**
   - `Essencial`: `R$ 39,90/mês`, para 1 profissional, com agenda semanal, painel do dia, lembrete de
     WhatsApp e acesso protegido.
   - `Profissional`: `R$ 79,90/mês`, até 3 profissionais, tudo do Essencial mais página pública e
     relatórios; destacado com o selo `Mais escolhido`.
   - `Studio`: `R$ 129,90/mês`, profissionais ilimitados, tudo do Profissional mais suporte prioritário.
   - Cada plano lista explicitamente o que inclui e o valor mensal; nenhum plano promete ganho financeiro.

6. **Perguntas frequentes:**
   - Respondem: `Preciso instalar algum programa?`, `Funciona no celular?`, `Meus dados ficam seguros?`,
     `Posso cancelar quando quiser?` e `Como funciona o teste?`.
   - Cada pergunta abre e fecha sem JavaScript adicional, usando `details`/`summary` acessíveis.

7. **WhatsApp da apresentação:**
   - `montarLinkWhatsAppComercial(numero)` em `frontend/src/shared/whatsapp.ts` reutiliza a normalização de
     telefone existente e retorna `https://wa.me/{telefone}?text={mensagem}` ou `null` para número ausente ou
     inválido.
   - O botão `Falar no WhatsApp` usa `VITE_WHATSAPP_NUMERO`; com link válido, abre em nova aba com
     `rel="noopener noreferrer"`; sem link válido, aponta para `#planos`.
   - Nenhum número de telefone é exibido na página e nenhum número real é versionado em `.env.example`,
     README ou código.

8. **Responsividade e acessibilidade:**
   - Em largura de celular, chamada e prévia ficam empilhadas, planos ficam em coluna única e os botões
     ocupam a largura disponível sem quebrar o topo.
   - Os links internos do topo ficam ocultos em largura de celular, preservando logo e botão
     `Ver demonstração`.
   - Controles interativos têm foco de teclado visível, alvos de toque de pelo menos 44px e contraste WCAG AA
     nos estados normais e de foco.
   - `prefers-reduced-motion: reduce` continua reduzindo transições e animações.
   - Não há rolagem horizontal involuntária em 320px de largura.

9. **Preservação funcional e documentação:**
   - Nenhum arquivo de backend, migration, endpoint, contrato de API ou regra de negócio é alterado.
   - O texto `Essa semana` permanece inalterado.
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
- Seções com âncoras: `#inicio`, `#recursos`, `#como-funciona`, `#planos`, `#perguntas`.

### Edge cases & failure behaviour

- `VITE_WHATSAPP_NUMERO` ausente, vazio, só com caracteres não numéricos ou telefone inválido → botão
  `Falar no WhatsApp` aponta para `#planos`; `montarLinkWhatsAppComercial` retorna `null`.
- `VITE_WHATSAPP_NUMERO` local de 10 ou 11 dígitos → recebe prefixo `55`; com 12 ou 13 dígitos iniciados em
  `55` → mantido como está.
- Backend indisponível ao abrir `/apresentacao` → página pública continua renderizando normalmente.
- Usuário anônimo abre `/apresentacao` e clica em `Ver demonstração` ou `Entrar` → tela de login existente.
- Usuário autenticado abre `/apresentacao` e clica em `Ver demonstração` ou `Entrar` → rota `/` com o shell
  autenticado, preservando a sessão.
- Recarregar a página em `/apresentacao` diretamente → mesma página pública, sem tela de login.
- Tela estreita (320px) → topo com logo e botão sem sobreposição; chamada e prévia empilhadas; planos em
  coluna única; nenhuma rolagem horizontal.
- `prefers-reduced-motion` ativo → transições praticamente instantâneas.
- Prévia visual lida por tecnologia assistiva → descrição textual única da figura, sem anunciar o botão
  ilustrativo como controle.

### Acceptance criteria

- AC-1: abrir `/apresentacao` sem sessão renderiza `ApresentacaoPage` sem tela de login e sem depender da API;
  as demais rotas mantêm `LoginPage` para anônimos e o shell protegido para autenticados; os botões
  `Ver demonstração` e `Entrar` navegam para `/`.
- AC-2: `ApresentacaoPage` exibe topo fixo com `Brand`, links `Recursos`, `Como funciona`, `Planos`,
  `Perguntas` e botão `Ver demonstração`; o título `Sua agenda cheia, sem caderno e sem confusão no WhatsApp`
  e o subtítulo sobre organização de horários, conflito e lembrete estão presentes.
- AC-3: a página contém as três dores, os três passos de como funciona e os seis recursos nomeados
  (`Agenda sem conflito`, `Expediente e bloqueios`, `Visão da semana`, `Lembrete de WhatsApp`, `Painel do dia`
  e `Acesso protegido`).
- AC-4: `PreviaAgenda` renderiza figura HTML/CSS/SVG própria com dias coloridos por `corDoProfissional`, um
  agendamento `Cancelado` riscado e um `Lembrete` não interativo, com `figcaption` e `aria-label`.
- AC-5: a seção de planos exibe `Essencial` (`R$ 39,90/mês`, 1 profissional), `Profissional`
  (`R$ 79,90/mês`, até 3 profissionais, página pública, relatórios e selo `Mais escolhido`) e `Studio`
  (`R$ 129,90/mês`, profissionais ilimitados e suporte prioritário), com o que cada plano inclui.
- AC-6: a seção de perguntas responde às cinco perguntas obrigatórias usando `details`/`summary`.
- AC-7: `montarLinkWhatsAppComercial` retorna link `wa.me` com telefone normalizado para número válido e
  `null` para número ausente ou inválido; `frontend/tests/whatsapp.test.ts` passa; o botão
  `Falar no WhatsApp` usa a variável `VITE_WHATSAPP_NUMERO` e cai para `#planos` quando não há link.
- AC-8: o rodapé exibe `Brand`, tagline `Seu salão com a agenda sempre viva` e o ano atual; a página inclui
  chamada final com os botões `Ver demonstração`, `Entrar` e WhatsApp.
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
- `frontend/src/pages/ApresentacaoPage.tsx` — página pública com topo, seções, chamada final e rodapé.
- `frontend/src/pages/apresentacao/PreviaAgenda.tsx` — prévia visual HTML/CSS/SVG própria.
- `frontend/src/pages/apresentacao/SecaoPlanos.tsx` — seção de planos e selo `Mais escolhido`.
- `frontend/src/pages/apresentacao/SecaoPerguntas.tsx` — perguntas frequentes com `details`/`summary`.
- `frontend/src/shared/whatsapp.ts` — `montarLinkWhatsAppComercial`.
- `frontend/src/vite-env.d.ts` — tipagem de `VITE_WHATSAPP_NUMERO`.
- `frontend/src/styles/apresentacao.css` — layout, topo, chamada, seções, chamada final e rodapé.
- `frontend/src/styles/apresentacao-previa.css` — estilos da prévia visual da semana.
- `frontend/src/styles/apresentacao-secoes.css` — estilos de planos e perguntas frequentes.
- `frontend/src/main.tsx` — importação dos três estilos da apresentação.
- `frontend/tests/whatsapp.test.ts` — teste do link de WhatsApp comercial.
