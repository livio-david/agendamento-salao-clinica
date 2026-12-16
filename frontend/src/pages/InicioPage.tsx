import { useEffect, useState } from 'react'
import { fetchSystemStatus, type SystemStatus } from '../api/status'

type ConnectionState =
  | { kind: 'loading' }
  | { kind: 'online'; status: SystemStatus }
  | { kind: 'offline' }

const highlights = [
  {
    title: 'Agenda sem conflitos',
    description:
      'Validação rigorosa de sobreposição por profissional, com horários encostados permitidos.',
  },
  {
    title: 'Expediente flexível',
    description:
      'Turnos de trabalho com pausa de almoço e bloqueios pontuais por profissional.',
  },
  {
    title: 'Lembrete pronto',
    description:
      'Mensagem formatada e link direto de WhatsApp para confirmar o horário com o cliente.',
  },
]

export function InicioPage() {
  const [connection, setConnection] = useState<ConnectionState>({ kind: 'loading' })

  useEffect(() => {
    const controller = new AbortController()

    fetchSystemStatus(controller.signal)
      .then((status) => setConnection({ kind: 'online', status }))
      .catch(() => {
        if (!controller.signal.aborted) {
          setConnection({ kind: 'offline' })
        }
      })

    return () => controller.abort()
  }, [])

  return (
    <>
      <section className="hero">
        <div className="hero-copy">
          <span className="eyebrow">Sistema de gestão de agenda</span>
          <h1>Organize profissionais, serviços e clientes em um só lugar.</h1>
          <p className="hero-description">
            Uma base sólida para salões, barbearias e clínicas que precisam de agenda
            confiável, sem sobreposição de horários e com lembretes práticos.
          </p>
        </div>

        <div className="status-card" aria-live="polite">
          <p className="status-label">Status do sistema</p>
          {connection.kind === 'loading' && (
            <p className="status-message">Verificando conexão com a API...</p>
          )}
          {connection.kind === 'online' && (
            <>
              <p className="status-message status-online">
                <span className="status-dot" aria-hidden="true" />
                API conectada
              </p>
              <dl className="status-details">
                <div>
                  <dt>Fuso horário</dt>
                  <dd>{connection.status.fusoHorario}</dd>
                </div>
                <div>
                  <dt>Versão</dt>
                  <dd>{connection.status.versao}</dd>
                </div>
              </dl>
            </>
          )}
          {connection.kind === 'offline' && (
            <>
              <p className="status-message status-offline">
                <span className="status-dot" aria-hidden="true" />
                API indisponível
              </p>
              <p className="status-hint">
                Inicie o backend em http://localhost:8080 para conectar.
              </p>
            </>
          )}
        </div>
      </section>

      <section className="highlights" aria-label="Recursos principais">
        {highlights.map((item) => (
          <article className="highlight-card" key={item.title}>
            <h2>{item.title}</h2>
            <p>{item.description}</p>
          </article>
        ))}
      </section>
    </>
  )
}
