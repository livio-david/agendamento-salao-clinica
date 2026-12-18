import type { ReactNode } from 'react'
import { Brand, NOME_PRODUTO } from '../components/Brand'
import { montarLinkWhatsAppComercial } from '../shared/whatsapp'
import { PreviaAgenda } from './apresentacao/PreviaAgenda'
import { SecaoPerguntas } from './apresentacao/SecaoPerguntas'
import { SecaoPlanos } from './apresentacao/SecaoPlanos'

type ApresentacaoPageProps = {
  onEntrar: () => void
}

type LinkEntrarProps = {
  className: string
  onEntrar: () => void
  children: ReactNode
}

type LinkWhatsAppProps = {
  className: string
  href: string
}

type AcoesChamadaProps = {
  linkWhatsApp: string | null
  onEntrar: () => void
}

const LINKS_TOPO = [
  { href: '#como-funciona', rotulo: 'Como funciona' },
  { href: '#recursos', rotulo: 'Recursos' },
  { href: '#planos', rotulo: 'Planos' },
  { href: '#perguntas', rotulo: 'Perguntas' },
]

const DORES = [
  {
    titulo: 'Cliente que marca e não aparece',
    texto:
      'Sem um lembrete pronto, o horário fica reservado e o profissional fica parado esperando.',
  },
  {
    titulo: 'Dois clientes no mesmo horário',
    texto:
      'Caderno e mensagens espalhadas escondem conflitos que só aparecem quando o cliente chega.',
  },
  {
    titulo: 'Tempo perdido confirmando no WhatsApp',
    texto:
      'Copiar data, serviço e horário para cada cliente consome o tempo que deveria ser do atendimento.',
  },
]

const PASSOS = [
  {
    titulo: 'Cadastre profissionais e serviços',
    texto:
      'Defina quem atende, quanto tempo cada serviço leva, o preço e o expediente de cada profissional.',
  },
  {
    titulo: 'Monte a agenda da semana',
    texto:
      'Encaixe os clientes nos horários livres. O sistema impede sobreposição por profissional e respeita bloqueios.',
  },
  {
    titulo: 'Envie o lembrete com um clique',
    texto:
      'Abra a mensagem pronta no WhatsApp com cliente, serviço, profissional, data e hora.',
  },
]

const RECURSOS = [
  {
    titulo: 'Agenda sem conflito',
    texto:
      'O sistema recusa dois agendamentos sobrepostos para o mesmo profissional e mantém o horário de cada cliente organizado.',
  },
  {
    titulo: 'Expediente e bloqueios',
    texto:
      'Configure turnos por dia da semana e registre pausas pontuais para não agendar fora do horário de atendimento.',
  },
  {
    titulo: 'Visão da semana',
    texto:
      'Enxergue de segunda a domingo os atendimentos de todos os profissionais, com cores por profissional e resumo dos ativos.',
  },
  {
    titulo: 'Lembrete de WhatsApp',
    texto:
      'Gere a mensagem de lembrete com os dados do agendamento e abra no WhatsApp em uma nova aba, sem digitar tudo de novo.',
  },
  {
    titulo: 'Painel do dia',
    texto:
      'Ao abrir o sistema, veja os agendamentos de hoje, o próximo cliente e a receita prevista do dia.',
  },
  {
    titulo: 'Acesso protegido',
    texto:
      'Só o dono entra no painel, com login por sessão segura e proteção contra tentativas repetidas.',
  },
]

function LinkEntrar({ className, onEntrar, children }: LinkEntrarProps) {
  return (
    <a
      className={className}
      href="/"
      onClick={(evento) => {
        if (
          evento.metaKey ||
          evento.ctrlKey ||
          evento.shiftKey ||
          evento.altKey ||
          evento.button !== 0
        ) {
          return
        }
        evento.preventDefault()
        onEntrar()
      }}
    >
      {children}
    </a>
  )
}

function LinkWhatsApp({ className, href }: LinkWhatsAppProps) {
  return (
    <a
      className={className}
      href={href}
      target="_blank"
      rel="noopener noreferrer"
      aria-label="Falar no WhatsApp em nova aba"
    >
      Falar no WhatsApp
    </a>
  )
}

function AcoesChamada({ linkWhatsApp, onEntrar }: AcoesChamadaProps) {
  return (
    <div className="apresentacao-acoes">
      {linkWhatsApp ? (
        <>
          <LinkWhatsApp className="button button-primary" href={linkWhatsApp} />
          <LinkEntrar className="button button-secondary" onEntrar={onEntrar}>
            Entrar
          </LinkEntrar>
        </>
      ) : (
        <LinkEntrar className="button button-primary" onEntrar={onEntrar}>
          Entrar
        </LinkEntrar>
      )}
    </div>
  )
}

export function ApresentacaoPage({ onEntrar }: ApresentacaoPageProps) {
  const linkWhatsApp = montarLinkWhatsAppComercial(import.meta.env.VITE_WHATSAPP_NUMERO)
  const anoAtual = new Date().getFullYear()

  return (
    <div className="apresentacao-page">
      <header className="apresentacao-topo">
        <div className="apresentacao-topo-conteudo">
          <a className="apresentacao-logo" href="#inicio" aria-label={`${NOME_PRODUTO} — início da página`}>
            <Brand />
          </a>

          <nav className="apresentacao-nav" aria-label="Seções da apresentação">
            {LINKS_TOPO.map((link) => (
              <a key={link.href} href={link.href}>
                {link.rotulo}
              </a>
            ))}
          </nav>

          {linkWhatsApp ? (
            <LinkWhatsApp className="button button-primary apresentacao-topo-cta" href={linkWhatsApp} />
          ) : (
            <LinkEntrar className="button button-primary apresentacao-topo-cta" onEntrar={onEntrar}>
              Entrar
            </LinkEntrar>
          )}
        </div>
      </header>

      <main className="apresentacao-conteudo">
        <section className="apresentacao-hero" id="inicio" aria-labelledby="titulo-apresentacao">
          <div className="apresentacao-hero-texto">
            <span className="eyebrow">Agenda online para salões, barbearias e clínicas</span>
            <h1 id="titulo-apresentacao">
              Sua agenda cheia, sem caderno e sem confusão no WhatsApp
            </h1>
            <p className="apresentacao-subtitulo">
              Organize os horários de cada profissional, evite conflito entre clientes e prepare o
              lembrete de WhatsApp em segundos — sem mensagens espalhadas.
            </p>
            <AcoesChamada linkWhatsApp={linkWhatsApp} onEntrar={onEntrar} />
          </div>

          <PreviaAgenda />
        </section>

        <section className="apresentacao-secao" aria-labelledby="titulo-dores">
          <header className="apresentacao-secao-cabecalho">
            <h2 id="titulo-dores">O dia a dia que trava a agenda</h2>
            <p>Três situações comuns em quem ainda depende de caderno e conversas soltas.</p>
          </header>

          <div className="apresentacao-dores">
            {DORES.map((dor) => (
              <article className="apresentacao-dor" key={dor.titulo}>
                <h3>{dor.titulo}</h3>
                <p>{dor.texto}</p>
              </article>
            ))}
          </div>
        </section>

        <section
          className="apresentacao-secao"
          id="como-funciona"
          aria-labelledby="titulo-como-funciona"
        >
          <header className="apresentacao-secao-cabecalho">
            <h2 id="titulo-como-funciona">Da organização ao lembrete em três passos</h2>
            <p>Um fluxo simples para o dono do estabelecimento tocar a agenda sem complicação.</p>
          </header>

          <ol className="apresentacao-passos">
            {PASSOS.map((passo, indice) => (
              <li className="apresentacao-passo" key={passo.titulo}>
                <span className="apresentacao-passo-numero" aria-hidden="true">
                  {indice + 1}
                </span>
                <h3>{passo.titulo}</h3>
                <p>{passo.texto}</p>
              </li>
            ))}
          </ol>
        </section>

        <section className="apresentacao-secao" id="recursos" aria-labelledby="titulo-recursos">
          <header className="apresentacao-secao-cabecalho">
            <h2 id="titulo-recursos">O que você encontra no Agenda Viva</h2>
            <p>Recursos reais do sistema para cuidar da agenda de ponta a ponta.</p>
          </header>

          <ul className="apresentacao-recursos">
            {RECURSOS.map((recurso) => (
              <li className="apresentacao-recurso" key={recurso.titulo}>
                <h3>{recurso.titulo}</h3>
                <p>{recurso.texto}</p>
              </li>
            ))}
          </ul>
        </section>

        <SecaoPlanos />

        <SecaoPerguntas />

        <section className="apresentacao-final" aria-labelledby="titulo-chamada-final">
          <div>
            <h2 id="titulo-chamada-final">Pronto para deixar a agenda mais viva?</h2>
            <p>
              Veja como o Agenda Viva organiza a semana do seu salão, barbearia ou clínica.
            </p>
          </div>

          <AcoesChamada linkWhatsApp={linkWhatsApp} onEntrar={onEntrar} />
        </section>
      </main>

      <footer className="apresentacao-rodape">
        <div className="apresentacao-rodape-conteudo">
          <Brand exibirTagline />
          <nav className="apresentacao-rodape-links" aria-label="Navegação do rodapé">
            {LINKS_TOPO.map((link) => (
              <a key={link.href} href={link.href}>
                {link.rotulo}
              </a>
            ))}
            <LinkEntrar className="apresentacao-rodape-entrar" onEntrar={onEntrar}>
              Entrar
            </LinkEntrar>
          </nav>
          <p className="apresentacao-rodape-ano">
            © {anoAtual} {NOME_PRODUTO}. Todos os direitos reservados.
          </p>
        </div>
      </footer>
    </div>
  )
}
