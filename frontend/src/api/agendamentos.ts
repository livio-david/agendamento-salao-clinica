import { apiRequest } from './http'

export type StatusAgendamento = 'AGENDADO' | 'CANCELADO'

export type Agendamento = {
  id: number
  profissionalId: number
  profissionalNome: string
  servicoId: number
  servicoNome: string
  clienteId: number
  clienteNome: string
  clienteTelefone: string
  inicio: string
  fim: string
  status: StatusAgendamento
  duracaoMinutos: number
  preco: number
}

export type AgendamentoFormulario = {
  profissionalId: number
  servicoId: number
  clienteId: number
  inicio: string
}

const CAMINHO = '/api/agendamentos'

export function listarAgendamentos(
  profissionalId: number,
  data: string,
): Promise<Agendamento[]> {
  const parametros = new URLSearchParams({
    profissionalId: String(profissionalId),
    data,
  })
  return apiRequest<Agendamento[]>(`${CAMINHO}?${parametros.toString()}`)
}

export function listarAgendamentosPeriodo(
  inicio: string,
  fim: string,
  profissionalId?: number,
): Promise<Agendamento[]> {
  const parametros = new URLSearchParams({ inicio, fim })
  if (profissionalId !== undefined) {
    parametros.set('profissionalId', String(profissionalId))
  }
  return apiRequest<Agendamento[]>(`${CAMINHO}/periodo?${parametros.toString()}`)
}

export function criarAgendamento(formulario: AgendamentoFormulario): Promise<Agendamento> {
  return apiRequest<Agendamento>(CAMINHO, {
    method: 'POST',
    body: JSON.stringify(formulario),
  })
}

export function cancelarAgendamento(id: number): Promise<Agendamento> {
  return apiRequest<Agendamento>(`${CAMINHO}/${id}/cancelar`, { method: 'POST' })
}
