import assert from 'node:assert/strict'
import { test } from 'node:test'
import { resumirExpediente } from '../src/shared/expediente.ts'

test('resume expediente vazio com fallback legível', () => {
  assert.equal(resumirExpediente([]), 'Expediente não definido')
})

test('agrupa dias consecutivos com os mesmos turnos', () => {
  const horarios = [1, 2, 3, 4, 5, 6].flatMap((diaSemana) => [
    { id: diaSemana * 2, diaSemana, horaInicio: '08:00', horaFim: '12:00' },
    { id: diaSemana * 2 + 1, diaSemana, horaInicio: '13:00', horaFim: '18:00' },
  ])

  assert.equal(resumirExpediente(horarios), 'Seg a Sáb · 08:00–12:00, 13:00–18:00')
})

test('separa dias com turnos diferentes e destaca dias isolados', () => {
  const horarios = [1, 2, 3, 4, 5]
    .map((diaSemana) => ({ id: diaSemana, diaSemana, horaInicio: '09:00', horaFim: '18:00' }))
    .concat([{ id: 61, diaSemana: 6, horaInicio: '09:00', horaFim: '13:00' }])

  assert.equal(resumirExpediente(horarios), 'Seg a Sex · 09:00–18:00; Sáb · 09:00–13:00')
})
