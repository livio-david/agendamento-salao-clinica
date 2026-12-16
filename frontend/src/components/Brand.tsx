export const NOME_PRODUTO = 'Agenda Viva'
export const TAGLINE_PRODUTO = 'Seu salão com a agenda sempre viva'

export type VarianteLogo = 'completa' | 'simbolo'
export type TemaLogo = 'clara' | 'escura'
export type TamanhoLogo = 'md' | 'lg' | 'xl'

type BrandProps = {
  variante?: VarianteLogo
  tema?: TemaLogo
  tamanho?: TamanhoLogo
  exibirTagline?: boolean
  className?: string
}

export function Brand({
  variante = 'completa',
  tema = 'escura',
  tamanho = 'md',
  exibirTagline = false,
  className,
}: BrandProps) {
  const completa = variante === 'completa'
  const classes = ['brand', `brand-${tema}`, `brand-${tamanho}`, className]
    .filter(Boolean)
    .join(' ')

  return (
    <div className={classes}>
      <SimboloLogo tema={tema} decorativo={completa} />
      {completa && (
        <div className="brand-texto">
          <p className="brand-name">{NOME_PRODUTO}</p>
          {exibirTagline && <p className="brand-tagline">{TAGLINE_PRODUTO}</p>}
        </div>
      )}
    </div>
  )
}

function SimboloLogo({ tema, decorativo }: { tema: TemaLogo; decorativo: boolean }) {
  const contornoClaro = tema === 'clara'
  return (
    <svg
      className="brand-simbolo"
      viewBox="0 0 64 64"
      role={decorativo ? undefined : 'img'}
      aria-label={decorativo ? undefined : NOME_PRODUTO}
      aria-hidden={decorativo ? true : undefined}
      focusable="false"
    >
      <circle
        cx="23"
        cy="32"
        r="19"
        fill="#262A24"
        stroke={contornoClaro ? '#F7FBEF' : 'none'}
        strokeOpacity="0.45"
        strokeWidth="1.5"
      />
      <circle cx="41" cy="32" r="19" fill="#84CC16" fillOpacity="0.72" />
      <path
        d="M32 32V21M32 32L38.5 35.5"
        fill="none"
        stroke="#F7FBEF"
        strokeWidth="2.4"
        strokeLinecap="round"
      />
    </svg>
  )
}
