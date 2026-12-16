import type { HorarioTrabalho } from '../api/horariosTrabalho'

const ROTULOS_DIA = ['', 'Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sáb', 'Dom'] as const

type GrupoExpediente = {
  dias: number[]
  turnos: string
}

export function resumirExpediente(horarios: HorarioTrabalho[]): string {
  if (horarios.length === 0) {
    return 'Expediente não definido'
  }

  const porDia = new Map<number, HorarioTrabalho[]>()
  for (const horario of horarios) {
    const lista = porDia.get(horario.diaSemana) ?? []
    lista.push(horario)
    porDia.set(horario.diaSemana, lista)
  }

  const grupos: GrupoExpediente[] = []
  const dias = [...porDia.keys()].sort((a, b) => a - b)
  for (const dia of dias) {
    const turnos = (porDia.get(dia) ?? [])
      .slice()
      .sort((a, b) => a.horaInicio.localeCompare(b.horaInicio))
      .map((horario) => `${horario.horaInicio}–${horario.horaFim}`)
      .join(', ')
    const ultimo = grupos[grupos.length - 1]
    const diaAnterior = ultimo?.dias[ultimo.dias.length - 1]
    if (ultimo && ultimo.turnos === turnos && diaAnterior === dia - 1) {
      ultimo.dias.push(dia)
    } else {
      grupos.push({ dias: [dia], turnos })
    }
  }

  return grupos.map((grupo) => `${rotuloDosDias(grupo.dias)} · ${grupo.turnos}`).join('; ')
}

function rotuloDosDias(dias: number[]): string {
  const primeiro = ROTULOS_DIA[dias[0]] ?? String(dias[0])
  if (dias.length === 1) {
    return primeiro
  }
  const ultimo = ROTULOS_DIA[dias[dias.length - 1]] ?? String(dias[dias.length - 1])
  if (dias.length === 2) {
    return `${primeiro} e ${ultimo}`
  }
  return `${primeiro} a ${ultimo}`
}
