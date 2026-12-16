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
  const hoje = new Date()
  const mes = String(hoje.getMonth() + 1).padStart(2, '0')
  const dia = String(hoje.getDate()).padStart(2, '0')
  return `${hoje.getFullYear()}-${mes}-${dia}`
}
