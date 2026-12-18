import { Fragment, useEffect, useState, type CSSProperties } from 'react'
import type { Agendamento } from '../api/agendamentos'
import { corDoProfissional } from '../shared/cores'
import {
  dataLocalHoje,
  formatarHora,
  horaLocalAgora,
  mensagemDiaSemAgendamentos,
} from '../shared/dataHora'
import { EstadoVazio } from './EstadoVazio'
import { iniciaisDoCliente } from '../shared/iniciais'
import { StatusBadge } from './StatusBadge'
import { WhatsAppButton } from './WhatsAppButton'

type AgendaTableProps = {
  data: string
  agendamentos: Agendamento[]
  carregando: boolean
  cancelandoId: number | null
  onCancelar: (id: number) => void
}

type AcoesAgendamentoProps = {
  agendamento: Agendamento
  cancelandoId: number | null
  onCancelar: (id: number) => void
}

function estiloDoAgendamento(agendamento: Agendamento): CSSProperties {
  return {
    '--cor-profissional': corDoProfissional(agendamento.profissionalId),
  } as CSSProperties
}

function AcoesAgendamento({
  agendamento,
  cancelandoId,
  onCancelar,
}: AcoesAgendamentoProps) {
  return (
    <>
      <WhatsAppButton agendamento={agendamento} />
      <button
        className="button button-danger button-small"
        type="button"
        disabled={cancelandoId === agendamento.id}
        onClick={() => onCancelar(agendamento.id)}
      >
        {cancelandoId === agendamento.id ? 'Cancelando...' : 'Cancelar'}
      </button>
    </>
  )
}

export function AgendaTable({
  data,
  agendamentos,
  carregando,
  cancelandoId,
  onCancelar,
}: AgendaTableProps) {
  const ehHoje = data === dataLocalHoje()
  const [horaAtual, setHoraAtual] = useState(horaLocalAgora)

  useEffect(() => {
    if (!ehHoje) {
      return
    }
    setHoraAtual(horaLocalAgora())
    const temporizador = window.setInterval(() => setHoraAtual(horaLocalAgora()), 60000)
    return () => window.clearInterval(temporizador)
  }, [ehHoje, data])

  if (carregando) {
    return <p className="empty-state">Carregando agendamentos...</p>
  }

  if (agendamentos.length === 0) {
    return (
      <EstadoVazio
        variante="agenda"
        mensagem={mensagemDiaSemAgendamentos(data)}
        dica="Crie um novo agendamento no formulário ou escolha outra data."
      />
    )
  }

  const posicaoAgora = agendamentos.findIndex(
    (agendamento) => formatarHora(agendamento.inicio) > horaAtual,
  )
  const indiceInsercao = posicaoAgora === -1 ? agendamentos.length : posicaoAgora
  const linhaAgora = ehHoje ? (
    <tr className="agenda-linha-agora" aria-hidden="true">
      <td colSpan={6}>
        <div className="agenda-agora">
          <span className="agenda-agora-linha" />
          <span className="agenda-agora-rotulo">agora {horaAtual}</span>
        </div>
      </td>
    </tr>
  ) : null

  return (
    <>
      <div className="table-wrap agenda-tabela-desktop">
        <table className="cadastro-table">
          <thead>
            <tr>
              <th scope="col">Início</th>
              <th scope="col">Fim</th>
              <th scope="col">Cliente</th>
              <th scope="col">Serviço</th>
              <th scope="col">Status</th>
              <th scope="col">Ações</th>
            </tr>
          </thead>
          <tbody>
            {agendamentos.map((agendamento, indice) => {
              const cancelado = agendamento.status === 'CANCELADO'
              return (
                <Fragment key={agendamento.id}>
                  {ehHoje && indice === indiceInsercao && linhaAgora}
                  <tr
                    className={cancelado ? 'agenda-linha agenda-linha-cancelada' : 'agenda-linha'}
                    style={estiloDoAgendamento(agendamento)}
                  >
                    <td>
                      <span className="agenda-horario">{formatarHora(agendamento.inicio)}</span>
                    </td>
                    <td>{formatarHora(agendamento.fim)}</td>
                    <td>
                      <span className="cliente-celula">
                        <span className="avatar-iniciais" aria-hidden="true">
                          {iniciaisDoCliente(agendamento.clienteNome)}
                        </span>
                        <span>{agendamento.clienteNome}</span>
                      </span>
                    </td>
                    <td>{agendamento.servicoNome}</td>
                    <td>
                      <StatusBadge status={agendamento.status} />
                    </td>
                    <td>
                      {agendamento.status === 'AGENDADO' ? (
                        <div className="table-actions">
                          <AcoesAgendamento
                            agendamento={agendamento}
                            cancelandoId={cancelandoId}
                            onCancelar={onCancelar}
                          />
                        </div>
                      ) : (
                        '—'
                      )}
                    </td>
                  </tr>
                </Fragment>
              )
            })}
            {ehHoje && indiceInsercao === agendamentos.length && linhaAgora}
          </tbody>
        </table>
      </div>

      <div className="agenda-cartoes">
        {agendamentos.map((agendamento) => {
          const cancelado = agendamento.status === 'CANCELADO'
          return (
            <article
              className={cancelado ? 'agenda-cartao agenda-cartao-cancelado' : 'agenda-cartao'}
              style={estiloDoAgendamento(agendamento)}
              key={agendamento.id}
            >
              <div className="agenda-cartao-cabecalho">
                <div className="agenda-cartao-horario">
                  <strong>{formatarHora(agendamento.inicio)}</strong>
                  <span>{formatarHora(agendamento.fim)}</span>
                </div>
                <StatusBadge status={agendamento.status} />
              </div>
              <div className="agenda-cartao-info">
                <div className="agenda-cartao-cliente">
                  <span className="avatar-iniciais" aria-hidden="true">
                    {iniciaisDoCliente(agendamento.clienteNome)}
                  </span>
                  <p className="agenda-cartao-cliente-nome">{agendamento.clienteNome}</p>
                </div>
                <p className="agenda-cartao-detalhe">{agendamento.servicoNome}</p>
                <p className="agenda-cartao-profissional">
                  <span className="cor-profissional" aria-hidden="true" />
                  <span className="agenda-cartao-profissional-nome">
                    {agendamento.profissionalNome}
                  </span>
                </p>
              </div>
              {!cancelado && (
                <div className="agenda-cartao-acoes">
                  <AcoesAgendamento
                    agendamento={agendamento}
                    cancelandoId={cancelandoId}
                    onCancelar={onCancelar}
                  />
                </div>
              )}
            </article>
          )
        })}
      </div>
    </>
  )
}
