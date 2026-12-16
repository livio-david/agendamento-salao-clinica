import type { CSSProperties, ReactNode } from 'react'

type CartaoCadastroProps = {
  avatar: ReactNode
  corAvatar?: string
  avatarSuave?: boolean
  titulo: string
  subtitulo?: string
  detalhes?: ReactNode
  acoes: ReactNode
}

export function CartaoCadastro({
  avatar,
  corAvatar,
  avatarSuave = false,
  titulo,
  subtitulo,
  detalhes,
  acoes,
}: CartaoCadastroProps) {
  const estilo = corAvatar
    ? ({ '--cor-avatar': corAvatar } as CSSProperties)
    : undefined
  const classesAvatar = avatarSuave
    ? 'cadastro-card-avatar cadastro-card-avatar-suave'
    : 'cadastro-card-avatar'

  return (
    <article className="cadastro-card">
      <div className="cadastro-card-topo">
        <span className={classesAvatar} style={estilo} aria-hidden="true">
          {avatar}
        </span>
        <div className="cadastro-card-identidade">
          <h3>{titulo}</h3>
          {subtitulo && <p className="cadastro-card-subtitulo">{subtitulo}</p>}
        </div>
      </div>
      {detalhes && <div className="cadastro-card-detalhes">{detalhes}</div>}
      <div className="cadastro-card-acoes">{acoes}</div>
    </article>
  )
}
