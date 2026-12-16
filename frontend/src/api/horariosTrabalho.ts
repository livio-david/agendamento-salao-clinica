import { apiRequest } from './http'

export type HorarioTrabalho = {
  id: number
  diaSemana: number
  horaInicio: string
  horaFim: string
}

export type HorarioTrabalhoFormulario = {
  diaSemana: string
  horaInicio: string
  horaFim: string
}

export function criarApiHorariosTrabalho(profissionalId: number) {
  const caminho = `/api/profissionais/${profissionalId}/horarios-trabalho`

  return {
    listar: () => apiRequest<HorarioTrabalho[]>(caminho),
    criar: (formulario: HorarioTrabalhoFormulario) =>
      apiRequest<HorarioTrabalho>(caminho, {
        method: 'POST',
        body: JSON.stringify({
          diaSemana: Number(formulario.diaSemana),
          horaInicio: formulario.horaInicio,
          horaFim: formulario.horaFim,
        }),
      }),
    atualizar: (id: number, formulario: HorarioTrabalhoFormulario) =>
      apiRequest<HorarioTrabalho>(`${caminho}/${id}`, {
        method: 'PUT',
        body: JSON.stringify({
          diaSemana: Number(formulario.diaSemana),
          horaInicio: formulario.horaInicio,
          horaFim: formulario.horaFim,
        }),
      }),
    excluir: (id: number) => apiRequest<void>(`${caminho}/${id}`, { method: 'DELETE' }),
  }
}
