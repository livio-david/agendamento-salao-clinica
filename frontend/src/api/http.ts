export type ApiErrorPayload = {
  mensagem?: string
  erros?: Record<string, string>
}

export const EVENTO_NAO_AUTENTICADO = 'agendamento:nao-autenticado'

const COOKIE_CSRF = 'XSRF-TOKEN'
const CABECALHO_CSRF = 'X-XSRF-TOKEN'
const CAMINHO_CSRF = '/api/auth/csrf'
const METODOS_SEGUROS = new Set(['GET', 'HEAD', 'OPTIONS', 'TRACE'])
const ROTAS_SEM_EVENTO_401 = new Set(['/api/auth/login', '/api/auth/eu'])

export class ApiError extends Error {
  constructor(
    readonly status: number,
    readonly payload: ApiErrorPayload,
  ) {
    super(payload.mensagem ?? `Falha na requisição (HTTP ${status}).`)
    this.name = 'ApiError'
  }
}

export function mensagemDoErro(erro: unknown): string {
  if (erro instanceof ApiError) {
    return erro.payload.mensagem ?? 'Não foi possível concluir a operação.'
  }
  return 'Não foi possível conectar à API.'
}

function lerPayload(texto: string): unknown {
  if (!texto) {
    return undefined
  }
  try {
    return JSON.parse(texto)
  } catch {
    return { mensagem: texto }
  }
}

function lerCookie(nome: string): string | null {
  const prefixo = `${nome}=`
  const item = document.cookie
    .split(';')
    .map((parte) => parte.trim())
    .find((parte) => parte.startsWith(prefixo))
  if (!item) {
    return null
  }
  const valor = item.slice(prefixo.length)
  try {
    return decodeURIComponent(valor)
  } catch {
    return valor
  }
}

async function obterTokenCsrf(): Promise<string | null> {
  const tokenDoCookie = lerCookie(COOKIE_CSRF)
  if (tokenDoCookie) {
    return tokenDoCookie
  }

  try {
    const resposta = await fetch(CAMINHO_CSRF, { credentials: 'same-origin' })
    if (!resposta.ok) {
      return null
    }
    const payload = (await resposta.json()) as { token?: string }
    return payload.token ?? null
  } catch {
    return null
  }
}

function deveNotificarSessaoExpirada(caminho: string, status: number): boolean {
  return status === 401 && !ROTAS_SEM_EVENTO_401.has(caminho)
}

export async function apiRequest<T>(caminho: string, init?: RequestInit): Promise<T> {
  const headers = new Headers(init?.headers)
  if (init?.body !== undefined && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json')
  }

  const metodo = (init?.method ?? 'GET').toUpperCase()
  if (!METODOS_SEGUROS.has(metodo) && !headers.has(CABECALHO_CSRF)) {
    const token = await obterTokenCsrf()
    if (token) {
      headers.set(CABECALHO_CSRF, token)
    }
  }

  const resposta = await fetch(caminho, { ...init, headers, credentials: 'same-origin' })
  if (resposta.status === 204) {
    return undefined as T
  }

  const payload = lerPayload(await resposta.text())
  if (!resposta.ok) {
    if (deveNotificarSessaoExpirada(caminho, resposta.status)) {
      window.dispatchEvent(new Event(EVENTO_NAO_AUTENTICADO))
    }
    throw new ApiError(resposta.status, (payload ?? {}) as ApiErrorPayload)
  }
  return payload as T
}
