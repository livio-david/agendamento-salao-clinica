import type { FormEvent, ReactNode } from 'react'

type CadastroFormProps = {
  titulo: string
  editando: boolean
  salvando: boolean
  onSalvar: (evento: FormEvent<HTMLFormElement>) => void
  onCancelar: () => void
  children: ReactNode
}

export function CadastroForm({
  titulo,
  editando,
  salvando,
  onSalvar,
  onCancelar,
  children,
}: CadastroFormProps) {
  return (
    <form className="cadastro-form" onSubmit={onSalvar} noValidate>
      <h2>{editando ? `Editar ${titulo}` : `Novo ${titulo}`}</h2>
      <div className="form-grid">{children}</div>
      <div className="form-actions">
        <button className="button button-primary" type="submit" disabled={salvando}>
          {salvando ? 'Salvando...' : editando ? 'Salvar alterações' : 'Cadastrar'}
        </button>
        {editando && (
          <button className="button button-secondary" type="button" onClick={onCancelar}>
            Cancelar
          </button>
        )}
      </div>
    </form>
  )
}
