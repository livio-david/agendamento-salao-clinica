import { useState } from 'react'
import { AgendaPage } from './pages/AgendaPage'
import { ClientesPage } from './pages/ClientesPage'
import { InicioPage } from './pages/InicioPage'
import { ProfissionaisPage } from './pages/ProfissionaisPage'
import { SemanaPage } from './pages/SemanaPage'
import { ServicosPage } from './pages/ServicosPage'

type Visualizacao =
  | 'inicio'
  | 'agenda'
  | 'semana'
  | 'profissionais'
  | 'servicos'
  | 'clientes'

type ContextoAgenda = { data: string; profissionalId: string | null; chave: number }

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
        </div>
      </header>

      <main className="main-content">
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
