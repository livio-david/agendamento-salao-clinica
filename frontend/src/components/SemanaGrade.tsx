import type { Agendamento } from '../api/agendamentos'
import { formatarDiaSemana, formatarHora } from '../shared/dataHora'
import { WhatsAppButton } from './WhatsAppButton'

type SemanaGradeProps = {
  dias: string[]
  agendamentos: Agendamento[]
  onAbrirDia: (data: string) => void
}

function agendamentosDoDia(agendamentos: Agendamento[], dia: string): Agendamento[] {
  return agendamentos
    .filter((agendamento) => agendamento.inicio.startsWith(`${dia}T`))
    .sort((a, b) => a.inicio.localeCompare(b.inicio))
}

export function SemanaGrade({ dias, agendamentos, onAbrirDia }: SemanaGradeProps) {
  return (
    <div className="semana-grade">
      {dias.map((dia) => {
        const doDia = agendamentosDoDia(agendamentos, dia)
        return (
          <section className="semana-dia" key={dia}>
            <button
              className="semana-dia-titulo"
              type="button"
              aria-label={`Abrir agenda de ${dia}`}
              onClick={() => onAbrirDia(dia)}
            >
              {formatarDiaSemana(dia)}
            </button>
            {doDia.length === 0 ? (
              <p className="semana-dia-vazio">Sem agendamentos</p>
            ) : (
              doDia.map((agendamento) => (
                <article
                  className={
                    agendamento.status === 'CANCELADO'
                      ? 'semana-card semana-card-cancelado'
                      : 'semana-card'
                  }
                  key={agendamento.id}
                >
                  <div className="semana-card-conteudo">
                    <p className="semana-card-horario">{formatarHora(agendamento.inicio)}</p>
                    <p className="semana-card-cliente">{agendamento.clienteNome}</p>
                    <p className="semana-card-detalhe">{agendamento.servicoNome}</p>
                    <p className="semana-card-detalhe">{agendamento.profissionalNome}</p>
                  </div>
                  {agendamento.status === 'CANCELADO' ? (
                    <span className="status-badge status-cancelado">Cancelado</span>
                  ) : (
                    <WhatsAppButton agendamento={agendamento} />
                  )}
                </article>
              ))
            )}
          </section>
        )
      })}
    </div>
  )
}
