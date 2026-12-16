import type { Agendamento } from '../api/agendamentos'

export function saudacaoPorHora(hora: number): string {
  if (hora < 12) {
    return 'Bom dia'
  }
  if (hora < 18) {
    return 'Boa tarde'
  }
  return 'Boa noite'
}

export type ResumoDia = {
  totalAtivos: number
  receitaPrevista: number
  proximoCliente: Agendamento | null
}

export function resumirDia(agendamentos: Agendamento[], agora: string): ResumoDia {
  const ativos = agendamentos.filter((agendamento) => agendamento.status === 'AGENDADO')
  const receitaPrevista = ativos.reduce((total, agendamento) => total + agendamento.preco, 0)
  const proximoCliente =
    ativos
      .filter((agendamento) => agendamento.inicio > agora)
      .sort((a, b) => a.inicio.localeCompare(b.inicio))[0] ?? null

  return {
    totalAtivos: ativos.length,
    receitaPrevista,
    proximoCliente,
  }
}
