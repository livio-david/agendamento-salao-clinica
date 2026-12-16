type ErroBannerProps = {
  mensagem: string | null
}

export function ErroBanner({ mensagem }: ErroBannerProps) {
  if (!mensagem) {
    return null
  }

  return (
    <div className="alert alert-error" role="alert">
      {mensagem}
    </div>
  )
}
