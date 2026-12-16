import type { StatusAgendamento } from '../api/agendamentos'

const rotulos: Record<StatusAgendamento, string> = {
  AGENDADO: 'Agendado',
  CANCELADO: 'Cancelado',
}

type StatusBadgeProps = {
  status: StatusAgendamento
}

export function StatusBadge({ status }: StatusBadgeProps) {
  const classe = status === 'AGENDADO' ? 'status-agendado' : 'status-cancelado'
  return <span className={`status-badge ${classe}`}>{rotulos[status]}</span>
}
