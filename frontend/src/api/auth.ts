import { apiRequest } from './http'

export type UsuarioLogado = {
  email: string
}

export type Credenciais = {
  email: string
  senha: string
}

export function login(credenciais: Credenciais): Promise<UsuarioLogado> {
  return apiRequest<UsuarioLogado>('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify(credenciais),
  })
}

export function logout(): Promise<void> {
  return apiRequest<void>('/api/auth/logout', { method: 'POST' })
}

export function buscarUsuarioLogado(): Promise<UsuarioLogado> {
  return apiRequest<UsuarioLogado>('/api/auth/eu')
}
