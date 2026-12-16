import type { Agendamento } from '../api/agendamentos'
import { formatarHora } from '../shared/dataHora'
import { WhatsAppButton } from './WhatsAppButton'

type AgendaTableProps = {
  agendamentos: Agendamento[]
  carregando: boolean
  cancelandoId: number | null
  onCancelar: (id: number) => void
}

const rotuloStatus = (status: Agendamento['status']) =>
  status === 'AGENDADO' ? 'Agendado' : 'Cancelado'

const classeStatus = (status: Agendamento['status']) =>
  status === 'AGENDADO' ? 'status-badge status-agendado' : 'status-badge status-cancelado'

export function AgendaTable({
  agendamentos,
  carregando,
  cancelandoId,
  onCancelar,
}: AgendaTableProps) {
  if (carregando) {
    return <p className="table-empty">Carregando...</p>
  }

  if (agendamentos.length === 0) {
    return <p className="table-empty">Nenhum agendamento para este profissional nesta data.</p>
  }

  return (
    <div className="table-wrap">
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
          {agendamentos.map((agendamento) => (
            <tr key={agendamento.id}>
              <td>{formatarHora(agendamento.inicio)}</td>
              <td>{formatarHora(agendamento.fim)}</td>
              <td>{agendamento.clienteNome}</td>
              <td>{agendamento.servicoNome}</td>
              <td>
                <span className={classeStatus(agendamento.status)}>
                  {rotuloStatus(agendamento.status)}
                </span>
              </td>
              <td>
                {agendamento.status === 'AGENDADO' ? (
                  <div className="table-actions">
                    <WhatsAppButton agendamento={agendamento} />
                    <button
                      className="button button-danger button-small"
                      type="button"
                      disabled={cancelandoId === agendamento.id}
                      onClick={() => onCancelar(agendamento.id)}
                    >
                      {cancelandoId === agendamento.id ? 'Cancelando...' : 'Cancelar'}
                    </button>
                  </div>
                ) : (
                  '—'
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
