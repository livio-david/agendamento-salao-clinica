import type { ReactNode } from 'react'
import { EstadoVazio, type VarianteVazio } from './EstadoVazio'

export type ColunaTabela<T> = {
  chave: string
  titulo: string
  render: (item: T) => ReactNode
}

export type AcaoExtraTabela<T> = {
  rotulo: string
  onAcionar: (item: T) => void
}

type CadastroTableProps<T extends { id: number }> = {
  itens: T[]
  colunas: ColunaTabela<T>[]
  carregando: boolean
  mensagemVazia: string
  onEditar: (item: T) => void
  onExcluir: (item: T) => void
  acoesExtras?: AcaoExtraTabela<T>[]
  varianteVazio?: VarianteVazio
}

export function CadastroTable<T extends { id: number }>({
  itens,
  colunas,
  carregando,
  mensagemVazia,
  onEditar,
  onExcluir,
  acoesExtras,
  varianteVazio = 'agenda',
}: CadastroTableProps<T>) {
  if (carregando) {
    return <p className="empty-state">Carregando...</p>
  }

  if (itens.length === 0) {
    return <EstadoVazio variante={varianteVazio} mensagem={mensagemVazia} compacto />
  }

  return (
    <div className="table-wrap">
      <table className="cadastro-table">
        <thead>
          <tr>
            {colunas.map((coluna) => (
              <th key={coluna.chave} scope="col">
                {coluna.titulo}
              </th>
            ))}
            <th scope="col">Ações</th>
          </tr>
        </thead>
        <tbody>
          {itens.map((item) => (
            <tr key={item.id}>
              {colunas.map((coluna) => (
                <td key={coluna.chave}>{coluna.render(item)}</td>
              ))}
              <td>
                <div className="table-actions">
                  {acoesExtras?.map((acao) => (
                    <button
                      key={acao.rotulo}
                      className="button button-secondary button-small"
                      type="button"
                      onClick={() => acao.onAcionar(item)}
                    >
                      {acao.rotulo}
                    </button>
                  ))}
                  <button
                    className="button button-secondary button-small"
                    type="button"
                    onClick={() => onEditar(item)}
                  >
                    Editar
                  </button>
                  <button
                    className="button button-danger button-small"
                    type="button"
                    onClick={() => onExcluir(item)}
                  >
                    Excluir
                  </button>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
