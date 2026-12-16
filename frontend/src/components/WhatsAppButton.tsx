import type { Agendamento } from '../api/agendamentos'
import { montarLinkWhatsApp } from '../shared/whatsapp'

type WhatsAppButtonProps = {
  agendamento: Agendamento
}

export function WhatsAppButton({ agendamento }: WhatsAppButtonProps) {
  if (agendamento.status !== 'AGENDADO') {
    return null
  }

  const link = montarLinkWhatsApp(agendamento)
  if (!link) {
    return (
      <span className="whatsapp-acao">
        <button className="button button-secondary button-small" type="button" disabled>
          WhatsApp
        </button>
        <span className="whatsapp-aviso">Telefone inválido para WhatsApp</span>
      </span>
    )
  }

  return (
    <a className="button button-secondary button-small" href={link} target="_blank" rel="noreferrer">
      WhatsApp
    </a>
  )
}
