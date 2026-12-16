import type { ReactNode } from 'react'

export type VarianteVazio =
  | 'agenda'
  | 'semana'
  | 'profissionais'
  | 'servicos'
  | 'clientes'
  | 'horarios'
  | 'bloqueios'

type EstadoVazioProps = {
  variante: VarianteVazio
  mensagem: string
  dica?: string
  acao?: ReactNode
  compacto?: boolean
}

export function EstadoVazio({
  variante,
  mensagem,
  dica,
  acao,
  compacto = false,
}: EstadoVazioProps) {
  return (
    <div className={compacto ? 'empty-state empty-state-compacto' : 'empty-state'}>
      <IlustracaoVazia variante={variante} />
      <p className="empty-state-mensagem">{mensagem}</p>
      {dica && <p className="empty-state-dica">{dica}</p>}
      {acao && <div className="empty-state-acao">{acao}</div>}
    </div>
  )
}

function IlustracaoVazia({ variante }: { variante: VarianteVazio }) {
  const pessoas = variante === 'profissionais' || variante === 'clientes'
  const tempo = variante === 'horarios' || variante === 'bloqueios'
  const servicos = variante === 'servicos'
  const semana = variante === 'semana'

  return (
    <svg
      className="empty-state-ilustracao"
      viewBox="0 0 132 92"
      aria-hidden="true"
      focusable="false"
    >
      <rect
        x="24"
        y="20"
        width="84"
        height="58"
        rx="8"
        fill="var(--cor-superficie)"
        stroke="var(--cor-painel)"
        strokeWidth="2"
      />
      <path d="M24 36H108" stroke="var(--cor-borda-forte)" strokeWidth="1.5" />
      <path
        d="M42 14V26M90 14V26"
        stroke="var(--cor-painel)"
        strokeWidth="2.5"
        strokeLinecap="round"
      />
      {pessoas && (
        <>
          <circle cx="54" cy="50" r="8" fill="var(--cor-destaque)" fillOpacity="0.25" stroke="var(--cor-painel)" strokeWidth="2" />
          <circle cx="76" cy="50" r="8" fill="var(--cor-destaque)" fillOpacity="0.45" stroke="var(--cor-painel)" strokeWidth="2" />
          <path d="M40 68C43 61 48 59 54 59C60 59 65 61 68 68" fill="none" stroke="var(--cor-painel)" strokeWidth="2" strokeLinecap="round" />
          <path d="M62 68C65 61 70 59 76 59C82 59 87 61 90 68" fill="none" stroke="var(--cor-painel)" strokeWidth="2" strokeLinecap="round" />
        </>
      )}
      {tempo && (
        <>
          <circle cx="66" cy="55" r="16" fill="var(--cor-destaque)" fillOpacity="0.22" stroke="var(--cor-painel)" strokeWidth="2" />
          <path d="M66 55V45M66 55L73 59" fill="none" stroke="var(--cor-painel)" strokeWidth="2" strokeLinecap="round" />
          {variante === 'bloqueios' && (
            <path d="M92 42L104 54M104 42L92 54" stroke="var(--cor-painel)" strokeWidth="2" strokeLinecap="round" />
          )}
        </>
      )}
      {servicos && (
        <>
          <circle cx="54" cy="57" r="12" fill="var(--cor-destaque)" fillOpacity="0.25" stroke="var(--cor-painel)" strokeWidth="2" />
          <circle cx="78" cy="57" r="12" fill="var(--cor-destaque)" fillOpacity="0.45" stroke="var(--cor-painel)" strokeWidth="2" />
          <path d="M66 57H66M66 47V67M57 57H75" stroke="var(--cor-painel)" strokeWidth="2" strokeLinecap="round" />
        </>
      )}
      {(variante === 'agenda' || semana) && (
        <>
          <circle cx="54" cy="57" r="13" fill="var(--cor-destaque)" fillOpacity="0.28" stroke="var(--cor-painel)" strokeWidth="2" />
          <circle cx="76" cy="57" r="13" fill="var(--cor-destaque)" fillOpacity="0.52" stroke="var(--cor-painel)" strokeWidth="2" />
          <path d="M66 57V48M66 57L72 60" fill="none" stroke="var(--cor-painel)" strokeWidth="2" strokeLinecap="round" />
          {semana && (
            <path d="M114 28V40M108 34H120" stroke="var(--cor-destaque)" strokeWidth="3" strokeLinecap="round" />
          )}
        </>
      )}
    </svg>
  )
}
