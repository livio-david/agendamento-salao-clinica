import { useEffect, useState } from 'react'
import { AgendaPage, ID_LISTA_AGENDA, type FocoAgenda } from './pages/AgendaPage'
import { ApresentacaoPage } from './pages/ApresentacaoPage'
import { ClientesPage } from './pages/ClientesPage'
import { InicioPage } from './pages/InicioPage'
import { LoginPage } from './pages/LoginPage'
import { ProfissionaisPage } from './pages/ProfissionaisPage'
import { SemanaPage } from './pages/SemanaPage'
import { ServicosPage } from './pages/ServicosPage'
import { buscarUsuarioLogado, logout, type UsuarioLogado } from './api/auth'
import { ApiError, EVENTO_NAO_AUTENTICADO, mensagemDoErro } from './api/http'
import { Brand } from './components/Brand'
import { dataLocalHoje } from './shared/dataHora'

type Visualizacao =
  | 'inicio'
  | 'agenda'
  | 'semana'
  | 'profissionais'
  | 'servicos'
  | 'clientes'

type ContextoAgenda = {
  data: string
  profissionalId: string | null
  foco?: FocoAgenda
  chave: number
}
type EstadoAutenticacao = 'verificando' | 'autenticado' | 'anonimo'

const ROTA_APRESENTACAO = '/apresentacao'

const navegacao: { id: Visualizacao; rotulo: string }[] = [
  { id: 'inicio', rotulo: 'Início' },
  { id: 'agenda', rotulo: 'Agenda' },
  { id: 'semana', rotulo: 'Semana' },
  { id: 'profissionais', rotulo: 'Profissionais' },
  { id: 'servicos', rotulo: 'Serviços' },
  { id: 'clientes', rotulo: 'Clientes' },
]

function lerRota(): string {
  const { pathname } = window.location
  const caminho = pathname.replace(/\/+$/, '')
  return caminho || '/'
}

export default function App() {
  const [rota, setRota] = useState(lerRota)
  const [visualizacao, setVisualizacao] = useState<Visualizacao>('inicio')
  const [contextoAgenda, setContextoAgenda] = useState<ContextoAgenda | null>(null)
  const [estadoAutenticacao, setEstadoAutenticacao] = useState<EstadoAutenticacao>('verificando')
  const [usuario, setUsuario] = useState<UsuarioLogado | null>(null)
  const [erroSessao, setErroSessao] = useState<string | null>(null)

  useEffect(() => {
    function aoMudarRota() {
      setRota(lerRota())
    }

    window.addEventListener('popstate', aoMudarRota)
    return () => window.removeEventListener('popstate', aoMudarRota)
  }, [])

  useEffect(() => {
    let ativo = true
    buscarUsuarioLogado()
      .then((usuarioAtual) => {
        if (ativo) {
          setUsuario(usuarioAtual)
          setEstadoAutenticacao('autenticado')
        }
      })
      .catch(() => {
        if (ativo) {
          setUsuario(null)
          setEstadoAutenticacao('anonimo')
        }
      })
    return () => {
      ativo = false
    }
  }, [])

  useEffect(() => {
    function aoExpirarSessao() {
      setUsuario(null)
      setErroSessao(null)
      setEstadoAutenticacao('anonimo')
    }

    window.addEventListener(EVENTO_NAO_AUTENTICADO, aoExpirarSessao)
    return () => window.removeEventListener(EVENTO_NAO_AUTENTICADO, aoExpirarSessao)
  }, [])

  function focarListaAgenda() {
    const lista = document.getElementById(ID_LISTA_AGENDA)
    if (!(lista instanceof HTMLElement)) {
      return
    }
    lista.scrollIntoView({ block: 'start' })
    lista.focus({ preventScroll: true })
  }

  function abrirAgendaLista() {
    setContextoAgenda({
      data: dataLocalHoje(),
      profissionalId: null,
      foco: 'lista',
      chave: Date.now(),
    })
    setVisualizacao('agenda')
  }

  function navegar(destino: Visualizacao) {
    if (destino === 'agenda') {
      if (visualizacao === 'agenda') {
        focarListaAgenda()
        return
      }
      abrirAgendaLista()
      return
    }
    setContextoAgenda(null)
    setVisualizacao(destino)
  }

  function abrirDia(data: string, profissionalId?: number) {
    setContextoAgenda({
      data,
      profissionalId: profissionalId === undefined ? null : String(profissionalId),
      chave: Date.now(),
    })
    setVisualizacao('agenda')
  }

  function novoAgendamento() {
    setContextoAgenda({
      data: dataLocalHoje(),
      profissionalId: null,
      foco: 'formulario',
      chave: Date.now(),
    })
    setVisualizacao('agenda')
  }

  function aoEntrar(usuarioAutenticado: UsuarioLogado) {
    setUsuario(usuarioAutenticado)
    setErroSessao(null)
    setEstadoAutenticacao('autenticado')
  }

  async function sair() {
    setErroSessao(null)
    try {
      await logout()
      setUsuario(null)
      setEstadoAutenticacao('anonimo')
    } catch (erro) {
      if (erro instanceof ApiError && erro.status === 401) {
        return
      }
      setErroSessao(mensagemDoErro(erro))
    }
  }

  function abrirLogin() {
    if (rota !== '/') {
      window.history.pushState({}, '', '/')
      setRota('/')
    }
  }

  if (rota === ROTA_APRESENTACAO) {
    return <ApresentacaoPage onEntrar={abrirLogin} />
  }

  if (estadoAutenticacao === 'verificando') {
    return <div className="auth-loading">Verificando sessão...</div>
  }

  if (estadoAutenticacao === 'anonimo' || !usuario) {
    return <LoginPage onLogin={aoEntrar} />
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <Brand tema="clara" />

        <nav className="main-nav" aria-label="Navegação principal">
          {navegacao.map((item) => (
            <button
              key={item.id}
              type="button"
              className={visualizacao === item.id ? 'nav-button nav-button-active' : 'nav-button'}
              aria-current={visualizacao === item.id ? 'page' : undefined}
              onClick={() => navegar(item.id)}
            >
              {item.rotulo}
            </button>
          ))}
        </nav>

        <div className="sidebar-rodape">
          <span className="usuario-email" title={usuario.email}>
            {usuario.email}
          </span>
          <button type="button" className="button button-secondary" onClick={sair}>
            Sair
          </button>
        </div>
      </aside>

      <div className="workspace">
        <header className="mobile-topbar">
          <Brand />
          <div className="mobile-usuario">
            <span className="usuario-email" title={usuario.email}>
              {usuario.email}
            </span>
            <button type="button" className="button button-secondary button-small" onClick={sair}>
              Sair
            </button>
          </div>
        </header>

        <main className="main-content">
          {erroSessao && (
            <p className="alert alert-error erro-sessao" role="alert">
              {erroSessao}
            </p>
          )}

          {visualizacao === 'inicio' && (
            <InicioPage
              onAbrirAgenda={() => navegar('agenda')}
              onAbrirSemana={() => navegar('semana')}
              onNovoAgendamento={novoAgendamento}
            />
          )}
          {visualizacao === 'agenda' && (
            <AgendaPage
              key={contextoAgenda?.chave ?? 'agenda'}
              contextoInicial={contextoAgenda ?? undefined}
            />
          )}
          {visualizacao === 'semana' && <SemanaPage onAbrirDia={abrirDia} />}
          {visualizacao === 'profissionais' && <ProfissionaisPage />}
          {visualizacao === 'servicos' && <ServicosPage />}
          {visualizacao === 'clientes' && <ClientesPage />}
        </main>

        <footer className="footer">
          <p>Agenda Viva — agenda online para salões, barbearias e clínicas.</p>
        </footer>
      </div>
    </div>
  )
}
