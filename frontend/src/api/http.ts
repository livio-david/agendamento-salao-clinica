export type ApiErrorPayload = {
  mensagem?: string
  erros?: Record<string, string>
}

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

export async function apiRequest<T>(caminho: string, init?: RequestInit): Promise<T> {
  const headers = new Headers(init?.headers)
  if (init?.body !== undefined && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json')
  }

  const resposta = await fetch(caminho, { ...init, headers })
  if (resposta.status === 204) {
    return undefined as T
  }

  const payload = lerPayload(await resposta.text())
  if (!resposta.ok) {
    throw new ApiError(resposta.status, (payload ?? {}) as ApiErrorPayload)
  }
  return payload as T
}
