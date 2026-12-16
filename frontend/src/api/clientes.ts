import { apiRequest } from './http'

export type Cliente = {
  id: number
  nome: string
  telefone: string
  email: string | null
  observacoes: string | null
}

export type ClienteFormulario = {
  nome: string
  telefone: string
  email: string
  observacoes: string
}

const CAMINHO = '/api/clientes'

export function listarClientes(): Promise<Cliente[]> {
  return apiRequest<Cliente[]>(CAMINHO)
}

export function criarCliente(formulario: ClienteFormulario): Promise<Cliente> {
  return apiRequest<Cliente>(CAMINHO, {
    method: 'POST',
    body: JSON.stringify(formulario),
  })
}

export function atualizarCliente(id: number, formulario: ClienteFormulario): Promise<Cliente> {
  return apiRequest<Cliente>(`${CAMINHO}/${id}`, {
    method: 'PUT',
    body: JSON.stringify(formulario),
  })
}

export function excluirCliente(id: number): Promise<void> {
  return apiRequest<void>(`${CAMINHO}/${id}`, { method: 'DELETE' })
}

export const clientesApi = {
  listar: listarClientes,
  criar: criarCliente,
  atualizar: atualizarCliente,
  excluir: excluirCliente,
}
