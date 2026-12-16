import assert from 'node:assert/strict'
import { test } from 'node:test'
import { PALETA_PROFISSIONAIS, corDoProfissional } from '../src/shared/cores.ts'

test('cor do profissional é estável e usa a paleta fixa', () => {
  assert.equal(corDoProfissional(7), corDoProfissional(7))
  const cores = PALETA_PROFISSIONAIS.map((_, indice) => corDoProfissional(indice + 1))
  assert.equal(new Set(cores).size, PALETA_PROFISSIONAIS.length)
  for (const cor of cores) {
    assert.ok(PALETA_PROFISSIONAIS.includes(cor))
  }
  assert.equal(corDoProfissional(PALETA_PROFISSIONAIS.length + 1), corDoProfissional(1))
  assert.equal(corDoProfissional(-1), corDoProfissional(1))
  assert.equal(corDoProfissional(0), PALETA_PROFISSIONAIS[0])
})
