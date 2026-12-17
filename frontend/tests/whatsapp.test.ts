import assert from 'node:assert/strict'
import { test } from 'node:test'
import {
  montarLinkWhatsApp,
  montarLinkWhatsAppComercial,
  montarMensagemWhatsApp,
  normalizarTelefoneWhatsApp,
} from '../src/shared/whatsapp.ts'

const AGENDAMENTO = {
  clienteNome: 'Maria Lima',
  clienteTelefone: '(11) 98888-1111',
  servicoNome: 'Corte feminino',
  profissionalNome: 'Ana Souza',
  inicio: '2099-12-21T09:00',
}

test('normaliza telefone para o formato do WhatsApp', () => {
  assert.equal(normalizarTelefoneWhatsApp('(11) 98888-1111'), '5511988881111')
  assert.equal(normalizarTelefoneWhatsApp('1133334444'), '551133334444')
  assert.equal(normalizarTelefoneWhatsApp('5511988881111'), '5511988881111')
  assert.equal(normalizarTelefoneWhatsApp('551133334444'), '551133334444')
  assert.equal(normalizarTelefoneWhatsApp(''), null)
  assert.equal(normalizarTelefoneWhatsApp(null), null)
  assert.equal(normalizarTelefoneWhatsApp('123456789'), null)
  assert.equal(normalizarTelefoneWhatsApp('1234567890123'), null)
  assert.equal(normalizarTelefoneWhatsApp('551198888'), null)
})

test('monta a mensagem de lembrete com data e hora formatadas', () => {
  assert.equal(
    montarMensagemWhatsApp(AGENDAMENTO),
    'Olá, Maria Lima! Passando para lembrar do seu horário de Corte feminino com Ana Souza no dia 21/12 às 09:00. Qualquer imprevisto, me avise por aqui. Até lá!',
  )
})

test('monta o link do WhatsApp ou retorna null para telefone inválido', () => {
  const mensagem = montarMensagemWhatsApp(AGENDAMENTO)
  assert.equal(
    montarLinkWhatsApp(AGENDAMENTO),
    `https://wa.me/5511988881111?text=${encodeURIComponent(mensagem)}`,
  )
  assert.equal(
    montarLinkWhatsApp({ ...AGENDAMENTO, clienteTelefone: '123' }),
    null,
  )
})

test('apresentação: monta link do WhatsApp comercial ou retorna null sem número válido', () => {
  const mensagem = encodeURIComponent('Olá! Quero conhecer o Agenda Viva.')
  assert.equal(
    montarLinkWhatsAppComercial('(11) 98888-1111'),
    `https://wa.me/5511988881111?text=${mensagem}`,
  )
  assert.equal(
    montarLinkWhatsAppComercial('5511988881111'),
    `https://wa.me/5511988881111?text=${mensagem}`,
  )
  assert.equal(montarLinkWhatsAppComercial(''), null)
  assert.equal(montarLinkWhatsAppComercial(undefined), null)
  assert.equal(montarLinkWhatsAppComercial('123'), null)
})
