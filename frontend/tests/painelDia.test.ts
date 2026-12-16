import assert from 'node:assert/strict'
import { test } from 'node:test'
import type { Agendamento } from '../src/api/agendamentos.ts'
import { resumirDia, saudacaoPorHora } from '../src/shared/painelDia.ts'

function agendamento(overrides: Partial<Agendamento>): Agendamento {
  return {
    id: 1,
    profissionalId: 1,
    profissionalNome: 'Ana Souza',
    servicoId: 1,
    servicoNome: 'Corte',
    clienteId: 1,
    clienteNome: 'Maria Lima',
    clienteTelefone: '(11) 98888-1111',
    inicio: '2026-12-16T09:00',
    fim: '2026-12-16T10:00',
    status: 'AGENDADO',
    duracaoMinutos: 60,
    preco: 70,
    ...overrides,
  }
}

test('saudação segue os períodos do dia', () => {
  assert.equal(saudacaoPorHora(8), 'Bom dia')
  assert.equal(saudacaoPorHora(12), 'Boa tarde')
  assert.equal(saudacaoPorHora(18), 'Boa noite')
})

test('resumo do dia soma receita e conta apenas agendamentos ativos', () => {
  const resumo = resumirDia(
    [
      agendamento({ id: 1, preco: 70 }),
      agendamento({ id: 2, preco: 120 }),
      agendamento({ id: 3, preco: 220, status: 'CANCELADO' }),
    ],
    '2026-12-16T08:00',
  )

  assert.equal(resumo.totalAtivos, 2)
  assert.equal(resumo.receitaPrevista, 190)
})

test('próximo cliente é o primeiro ativo após o horário atual e fica nulo quando não há', () => {
  const agendamentos = [
    agendamento({ id: 1, clienteNome: 'Maria Lima', inicio: '2026-12-16T09:00' }),
    agendamento({ id: 2, clienteNome: 'João Souza', inicio: '2026-12-16T14:00' }),
    agendamento({ id: 3, clienteNome: 'Cancelada', inicio: '2026-12-16T10:00', status: 'CANCELADO' }),
  ]

  assert.equal(resumirDia(agendamentos, '2026-12-16T12:00').proximoCliente?.clienteNome, 'João Souza')
  assert.equal(resumirDia(agendamentos, '2026-12-16T15:00').proximoCliente, null)
})
