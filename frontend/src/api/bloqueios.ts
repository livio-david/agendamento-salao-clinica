import { apiRequest } from './http'

export type Bloqueio = {
  id: number
  inicio: string
  fim: string
  motivo: string
}

export type BloqueioFormulario = {
  inicio: string
  fim: string
  motivo: string
}

export function criarApiBloqueios(profissionalId: number) {
  const caminho = `/api/profissionais/${profissionalId}/bloqueios`

  return {
    listar: () => apiRequest<Bloqueio[]>(caminho),
    criar: (formulario: BloqueioFormulario) =>
      apiRequest<Bloqueio>(caminho, {
        method: 'POST',
        body: JSON.stringify(formulario),
      }),
    atualizar: (id: number, formulario: BloqueioFormulario) =>
      apiRequest<Bloqueio>(`${caminho}/${id}`, {
        method: 'PUT',
        body: JSON.stringify(formulario),
      }),
    excluir: (id: number) => apiRequest<void>(`${caminho}/${id}`, { method: 'DELETE' }),
  }
}
