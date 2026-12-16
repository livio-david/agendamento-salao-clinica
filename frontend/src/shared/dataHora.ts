export function formatarDataHora(valor: string): string {
  const [data, hora = ''] = valor.split('T')
  const partes = data.split('-')
  if (partes.length !== 3) {
    return valor
  }
  const [ano, mes, dia] = partes
  return `${dia}/${mes}/${ano} ${hora.slice(0, 5)}`
}

export function formatarHora(valor: string): string {
  const [, hora = ''] = valor.split('T')
  return hora.slice(0, 5) || valor
}

export function dataLocalHoje(): string {
  return formatarDataIso(new Date())
}

export function horaLocalAgora(): string {
  const agora = new Date()
  const hora = String(agora.getHours()).padStart(2, '0')
  const minuto = String(agora.getMinutes()).padStart(2, '0')
  return `${hora}:${minuto}`
}

export function adicionarDias(dataIso: string, dias: number): string {
  const data = interpretarDataLocal(dataIso)
  data.setDate(data.getDate() + dias)
  return formatarDataIso(data)
}

export function inicioDaSemana(dataIso: string): string {
  const data = interpretarDataLocal(dataIso)
  const diaSemana = data.getDay()
  const deslocamento = diaSemana === 0 ? -6 : 1 - diaSemana
  data.setDate(data.getDate() + deslocamento)
  return formatarDataIso(data)
}

export function diasDaSemana(dataIso: string): string[] {
  const inicio = inicioDaSemana(dataIso)
  return Array.from({ length: 7 }, (_, indice) => adicionarDias(inicio, indice))
}

export function formatarDiaMes(dataIso: string): string {
  const [, mes = '', dia = ''] = dataIso.split('-')
  return dia && mes ? `${dia}/${mes}` : dataIso
}

export function formatarDiaSemana(dataIso: string): string {
  const rotulos = ['Dom', 'Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sáb']
  const data = interpretarDataLocal(dataIso)
  return `${rotulos[data.getDay()]} ${formatarDiaMes(dataIso)}`
}

function interpretarDataLocal(dataIso: string): Date {
  const [ano, mes, dia] = dataIso.split('-').map(Number)
  return new Date(ano, (mes || 1) - 1, dia || 1)
}

function formatarDataIso(data: Date): string {
  const mes = String(data.getMonth() + 1).padStart(2, '0')
  const dia = String(data.getDate()).padStart(2, '0')
  return `${data.getFullYear()}-${mes}-${dia}`
}

const DIA_SEM_AGENDAMENTO = [
  'neste domingo',
  'nesta segunda',
  'nesta terça',
  'nesta quarta',
  'nesta quinta',
  'nesta sexta',
  'neste sábado',
]

export function mensagemDiaSemAgendamentos(dataIso: string): string {
  const partes = dataIso.split('-').map(Number)
  if (partes.length !== 3 || partes.some((parte) => !Number.isInteger(parte))) {
    return 'Nenhum agendamento nesta data.'
  }
  const [ano, mes, dia] = partes
  const data = new Date(ano, mes - 1, dia)
  if (
    data.getFullYear() !== ano ||
    data.getMonth() !== mes - 1 ||
    data.getDate() !== dia
  ) {
    return 'Nenhum agendamento nesta data.'
  }
  return `Nenhum agendamento ${DIA_SEM_AGENDAMENTO[data.getDay()]}.`
}
