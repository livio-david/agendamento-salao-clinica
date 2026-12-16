import { useEffect, useState } from 'react'
import { AgendaPage } from './pages/AgendaPage'
import { ClientesPage } from './pages/ClientesPage'
import { InicioPage } from './pages/InicioPage'
import { LoginPage } from './pages/LoginPage'
import { ProfissionaisPage } from './pages/ProfissionaisPage'
import { SemanaPage } from './pages/SemanaPage'
import { ServicosPage } from './pages/ServicosPage'
import { buscarUsuarioLogado, logout, type UsuarioLogado } from './api/auth'
import { ApiError, EVENTO_NAO_AUTENTICADO, mensagemDoErro } from './api/http'

type Visualizacao =
  | 'inicio'
  | 'agenda'
  | 'semana'
  | 'profissionais'
  | 'servicos'
  | 'clientes'

type ContextoAgenda = { data: string; profissionalId: string | null; chave: number }
type EstadoAutenticacao = 'verificando' | 'autenticado' | 'anonimo'

const navegacao: { id: Visualizacao; rotulo: string }[] = [
  { id: 'inicio', rotulo: 'Início' },
  { id: 'agenda', rotulo: 'Agenda' },
  { id: 'semana', rotulo: 'Semana' },
  { id: 'profissionais', rotulo: 'Profissionais' },
  { id: 'servicos', rotulo: 'Serviços' },
  { id: 'clientes', rotulo: 'Clientes' },
]

export default function App() {
  const [visualizacao, setVisualizacao] = useState<Visualizacao>('inicio')
  const [contextoAgenda, setContextoAgenda] = useState<ContextoAgenda | null>(null)
  const [estadoAutenticacao, setEstadoAutenticacao] = useState<EstadoAutenticacao>('verificando')
  const [usuario, setUsuario] = useState<UsuarioLogado | null>(null)
  const [erroSessao, setErroSessao] = useState<string | null>(null)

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

  function navegar(destino: Visualizacao) {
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

  if (estadoAutenticacao === 'verificando') {
    return <div className="auth-loading">Verificando sessão...</div>
  }

  if (estadoAutenticacao === 'anonimo' || !usuario) {
    return <LoginPage onLogin={aoEntrar} />
  }

  return (
    <div className="app-shell">
      <header className="topbar">
        <div className="topbar-inner">
          <div className="brand">
            <span className="brand-mark" aria-hidden="true">
              AF
            </span>
            <div>
              <p className="brand-name">Agendamento Fácil</p>
              <p className="brand-subtitle">Salão &amp; Clínica</p>
            </div>
          </div>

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

          <div className="topbar-acoes">
            <span className="usuario-email">{usuario.email}</span>
            <button type="button" className="nav-button botao-sair" onClick={sair}>
              Sair
            </button>
          </div>
        </div>
      </header>

      <main className="main-content">
        {erroSessao && (
          <p className="alert alert-error erro-sessao" role="alert">
            {erroSessao}
          </p>
        )}

        {visualizacao === 'inicio' && <InicioPage />}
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
        <p>Agendamento Fácil — cadastros base prontos para as próximas fatias.</p>
      </footer>
    </div>
  )
}
