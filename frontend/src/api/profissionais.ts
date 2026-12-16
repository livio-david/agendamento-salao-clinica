import { apiRequest } from './http'

export type Profissional = {
  id: number
  nome: string
  telefone: string
  especialidade: string | null
}

export type ProfissionalFormulario = {
  nome: string
  telefone: string
  especialidade: string
}

const CAMINHO = '/api/profissionais'

export function listarProfissionais(): Promise<Profissional[]> {
  return apiRequest<Profissional[]>(CAMINHO)
}

export function criarProfissional(formulario: ProfissionalFormulario): Promise<Profissional> {
  return apiRequest<Profissional>(CAMINHO, {
    method: 'POST',
    body: JSON.stringify(formulario),
  })
}

export function atualizarProfissional(
  id: number,
  formulario: ProfissionalFormulario,
): Promise<Profissional> {
  return apiRequest<Profissional>(`${CAMINHO}/${id}`, {
    method: 'PUT',
    body: JSON.stringify(formulario),
  })
}

export function excluirProfissional(id: number): Promise<void> {
  return apiRequest<void>(`${CAMINHO}/${id}`, { method: 'DELETE' })
}

export const profissionaisApi = {
  listar: listarProfissionais,
  criar: criarProfissional,
  atualizar: atualizarProfissional,
  excluir: excluirProfissional,
}
