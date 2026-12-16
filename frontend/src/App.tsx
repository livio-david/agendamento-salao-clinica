import { useState } from 'react'
import { AgendaPage } from './pages/AgendaPage'
import { ClientesPage } from './pages/ClientesPage'
import { InicioPage } from './pages/InicioPage'
import { ProfissionaisPage } from './pages/ProfissionaisPage'
import { ServicosPage } from './pages/ServicosPage'

type Visualizacao = 'inicio' | 'agenda' | 'profissionais' | 'servicos' | 'clientes'

const navegacao: { id: Visualizacao; rotulo: string }[] = [
  { id: 'inicio', rotulo: 'Início' },
  { id: 'agenda', rotulo: 'Agenda' },
  { id: 'profissionais', rotulo: 'Profissionais' },
  { id: 'servicos', rotulo: 'Serviços' },
  { id: 'clientes', rotulo: 'Clientes' },
]

export default function App() {
  const [visualizacao, setVisualizacao] = useState<Visualizacao>('inicio')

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
                onClick={() => setVisualizacao(item.id)}
              >
                {item.rotulo}
              </button>
            ))}
          </nav>
        </div>
      </header>

      <main className="main-content">
        {visualizacao === 'inicio' && <InicioPage />}
        {visualizacao === 'agenda' && <AgendaPage />}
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
