import type { CSSProperties } from 'react'
import type { Agendamento } from '../api/agendamentos'
import { corDoProfissional } from '../shared/cores'
import {
  dataLocalHoje,
  formatarDiaSemana,
  formatarHora,
  mensagemDiaSemAgendamentos,
} from '../shared/dataHora'
import { iniciaisDoCliente } from '../shared/iniciais'
import { StatusBadge } from './StatusBadge'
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
  const hoje = dataLocalHoje()

  return (
    <div className="semana-grade">
      {dias.map((dia) => {
        const doDia = agendamentosDoDia(agendamentos, dia)
        const ehHoje = dia === hoje
        return (
          <section
            className={ehHoje ? 'semana-dia semana-dia-hoje' : 'semana-dia'}
            key={dia}
          >
            <button
              className="semana-dia-titulo"
              type="button"
              aria-label={`Abrir agenda de ${dia}`}
              aria-current={ehHoje ? 'date' : undefined}
              onClick={() => onAbrirDia(dia)}
            >
              <span>{formatarDiaSemana(dia)}</span>
              {ehHoje && <span className="semana-dia-hoje-rotulo">Hoje</span>}
            </button>
            {doDia.length === 0 ? (
              <p className="semana-dia-vazio">{mensagemDiaSemAgendamentos(dia)}</p>
            ) : (
              doDia.map((agendamento) => {
                const estilo = {
                  '--cor-profissional': corDoProfissional(agendamento.profissionalId),
                } as CSSProperties
                const cancelado = agendamento.status === 'CANCELADO'
                return (
                  <article
                    className={cancelado ? 'semana-card semana-card-cancelado' : 'semana-card'}
                    style={estilo}
                    key={agendamento.id}
                  >
                    <div className="semana-card-conteudo">
                      <p className="semana-card-horario">{formatarHora(agendamento.inicio)}</p>
                      <div className="semana-card-cliente-linha">
                        <span className="avatar-iniciais" aria-hidden="true">
                          {iniciaisDoCliente(agendamento.clienteNome)}
                        </span>
                        <p className="semana-card-cliente">{agendamento.clienteNome}</p>
                      </div>
                      <p className="semana-card-detalhe">{agendamento.servicoNome}</p>
                      <p className="semana-card-detalhe semana-card-profissional">
                        <span className="cor-profissional" aria-hidden="true" />
                        <span className="semana-card-profissional-nome">
                          {agendamento.profissionalNome}
                        </span>
                      </p>
                    </div>
                    <div className="semana-card-acoes">
                      <StatusBadge status={agendamento.status} />
                      {!cancelado && <WhatsAppButton agendamento={agendamento} />}
                    </div>
                  </article>
                )
              })
            )}
          </section>
        )
      })}
    </div>
  )
}
