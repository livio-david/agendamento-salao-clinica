export type SystemStatus = {
  status: string
  fusoHorario: string
  versao: string
}

export async function fetchSystemStatus(signal?: AbortSignal): Promise<SystemStatus> {
  const response = await fetch('/api/status', { signal })
  if (!response.ok) {
    throw new Error(`Falha ao consultar status da API: HTTP ${response.status}`)
  }
  return (await response.json()) as SystemStatus
}
