const CODIGO_PAIS_BRASIL = '55'
const TAMANHO_MINIMO_LOCAL = 10
const TAMANHO_MAXIMO_LOCAL = 11
const TAMANHO_MINIMO_COM_PAIS = 12
const TAMANHO_MAXIMO_COM_PAIS = 13

export type AgendamentoParaWhatsApp = {
  clienteNome: string
  clienteTelefone: string | null | undefined
  servicoNome: string
  profissionalNome: string
  inicio: string
}

export function normalizarTelefoneWhatsApp(
  telefone: string | null | undefined,
): string | null {
  const digitos = (telefone ?? '').replace(/\D/g, '')
  const tamanho = digitos.length
  const tamanhoLocal = tamanho >= TAMANHO_MINIMO_LOCAL && tamanho <= TAMANHO_MAXIMO_LOCAL
  if (tamanhoLocal) {
    return `${CODIGO_PAIS_BRASIL}${digitos}`
  }
  const tamanhoComPais =
    tamanho >= TAMANHO_MINIMO_COM_PAIS && tamanho <= TAMANHO_MAXIMO_COM_PAIS
  if (tamanhoComPais && digitos.startsWith(CODIGO_PAIS_BRASIL)) {
    return digitos
  }
  return null
}

function extrairDiaMesEHora(inicio: string): { diaMes: string; hora: string } {
  const [data = '', hora = ''] = inicio.split('T')
  const [, mes = '', dia = ''] = data.split('-')
  return {
    diaMes: dia && mes ? `${dia}/${mes}` : data,
    hora: hora.slice(0, 5),
  }
}

export function montarMensagemWhatsApp(agendamento: AgendamentoParaWhatsApp): string {
  const { diaMes, hora } = extrairDiaMesEHora(agendamento.inicio)
  return `Olá, ${agendamento.clienteNome}! Passando para lembrar do seu horário de ${agendamento.servicoNome} com ${agendamento.profissionalNome} no dia ${diaMes} às ${hora}. Qualquer imprevisto, me avise por aqui. Até lá!`
}

export function montarLinkWhatsApp(agendamento: AgendamentoParaWhatsApp): string | null {
  const telefone = normalizarTelefoneWhatsApp(agendamento.clienteTelefone)
  if (!telefone) {
    return null
  }
  const mensagem = montarMensagemWhatsApp(agendamento)
  return `https://wa.me/${telefone}?text=${encodeURIComponent(mensagem)}`
}

const MENSAGEM_CONTATO = 'Olá! Quero conhecer o Agenda Viva.'

export function montarLinkWhatsAppComercial(numero: string | null | undefined): string | null {
  const telefone = normalizarTelefoneWhatsApp(numero)
  if (!telefone) {
    return null
  }
  return `https://wa.me/${telefone}?text=${encodeURIComponent(MENSAGEM_CONTATO)}`
}
