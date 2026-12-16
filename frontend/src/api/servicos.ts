import { apiRequest } from './http'

export type Servico = {
  id: number
  nome: string
  duracaoMinutos: number
  preco: number
}

export type ServicoFormulario = {
  nome: string
  duracaoMinutos: string
  preco: string
}

type ServicoRequisicao = {
  nome: string
  duracaoMinutos: number
  preco: number
}

const CAMINHO = '/api/servicos'

function paraRequisicao(formulario: ServicoFormulario): ServicoRequisicao {
  return {
    nome: formulario.nome,
    duracaoMinutos: Number(formulario.duracaoMinutos),
    preco: Number(formulario.preco),
  }
}

export function listarServicos(): Promise<Servico[]> {
  return apiRequest<Servico[]>(CAMINHO)
}

export function criarServico(formulario: ServicoFormulario): Promise<Servico> {
  return apiRequest<Servico>(CAMINHO, {
    method: 'POST',
    body: JSON.stringify(paraRequisicao(formulario)),
  })
}

export function atualizarServico(id: number, formulario: ServicoFormulario): Promise<Servico> {
  return apiRequest<Servico>(`${CAMINHO}/${id}`, {
    method: 'PUT',
    body: JSON.stringify(paraRequisicao(formulario)),
  })
}

export function excluirServico(id: number): Promise<void> {
  return apiRequest<void>(`${CAMINHO}/${id}`, { method: 'DELETE' })
}

export const servicosApi = {
  listar: listarServicos,
  criar: criarServico,
  atualizar: atualizarServico,
  excluir: excluirServico,
}
