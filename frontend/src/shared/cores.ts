export const PALETA_PROFISSIONAIS = [
  '#4d7c0f',
  '#0f766e',
  '#1d4ed8',
  '#7c3aed',
  '#be123c',
  '#c2410c',
  '#a21caf',
  '#0369a1',
] as const

export function corDoProfissional(id: number): string {
  const idNormalizado = Number.isFinite(id) ? Math.abs(Math.trunc(id)) : 0
  return PALETA_PROFISSIONAIS[idNormalizado % PALETA_PROFISSIONAIS.length]
}
